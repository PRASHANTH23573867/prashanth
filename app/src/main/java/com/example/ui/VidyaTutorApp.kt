package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.QuizUiState
import com.example.data.TutorTab
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.LearningLevelDialog
import com.example.ui.components.TutorTopBar
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SubjectsScreen
import com.example.ui.screens.TutorChatScreen
import com.example.viewmodel.TutorViewModel
import com.example.voice.VoiceController
import kotlinx.coroutines.launch

@Composable
fun VidyaTutorApp(viewModel: TutorViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val chatState by viewModel.chatState.collectAsStateWithLifecycle()
    val quizForm by viewModel.quizForm.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()

    val voiceController = remember(context) { VoiceController(context) }
    val speakingMessageId by voiceController.speakingMessageId.collectAsStateWithLifecycle()
    val isListening by voiceController.isListening.collectAsStateWithLifecycle()
    val partialTranscript by voiceController.partialTranscript.collectAsStateWithLifecycle()
    val voiceError by voiceController.voiceError.collectAsStateWithLifecycle()

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showLevelDialog by remember { mutableStateOf(false) }
    var lastAutoSpokenId by remember { mutableStateOf<String?>(null) }

    DisposableEffect(voiceController) {
        onDispose { voiceController.shutdown() }
    }

    LaunchedEffect(preferences.language) {
        voiceController.setLanguage(preferences.language)
    }

    // Automatically read out newly completed tutor replies when Voice Mode is enabled
    LaunchedEffect(chatState.latestCompletedTutorMessageId, preferences.isVoiceEnabled) {
        val completedId = chatState.latestCompletedTutorMessageId
        if (preferences.isVoiceEnabled && completedId != null && completedId != lastAutoSpokenId) {
            val message = chatState.messages.firstOrNull { it.id == completedId }
            if (message != null && message.text.isNotBlank()) {
                lastAutoSpokenId = completedId
                voiceController.speak(message.id, message.text, preferences.language)
            }
        }
    }

    val micDeniedMsg = stringResource(R.string.mic_permission_denied)

    val startVoiceCapture: () -> Unit = {
        voiceController.startListening(preferences.language) { spokenText ->
            viewModel.sendMessage(spokenText)
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceCapture()
        } else {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(micDeniedMsg)
            }
        }
    }

    val handleMicToggle: () -> Unit = {
        if (isListening) {
            voiceController.stopListening()
        } else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                startVoiceCapture()
            } else {
                recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    // Handle system Back cleanly across tabs and active quizzes
    BackHandler(enabled = activeTab != TutorTab.CHAT || quizState is QuizUiState.Active) {
        when {
            activeTab == TutorTab.QUIZ && quizState !is QuizUiState.Setup -> {
                viewModel.resetQuizToSetup()
            }
            activeTab != TutorTab.CHAT -> {
                viewModel.selectTab(TutorTab.CHAT)
            }
        }
    }

    val navItems = listOf(
        Triple(
            TutorTab.CHAT,
            stringResource(R.string.nav_tutor),
            Icons.AutoMirrored.Rounded.Chat to Icons.AutoMirrored.Outlined.Chat
        ),
        Triple(
            TutorTab.SUBJECTS,
            stringResource(R.string.nav_subjects),
            Icons.Rounded.AutoStories to Icons.Outlined.AutoStories
        ),
        Triple(
            TutorTab.QUIZ,
            stringResource(R.string.nav_quiz),
            Icons.Rounded.Quiz to Icons.Outlined.Quiz
        )
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    navItems.forEach { (tab, label, icons) ->
                        val selected = activeTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) icons.first else icons.second,
                                    contentDescription = label
                                )
                            },
                            label = { Text(label) },
                            modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = if (useNavigationRail) {
                    androidx.compose.foundation.layout.WindowInsets.navigationBars
                } else {
                    WindowInsets(0, 0, 0, 0)
                },
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TutorTopBar(
                        language = preferences.language,
                        learningLevel = preferences.learningLevel,
                        isVoiceEnabled = preferences.isVoiceEnabled,
                        showNewChatAction = activeTab == TutorTab.CHAT,
                        onLanguageClick = { showLanguageDialog = true },
                        onLevelClick = { showLevelDialog = true },
                        onToggleVoice = {
                            if (preferences.isVoiceEnabled) {
                                voiceController.stopSpeaking()
                            }
                            viewModel.toggleVoiceEnabled()
                        },
                        onNewChatClick = {
                            voiceController.stopSpeaking()
                            viewModel.startNewConversation()
                        }
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            navItems.forEach { (tab, label, icons) ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("nav_bar_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                when (activeTab) {
                    TutorTab.CHAT -> {
                        TutorChatScreen(
                            chatState = chatState,
                            language = preferences.language,
                            learningLevel = preferences.learningLevel,
                            speakingMessageId = speakingMessageId,
                            isListening = isListening,
                            partialTranscript = partialTranscript,
                            voiceError = voiceError,
                            onInputChange = viewModel::updateInputText,
                            onSendMessage = { viewModel.sendMessage() },
                            onSelectSubject = viewModel::selectSubjectInChat,
                            onSelectLearningLevel = viewModel::setLearningLevel,
                            onSpeakMessage = { msg ->
                                voiceController.speak(msg.id, msg.text, preferences.language)
                            },
                            onQuickFollowUp = viewModel::sendQuickFollowUp,
                            onLaunchQuiz = { viewModel.launchQuizForContext() },
                            onToggleMic = handleMicToggle,
                            onRetryError = viewModel::retryLastFailedMessage,
                            onDismissError = viewModel::dismissChatError,
                            onDismissVoiceError = voiceController::clearVoiceError,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    TutorTab.SUBJECTS -> {
                        SubjectsScreen(
                            language = preferences.language,
                            learningLevel = preferences.learningLevel,
                            onStartLesson = { subject, topic ->
                                voiceController.stopSpeaking()
                                viewModel.startGuidedLesson(subject, topic)
                            },
                            onStartQuiz = { subject, topic ->
                                voiceController.stopSpeaking()
                                viewModel.launchQuizForContext(subject, topic)
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    TutorTab.QUIZ -> {
                        QuizScreen(
                            quizForm = quizForm,
                            quizState = quizState,
                            language = preferences.language,
                            learningLevel = preferences.learningLevel,
                            onSelectSubject = viewModel::updateQuizSubject,
                            onTopicChange = viewModel::updateQuizTopic,
                            onSelectDifficulty = viewModel::updateQuizDifficulty,
                            onGenerateQuiz = { viewModel.generateQuiz() },
                            onSelectOption = viewModel::selectQuizOption,
                            onToggleHint = viewModel::toggleQuizHint,
                            onNextQuestion = {
                                voiceController.stopSpeaking()
                                viewModel.advanceQuizQuestion()
                            },
                            onResetToSetup = {
                                voiceController.stopSpeaking()
                                viewModel.resetQuizToSetup()
                            },
                            onDiscussMistake = { idx ->
                                voiceController.stopSpeaking()
                                viewModel.discussQuizMistakeWithTutor(idx)
                            },
                            onReviewAllMistakes = {
                                voiceController.stopSpeaking()
                                viewModel.reviewAllQuizMistakesWithTutor()
                            },
                            onSpeakText = { id, text ->
                                voiceController.speak(id, text, preferences.language)
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            selectedLanguage = preferences.language,
            onSelect = { viewModel.setLanguage(it) },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showLevelDialog) {
        LearningLevelDialog(
            selectedLevel = preferences.learningLevel,
            isGuidedMode = preferences.isGuidedMode,
            onSelectLevel = { viewModel.setLearningLevel(it) },
            onToggleGuidedMode = viewModel::toggleGuidedMode,
            onDismiss = { showLevelDialog = false }
        )
    }
}
