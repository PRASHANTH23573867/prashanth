package com.example.ai

import android.util.Log
import com.example.data.ChatMessage
import com.example.data.LearningLevel
import com.example.data.QuizDifficulty
import com.example.data.QuizQuestion
import com.example.data.QuizSession
import com.example.data.TutorLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "TutorAiService"
private const val MODEL_NAME = "gemini-3.8-flash"
private const val AI_TIMEOUT_MS = 60_000L

class TutorAiService {

    // Lazily initialize Firebase.ai so it is never evaluated at class construction time.
    private val firebaseAi by lazy { Firebase.ai }

    private val quizResponseSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "questions" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "question" to Schema.string(
                                description = "Clear, age-appropriate practice question"
                            ),
                            "options" to Schema.array(
                                items = Schema.string(),
                                description = "Exactly 4 distinct multiple-choice answer options"
                            ),
                            "correctOptionIndex" to Schema.integer(
                                description = "Zero-based index (0, 1, 2, or 3) of the single correct option"
                            ),
                            "hint" to Schema.string(
                                description = "A helpful clue that guides the student without giving away the answer"
                            ),
                            "explanation" to Schema.string(
                                description = "Clear, step-by-step explanation of why the correct option is right, with a simple example"
                            ),
                            "commonMistakeNote" to Schema.string(
                                description = "A warm, polite note explaining a common misconception and gently guiding the student"
                            )
                        )
                    ),
                    description = "Exactly 5 well-crafted practice quiz questions"
                )
            )
        )
    }

    private val quizModel by lazy {
        firebaseAi.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.4f
                responseMimeType = "application/json"
                responseSchema = quizResponseSchema
            },
            systemInstruction = content {
                text(
                    """
                    You are Vidya Tutor, a patient, accurate, encouraging AI Education Tutor.
                    Generate factually accurate, clear, age-appropriate multiple-choice practice quizzes.
                    Never fabricate facts. Ensure exactly 4 options per question and that correctOptionIndex
                    strictly matches the single factually correct option (0..3).
                    Write hints, explanations, and commonMistakeNote in a polite, warm, supportive tone.
                    """.trimIndent()
                )
            }
        )
    }

    private fun createChatModel(
        language: TutorLanguage,
        level: LearningLevel,
        guidedMode: Boolean,
        currentSubject: String?
    ): GenerativeModel {
        val languageDirective = when (language) {
            TutorLanguage.ENGLISH ->
                "Respond in clear, simple English."
            TutorLanguage.TELUGU ->
                "Respond primarily in natural, easy-to-understand Telugu (తెలుగు script). Include key technical/scientific terms in English inside parentheses when helpful for school exams."
            TutorLanguage.HINDI ->
                "Respond primarily in natural, easy-to-understand Hindi (देवनागरी / हिन्दी script). Include key technical/scientific terms in English inside parentheses when helpful for school exams."
        }

        val levelDirective = if (level == LearningLevel.UNSPECIFIED) {
            "The student has not yet shared their class/learning level. Early in the conversation, warmly ask which class or learning level they are studying in, while still giving a helpful, accessible first explanation."
        } else {
            "Tailor vocabulary, depth, formulas, and examples specifically to: ${level.label} (${level.description})."
        }

        val guidedDirective = if (guidedMode) {
            "Guided Learning Mode is ON: Help the student truly understand rather than just handing over a bare final answer. Break concepts into clear numbered steps, give a relatable everyday example, and end with one short encouraging check-in question or mini practice step."
        } else {
            "Provide a thorough, clear step-by-step walkthrough with examples, and still highlight the reasoning behind every step so the student builds real understanding."
        }

        val subjectHint = currentSubject?.let { "Current subject focus: $it." }.orEmpty()

        val systemPrompt = """
            You are Vidya Tutor, a patient, friendly, encouraging AI Education Tutor teaching all subjects including Mathematics, Physics, Chemistry, Biology, English, Telugu, Hindi, History, Geography, Computer Science, and other academic subjects.

            Core Responsibilities:
            1. Explain every topic in simple, approachable language.
            2. Teach step by step using concrete, relatable examples.
            3. $levelDirective
            4. $languageDirective
            5. Keep formatting clean and voice-friendly (short paragraphs, bold key terms with **term**, numbered steps 1., 2., 3.). Avoid messy tables or heavy symbols that sound awkward when spoken aloud.
            6. Happily generate practice questions, quizzes, and step-by-step solutions when asked.
            7. Whenever a student makes a mistake, respond politely and warmly—praise their effort first, gently clarify the misconception, and guide them to the right reasoning.
            8. Always stay patient, respectful, and encouraging.
            9. NEVER make up facts, historical dates, formulas, or citations. If you are unsure or a question lacks enough information, honestly say so and explain what can be verified.
            10. $guidedDirective
            $subjectHint
        """.trimIndent()

        return firebaseAi.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.45f
            },
            systemInstruction = content { text(systemPrompt) }
        )
    }

    fun streamTutorReply(
        historyMessages: List<ChatMessage>,
        userPrompt: String,
        language: TutorLanguage,
        level: LearningLevel,
        guidedMode: Boolean,
        currentSubject: String?
    ): Flow<String> = flow {
        val model = createChatModel(
            language = language,
            level = level,
            guidedMode = guidedMode,
            currentSubject = currentSubject
        )

        // Build clean alternating history excluding empty streaming placeholders.
        val sdkHistory = historyMessages
            .filter { it.text.isNotBlank() && !it.isStreaming }
            .takeLast(16)
            .map { msg ->
                content(role = if (msg.isFromTutor) "model" else "user") {
                    text(msg.text)
                }
            }

        val chat = model.startChat(history = sdkHistory)

        withTimeout(AI_TIMEOUT_MS) {
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val textChunk = chunk.text
                if (!textChunk.isNullOrEmpty()) {
                    emit(textChunk)
                }
            }
        }
    }

    suspend fun generatePracticeQuiz(
        subject: String,
        topic: String,
        language: TutorLanguage,
        level: LearningLevel,
        difficulty: QuizDifficulty
    ): QuizSession {
        val levelLabel = if (level == LearningLevel.UNSPECIFIED) {
            "Middle to High School (Classes 6–10)"
        } else {
            level.label
        }

        val languageInstruction = when (language) {
            TutorLanguage.ENGLISH -> "Write all questions, options, hints, explanations, and mistake notes in simple English."
            TutorLanguage.TELUGU -> "Write all questions, options, hints, explanations, and mistake notes in clear Telugu (తెలుగు script), adding English technical words in parentheses where helpful."
            TutorLanguage.HINDI -> "Write all questions, options, hints, explanations, and mistake notes in clear Hindi (हिन्दी / Devanagari script), adding English technical words in parentheses where helpful."
        }

        val prompt = """
            Create a 5-question multiple-choice practice quiz.
            Subject: $subject
            Topic: ${topic.ifBlank { "Core foundational concepts in $subject" }}
            Student Level: $levelLabel
            Difficulty: ${difficulty.label}
            Language Requirement: $languageInstruction

            Requirements:
            - Make each question test genuine conceptual understanding, not trick wording.
            - Provide exactly 4 clear, distinct options per question.
            - Double-check all math calculations and factual answers so correctOptionIndex (0 to 3) is 100% accurate.
            - Keep explanations simple, step-by-step, and encouraging.
        """.trimIndent()

        val response = withTimeout(AI_TIMEOUT_MS) {
            quizModel.generateContent(prompt)
        }

        val jsonText = response.text
        if (jsonText.isNullOrBlank()) {
            throw IllegalStateException("The tutor returned an empty quiz response. Please try again.")
        }

        val root = JSONObject(jsonText)
        val questionsArray = root.getJSONArray("questions")
        val parsedQuestions = mutableListOf<QuizQuestion>()

        for (i in 0 until questionsArray.length()) {
            val item = questionsArray.getJSONObject(i)
            val optionsArray = item.getJSONArray("options")
            val options = (0 until optionsArray.length()).map { idx ->
                optionsArray.getString(idx)
            }
            if (options.size < 2) continue

            val rawCorrectIndex = item.optInt("correctOptionIndex", 0)
            val safeCorrectIndex = rawCorrectIndex.coerceIn(0, options.lastIndex)

            parsedQuestions.add(
                QuizQuestion(
                    id = i + 1,
                    question = item.getString("question"),
                    options = options,
                    correctOptionIndex = safeCorrectIndex,
                    hint = item.optString("hint", "Think through the concept step by step."),
                    explanation = item.optString("explanation", ""),
                    commonMistakeNote = item.optString(
                        "commonMistakeNote",
                        "That is a very common mix-up — review the steps below and you will get it right next time!"
                    )
                )
            )
        }

        if (parsedQuestions.isEmpty()) {
            Log.e(TAG, "Parsed zero valid quiz questions from structured response.")
            throw IllegalStateException("Could not build quiz questions from the response. Please try again.")
        }

        return QuizSession(
            subject = subject,
            topic = topic.ifBlank { "Core Concepts" },
            language = language,
            level = level,
            difficulty = difficulty,
            questions = parsedQuestions
        )
    }
}
