package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.TutorAiService
import com.example.data.ChatMessage
import com.example.data.LearningLevel
import com.example.data.QuizDifficulty
import com.example.data.QuizUiState
import com.example.data.StudentPreferences
import com.example.data.StudentPreferencesRepository
import com.example.data.SubjectCatalog
import com.example.data.TutorLanguage
import com.example.data.TutorSubject
import com.example.data.TutorTab
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "TutorViewModel"

data class TutorChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val activeSubject: String? = null,
    val activeTopic: String? = null,
    val isGenerating: Boolean = false,
    val errorMessage: String? = null,
    val lastFailedPrompt: String? = null,
    val latestCompletedTutorMessageId: String? = null
)

data class QuizFormState(
    val selectedSubject: String = SubjectCatalog.allSubjects.first().name,
    val topicInput: String = "",
    val difficulty: QuizDifficulty = QuizDifficulty.STANDARD
)

class TutorViewModel(
    private val aiService: TutorAiService,
    private val prefsRepository: StudentPreferencesRepository
) : ViewModel() {

    private val _preferences = MutableStateFlow(StudentPreferences())
    val preferences: StateFlow<StudentPreferences> = _preferences.asStateFlow()

    private val _activeTab = MutableStateFlow(TutorTab.CHAT)
    val activeTab: StateFlow<TutorTab> = _activeTab.asStateFlow()

    private val _chatState = MutableStateFlow(TutorChatUiState())
    val chatState: StateFlow<TutorChatUiState> = _chatState.asStateFlow()

    private val _quizForm = MutableStateFlow(QuizFormState())
    val quizForm: StateFlow<QuizFormState> = _quizForm.asStateFlow()

    private val _quizState = MutableStateFlow<QuizUiState>(QuizUiState.Setup)
    val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

    private var activeStreamJob: Job? = null
    private var hasInitializedGreeting = false

    init {
        viewModelScope.launch {
            prefsRepository.preferencesFlow.collect { savedPrefs ->
                val previousLang = _preferences.value.language
                val previousLevel = _preferences.value.learningLevel
                _preferences.value = savedPrefs

                if (!hasInitializedGreeting) {
                    hasInitializedGreeting = true
                    startNewConversation()
                } else if (
                    (previousLang != savedPrefs.language || previousLevel != savedPrefs.learningLevel) &&
                    _chatState.value.messages.size == 1 &&
                    _chatState.value.messages.first().isGreeting
                ) {
                    // Refresh untouched opening greeting immediately when student changes language/level
                    _chatState.update { state ->
                        state.copy(
                            messages = listOf(createGreetingMessage(savedPrefs.language, savedPrefs.learningLevel))
                        )
                    }
                }
            }
        }
    }

    private fun createGreetingMessage(language: TutorLanguage, level: LearningLevel): ChatMessage {
        return ChatMessage(
            id = "greeting_${UUID.randomUUID()}",
            isFromTutor = true,
            text = language.greetingMessage(level),
            isGreeting = true
        )
    }

    fun selectTab(tab: TutorTab) {
        _activeTab.value = tab
    }

    fun setLanguage(language: TutorLanguage) {
        viewModelScope.launch {
            prefsRepository.setLanguage(language)
        }
    }

    fun setLearningLevel(level: LearningLevel) {
        viewModelScope.launch {
            prefsRepository.setLearningLevel(level)
        }
    }

    fun toggleVoiceEnabled() {
        val next = !_preferences.value.isVoiceEnabled
        viewModelScope.launch {
            prefsRepository.setVoiceEnabled(next)
        }
    }

    fun toggleGuidedMode() {
        val next = !_preferences.value.isGuidedMode
        viewModelScope.launch {
            prefsRepository.setGuidedMode(next)
        }
    }

    fun updateInputText(value: String) {
        _chatState.update { it.copy(inputText = value) }
    }

    fun startNewConversation(subject: String? = null, topic: String? = null) {
        activeStreamJob?.cancel()
        val prefs = _preferences.value
        _chatState.value = TutorChatUiState(
            messages = listOf(createGreetingMessage(prefs.language, prefs.learningLevel)),
            activeSubject = subject,
            activeTopic = topic,
            isGenerating = false,
            errorMessage = null
        )
    }

    fun selectSubjectInChat(subject: TutorSubject) {
        val prefs = _preferences.value
        val prompt = when (prefs.language) {
            TutorLanguage.ENGLISH ->
                "I want to learn ${subject.name}. Please suggest 3 interesting topics for my level and ask which one I'd like to start with."
            TutorLanguage.TELUGU ->
                "నేను ${subject.name} (${subject.teluguName}) నేర్చుకోవాలనుకుంటున్నాను. నా స్థాయికి తగిన 3 ముఖ్యమైన టాపిక్స్ సూచించి, దేనితో మొదలుపెట్టాలో అడగండి."
            TutorLanguage.HINDI ->
                "मैं ${subject.name} (${subject.hindiName}) सीखना चाहता/चाहती हूँ। कृपया मेरे स्तर के अनुसार 3 अच्छे टॉपिक सुझाएँ और पूछें कि मैं किससे शुरू करना चाहता/चाहती हूँ।"
        }
        _chatState.update { it.copy(activeSubject = subject.name, activeTopic = null) }
        sendMessage(prompt)
    }

    fun startGuidedLesson(subject: String, topic: String) {
        val cleanSubject = subject.trim().ifBlank { "General Studies" }
        val cleanTopic = topic.trim()
        val prefs = _preferences.value

        startNewConversation(subject = cleanSubject, topic = cleanTopic.ifBlank { null })
        _activeTab.value = TutorTab.CHAT

        val prompt = when (prefs.language) {
            TutorLanguage.ENGLISH -> if (cleanTopic.isNotBlank()) {
                "Please teach me \"$cleanTopic\" in $cleanSubject step by step in simple language with examples."
            } else {
                "I would like to learn $cleanSubject. Please help me pick a starting topic and teach me step by step."
            }
            TutorLanguage.TELUGU -> if (cleanTopic.isNotBlank()) {
                "దయచేసి $cleanSubject లో \"$cleanTopic\" అనే టాపిక్‌ను సులభమైన తెలుగులో ఉదాహరణలతో దశలవారీగా వివరించండి."
            } else {
                "నేను $cleanSubject నేర్చుకోవాలనుకుంటున్నాను. ఒక మంచి టాపిక్‌తో దశలవారీగా మొదలుపెట్టండి."
            }
            TutorLanguage.HINDI -> if (cleanTopic.isNotBlank()) {
                "कृपया मुझे $cleanSubject में \"$cleanTopic\" को आसान हिन्दी में उदाहरणों के साथ चरण-दर-चरण समझाएँ।"
            } else {
                "मैं $cleanSubject सीखना चाहता/चाहती हूँ। कृपया किसी अच्छे टॉपिक से चरण-दर-चरण शुरुआत करें।"
            }
        }
        sendMessage(prompt)
    }

    fun sendQuickFollowUp(type: QuickFollowUpType) {
        val prefs = _preferences.value
        val prompt = when (type) {
            QuickFollowUpType.SIMPLER -> when (prefs.language) {
                TutorLanguage.ENGLISH -> "Could you explain that even more simply, like a short everyday story or analogy?"
                TutorLanguage.TELUGU -> "దీనిని ఇంకా సులభంగా, రోజువారీ జీవితంలోని ఒక చిన్న ఉదాహరణతో వివరించగలరా?"
                TutorLanguage.HINDI -> "क्या आप इसे और भी आसान भाषा में, रोज़मर्रा के किसी सरल उदाहरण से समझा सकते हैं?"
            }
            QuickFollowUpType.EXAMPLE -> when (prefs.language) {
                TutorLanguage.ENGLISH -> "Can you walk me through another worked example step by step, and then give me a small one to try?"
                TutorLanguage.TELUGU -> "మరొక ఉదాహరణను దశలవారీగా చూపించి, నేను ప్రయత్నించడానికి ఒక చిన్న ప్రశ్న ఇవ్వగలరా?"
                TutorLanguage.HINDI -> "क्या आप एक और उदाहरण चरण-दर-चरण समझा सकते हैं और फिर मुझे अभ्यास के लिए एक छोटा प्रश्न दे सकते हैं?"
            }
            QuickFollowUpType.PRACTICE_QUESTION -> when (prefs.language) {
                TutorLanguage.ENGLISH -> "Give me one practice question on this topic to test my understanding, and wait for my answer before explaining."
                TutorLanguage.TELUGU -> "ఈ టాపిక్‌పై నా అవగాహనను పరీక్షించడానికి ఒక ప్రాక్టీస్ ప్రశ్న ఇవ్వండి. నేను సమాధానం చెప్పాకే వివరించండి."
                TutorLanguage.HINDI -> "इस टॉपिक पर मेरी समझ जाँचने के लिए एक अभ्यास प्रश्न दें, और मेरे उत्तर देने के बाद ही समझाएँ।"
            }
        }
        sendMessage(prompt)
    }

    fun sendMessage(overrideText: String? = null) {
        val textToSend = (overrideText ?: _chatState.value.inputText).trim()
        if (textToSend.isBlank() || _chatState.value.isGenerating) return

        val priorHistory = _chatState.value.messages
        val userMsg = ChatMessage(
            id = "user_${UUID.randomUUID()}",
            isFromTutor = false,
            text = textToSend,
            subjectTag = _chatState.value.activeSubject
        )
        val tutorMsgId = "tutor_${UUID.randomUUID()}"
        val placeholderTutorMsg = ChatMessage(
            id = tutorMsgId,
            isFromTutor = true,
            text = "",
            subjectTag = _chatState.value.activeSubject,
            isStreaming = true
        )

        _chatState.update { state ->
            state.copy(
                messages = state.messages + userMsg + placeholderTutorMsg,
                inputText = if (overrideText == null) "" else state.inputText,
                isGenerating = true,
                errorMessage = null,
                lastFailedPrompt = null
            )
        }

        val prefs = _preferences.value
        val activeSubject = _chatState.value.activeSubject

        activeStreamJob?.cancel()
        activeStreamJob = viewModelScope.launch {
            val accumulated = StringBuilder()
            try {
                aiService.streamTutorReply(
                    historyMessages = priorHistory,
                    userPrompt = textToSend,
                    language = prefs.language,
                    level = prefs.learningLevel,
                    guidedMode = prefs.isGuidedMode,
                    currentSubject = activeSubject
                ).collect { chunk ->
                    accumulated.append(chunk)
                    val currentText = accumulated.toString()
                    _chatState.update { state ->
                        state.copy(
                            messages = state.messages.map { msg ->
                                if (msg.id == tutorMsgId) {
                                    msg.copy(text = currentText, isStreaming = true)
                                } else {
                                    msg
                                }
                            }
                        )
                    }
                }

                val finalText = accumulated.toString().trim()
                if (finalText.isBlank()) {
                    removeStreamingPlaceholder(
                        tutorMsgId = tutorMsgId,
                        error = "Vidya Tutor returned an empty response. Please try again.",
                        failedPrompt = textToSend
                    )
                } else {
                    _chatState.update { state ->
                        state.copy(
                            messages = state.messages.map { msg ->
                                if (msg.id == tutorMsgId) {
                                    msg.copy(text = finalText, isStreaming = false)
                                } else {
                                    msg
                                }
                            },
                            isGenerating = false,
                            latestCompletedTutorMessageId = tutorMsgId
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tutor streaming timed out", e)
                removeStreamingPlaceholder(
                    tutorMsgId = tutorMsgId,
                    error = "The tutor took too long to respond (60s timeout). Please check your connection and try again.",
                    failedPrompt = textToSend
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tutor streaming failed", e)
                removeStreamingPlaceholder(
                    tutorMsgId = tutorMsgId,
                    error = e.localizedMessage ?: "Could not reach Vidya Tutor right now. Please try again.",
                    failedPrompt = textToSend
                )
            }
        }
    }

    private fun removeStreamingPlaceholder(
        tutorMsgId: String,
        error: String,
        failedPrompt: String
    ) {
        _chatState.update { state ->
            state.copy(
                messages = state.messages.filterNot { it.id == tutorMsgId },
                isGenerating = false,
                errorMessage = error,
                lastFailedPrompt = failedPrompt
            )
        }
    }

    fun retryLastFailedMessage() {
        val prompt = _chatState.value.lastFailedPrompt ?: return
        // Remove the trailing failed user message so retrying doesn't duplicate it
        _chatState.update { state ->
            val trimmed = if (state.messages.lastOrNull()?.isFromTutor == false) {
                state.messages.dropLast(1)
            } else {
                state.messages
            }
            state.copy(messages = trimmed, errorMessage = null, lastFailedPrompt = null)
        }
        sendMessage(prompt)
    }

    fun dismissChatError() {
        _chatState.update { it.copy(errorMessage = null) }
    }

    // --- Quiz Builder & Player ---

    fun updateQuizSubject(subject: String) {
        _quizForm.update { it.copy(selectedSubject = subject) }
    }

    fun updateQuizTopic(topic: String) {
        _quizForm.update { it.copy(topicInput = topic) }
    }

    fun updateQuizDifficulty(difficulty: QuizDifficulty) {
        _quizForm.update { it.copy(difficulty = difficulty) }
    }

    fun launchQuizForContext(subject: String? = null, topic: String? = null) {
        val resolvedSubject = subject?.takeIf { it.isNotBlank() }
            ?: _chatState.value.activeSubject
            ?: _quizForm.value.selectedSubject
        val resolvedTopic = topic?.takeIf { it.isNotBlank() }
            ?: _chatState.value.activeTopic
            ?: _quizForm.value.topicInput

        _quizForm.update {
            it.copy(selectedSubject = resolvedSubject, topicInput = resolvedTopic)
        }
        _activeTab.value = TutorTab.QUIZ
        generateQuiz(resolvedSubject, resolvedTopic)
    }

    fun generateQuiz(
        subjectOverride: String? = null,
        topicOverride: String? = null
    ) {
        val form = _quizForm.value
        val subject = (subjectOverride ?: form.selectedSubject).trim().ifBlank { "Mathematics" }
        val topic = (topicOverride ?: form.topicInput).trim()
        val prefs = _preferences.value

        viewModelScope.launch {
            _quizState.value = QuizUiState.Loading(subject = subject, topic = topic)
            try {
                val session = aiService.generatePracticeQuiz(
                    subject = subject,
                    topic = topic,
                    language = prefs.language,
                    level = prefs.learningLevel,
                    difficulty = form.difficulty
                )
                _quizState.value = QuizUiState.Active(session = session)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quiz generation timed out", e)
                _quizState.value = QuizUiState.Error(
                    message = "Quiz generation timed out after 60 seconds. Please try again.",
                    subject = subject,
                    topic = topic
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz generation failed", e)
                _quizState.value = QuizUiState.Error(
                    message = e.localizedMessage ?: "Unable to generate the practice quiz right now.",
                    subject = subject,
                    topic = topic
                )
            }
        }
    }

    fun selectQuizOption(optionIndex: Int) {
        val current = _quizState.value as? QuizUiState.Active ?: return
        if (current.selectedOptionForCurrent != null) return
        _quizState.value = current.copy(
            selectedAnswers = current.selectedAnswers + (current.currentIndex to optionIndex)
        )
    }

    fun toggleQuizHint() {
        val current = _quizState.value as? QuizUiState.Active ?: return
        _quizState.value = current.copy(showHint = !current.showHint)
    }

    fun advanceQuizQuestion() {
        val current = _quizState.value as? QuizUiState.Active ?: return
        if (current.currentIndex < current.session.questions.lastIndex) {
            _quizState.value = current.copy(
                currentIndex = current.currentIndex + 1,
                showHint = false
            )
        } else {
            _quizState.value = current.copy(isCompleted = true)
        }
    }

    fun resetQuizToSetup() {
        _quizState.value = QuizUiState.Setup
    }

    fun discussQuizMistakeWithTutor(questionIndex: Int) {
        val current = _quizState.value as? QuizUiState.Active ?: return
        val question = current.session.questions.getOrNull(questionIndex) ?: return
        val chosenIndex = current.selectedAnswers[questionIndex]
        val chosenText = chosenIndex?.let { question.options.getOrNull(it) } ?: "Not answered"
        val correctText = question.options.getOrNull(question.correctOptionIndex).orEmpty()

        val prefs = _preferences.value
        val prompt = when (prefs.language) {
            TutorLanguage.ENGLISH ->
                "I was practicing ${current.session.subject} (${current.session.topic}). For the question: \"${question.question}\", I chose \"$chosenText\", while the correct answer is \"$correctText\". Can you politely explain why my choice was incorrect and help me understand the concept with a simple example?"
            TutorLanguage.TELUGU ->
                "నేను ${current.session.subject} (${current.session.topic}) ప్రాక్టీస్ చేస్తున్నాను. \"${question.question}\" అనే ప్రశ్నకు నేను \"$chosenText\" ఎంచుకున్నాను, కానీ సరైన సమాధానం \"$correctText\". నా తప్పును సున్నితంగా వివరించి, సరైన కాన్సెప్ట్‌ను సులభమైన ఉదాహరణతో అర్థమయ్యేలా చెప్పగలరా?"
            TutorLanguage.HINDI ->
                "मैं ${current.session.subject} (${current.session.topic}) का अभ्यास कर रहा/रही था। प्रश्न \"${question.question}\" के लिए मैंने \"$chosenText\" चुना, जबकि सही उत्तर \"$correctText\" है। कृपया मेरी गलती को सरलता से समझाएँ और एक आसान उदाहरण देकर सही अवधारणा सिखाएँ।"
        }

        _chatState.update {
            it.copy(
                activeSubject = current.session.subject,
                activeTopic = current.session.topic
            )
        }
        _activeTab.value = TutorTab.CHAT
        sendMessage(prompt)
    }

    fun reviewAllQuizMistakesWithTutor() {
        val current = _quizState.value as? QuizUiState.Active ?: return
        val missed = current.session.questions.mapIndexedNotNull { idx, q ->
            val picked = current.selectedAnswers[idx]
            if (picked != q.correctOptionIndex) {
                val pickedText = picked?.let { q.options.getOrNull(it) } ?: "Skipped"
                val correctText = q.options.getOrNull(q.correctOptionIndex).orEmpty()
                "- Q: ${q.question} (My answer: $pickedText; Correct: $correctText)"
            } else null
        }

        if (missed.isEmpty()) {
            startGuidedLesson(current.session.subject, "${current.session.topic} — next level concepts")
            return
        }

        val summaryText = missed.joinToString("\n")
        val prompt =
            "I just finished a ${current.session.subject} quiz on ${current.session.topic} and got ${current.correctCount}/${current.session.questions.size}. Here are the questions I missed:\n$summaryText\n\nPlease explain these mistakes kindly step by step so I understand them well!"

        _chatState.update {
            it.copy(
                activeSubject = current.session.subject,
                activeTopic = current.session.topic
            )
        }
        _activeTab.value = TutorTab.CHAT
        sendMessage(prompt)
    }

    class Factory(
        private val aiService: TutorAiService,
        private val prefsRepository: StudentPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TutorViewModel(aiService, prefsRepository) as T
        }
    }
}

enum class QuickFollowUpType {
    SIMPLER,
    EXAMPLE,
    PRACTICE_QUESTION
}
