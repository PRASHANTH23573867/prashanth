package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LearningLevel
import com.example.data.QuizDifficulty
import com.example.data.QuizUiState
import com.example.data.SubjectCatalog
import com.example.data.TutorLanguage
import com.example.ui.components.FormattedTutorText
import com.example.viewmodel.QuizFormState

@Composable
fun QuizScreen(
    quizForm: QuizFormState,
    quizState: QuizUiState,
    language: TutorLanguage,
    learningLevel: LearningLevel,
    onSelectSubject: (String) -> Unit,
    onTopicChange: (String) -> Unit,
    onSelectDifficulty: (QuizDifficulty) -> Unit,
    onGenerateQuiz: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onToggleHint: () -> Unit,
    onNextQuestion: () -> Unit,
    onResetToSetup: () -> Unit,
    onDiscussMistake: (Int) -> Unit,
    onReviewAllMistakes: () -> Unit,
    onSpeakText: (id: String, text: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (quizState) {
                is QuizUiState.Setup -> {
                    QuizSetupSection(
                        form = quizForm,
                        language = language,
                        learningLevel = learningLevel,
                        onSelectSubject = onSelectSubject,
                        onTopicChange = onTopicChange,
                        onSelectDifficulty = onSelectDifficulty,
                        onGenerateQuiz = onGenerateQuiz
                    )
                }

                is QuizUiState.Loading -> {
                    QuizLoadingCard(subject = quizState.subject, topic = quizState.topic)
                }

                is QuizUiState.Error -> {
                    QuizErrorCard(
                        message = quizState.message,
                        onRetry = onGenerateQuiz,
                        onBack = onResetToSetup
                    )
                }

                is QuizUiState.Active -> {
                    if (quizState.isCompleted) {
                        QuizSummarySection(
                            state = quizState,
                            onDiscussMistake = onDiscussMistake,
                            onReviewAllMistakes = onReviewAllMistakes,
                            onTryAnother = onResetToSetup
                        )
                    } else {
                        QuizPlayerSection(
                            state = quizState,
                            onSelectOption = onSelectOption,
                            onToggleHint = onToggleHint,
                            onNextQuestion = onNextQuestion,
                            onDiscussMistake = { onDiscussMistake(quizState.currentIndex) },
                            onSpeakText = onSpeakText,
                            onExitQuiz = onResetToSetup
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizSetupSection(
    form: QuizFormState,
    language: TutorLanguage,
    learningLevel: LearningLevel,
    onSelectSubject: (String) -> Unit,
    onTopicChange: (String) -> Unit,
    onSelectDifficulty: (QuizDifficulty) -> Unit,
    onGenerateQuiz: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Quiz,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.quiz_header_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(R.string.quiz_header_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            }
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "1. Choose Subject",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(SubjectCatalog.allSubjects.filterNot { it.isCustom }) { subject ->
                    val selected = form.selectedSubject.equals(subject.name, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectSubject(subject.name) },
                        label = { Text(subject.name) },
                        leadingIcon = {
                            Icon(
                                imageVector = subject.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("quiz_subject_chip_${subject.id}")
                    )
                }
            }

            Text(
                text = "2. Topic (Optional)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = form.topicInput,
                onValueChange = onTopicChange,
                placeholder = { Text(stringResource(R.string.quiz_topic_placeholder)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_topic_input")
            )

            Text(
                text = "3. Difficulty",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuizDifficulty.entries.forEach { diff ->
                    val isSelected = diff == form.difficulty
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        },
                        border = if (isSelected) {
                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
                        } else {
                            null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectDifficulty(diff) }
                            .testTag("quiz_diff_${diff.name.lowercase()}")
                    ) {
                        Text(
                            text = diff.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Language: ${language.nativeLabel}  •  Level: ${learningLevel.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }

            Button(
                onClick = onGenerateQuiz,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("generate_quiz_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Quiz,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.quiz_generate_btn),
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun QuizLoadingCard(subject: String, topic: String) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_loading_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_tutor_avatar),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
            )
            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
            Text(
                text = stringResource(R.string.quiz_generating),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (topic.isNotBlank()) "$subject • $topic" else subject,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun QuizErrorCard(
    message: String,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_error_card")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "Could not generate quiz",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Change Topic")
                }
                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quiz_retry_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_retry))
                }
            }
        }
    }
}

@Composable
private fun QuizPlayerSection(
    state: QuizUiState.Active,
    onSelectOption: (Int) -> Unit,
    onToggleHint: () -> Unit,
    onNextQuestion: () -> Unit,
    onDiscussMistake: () -> Unit,
    onSpeakText: (id: String, text: String) -> Unit,
    onExitQuiz: () -> Unit
) {
    val question = state.currentQuestion
    val total = state.session.questions.size
    val selectedOption = state.selectedOptionForCurrent
    val isAnswered = selectedOption != null
    val isCorrect = selectedOption == question.correctOptionIndex
    val optionLabels = listOf("A", "B", "C", "D")

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Question ${state.currentIndex + 1} of $total",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "${state.session.subject} • ${state.session.topic}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(onClick = onExitQuiz) {
            Text("Exit")
        }
    }

    LinearProgressIndicator(
        progress = { (state.currentIndex + 1f) / total.toFloat() },
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(999.dp))
    )

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                FormattedTutorText(
                    text = question.question,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { onSpeakText("quiz_q_${question.id}", question.question) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("speak_quiz_question")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.action_listen_reply),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (!isAnswered) {
                TextButton(
                    onClick = onToggleHint,
                    modifier = Modifier.testTag("quiz_hint_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (state.showHint) R.string.quiz_hint_hide else R.string.quiz_hint_show
                        )
                    )
                }

                AnimatedVisibility(visible = state.showHint) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = question.hint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        question.options.forEachIndexed { index, optionText ->
            val isThisSelected = selectedOption == index
            val isThisCorrect = index == question.correctOptionIndex

            val containerColor = when {
                !isAnswered -> MaterialTheme.colorScheme.surfaceContainerLowest
                isThisCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                isThisSelected -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            }

            val borderColor = when {
                !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                isThisCorrect -> MaterialTheme.colorScheme.tertiary
                isThisSelected -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = containerColor,
                border = BorderStroke(if (isThisSelected || (isAnswered && isThisCorrect)) 1.8.dp else 1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !isAnswered) { onSelectOption(index) }
                    .testTag("quiz_option_$index")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isAnswered && isThisCorrect -> MaterialTheme.colorScheme.tertiary
                                    isAnswered && isThisSelected -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.primaryContainer
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = optionLabels.getOrElse(index) { "${index + 1}" },
                            style = MaterialTheme.typography.labelLarge,
                            color = when {
                                isAnswered && isThisCorrect -> MaterialTheme.colorScheme.onTertiary
                                isAnswered && isThisSelected -> MaterialTheme.colorScheme.onError
                                else -> MaterialTheme.colorScheme.onPrimaryContainer
                            }
                        )
                    }

                    Text(
                        text = optionText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    if (isAnswered && isThisCorrect) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Correct option",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    } else if (isAnswered && isThisSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Cancel,
                            contentDescription = "Selected incorrect option",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    AnimatedVisibility(visible = isAnswered) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isCorrect) {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f)
                }
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (isCorrect) {
                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quiz_feedback_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(
                            if (isCorrect) R.string.quiz_correct_heading else R.string.quiz_mistake_heading
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isCorrect) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        }
                    )
                    IconButton(
                        onClick = {
                            val spoken = if (isCorrect) {
                                question.explanation
                            } else {
                                "${question.commonMistakeNote} ${question.explanation}"
                            }
                            onSpeakText("quiz_exp_${question.id}", spoken)
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.action_listen_reply),
                            tint = if (isCorrect) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            }
                        )
                    }
                }

                if (!isCorrect && question.commonMistakeNote.isNotBlank()) {
                    Text(
                        text = question.commonMistakeNote,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }

                FormattedTutorText(
                    text = question.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isCorrect) {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    }
                )

                if (!isCorrect) {
                    OutlinedButton(
                        onClick = onDiscussMistake,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("discuss_mistake_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.quiz_discuss_tutor))
                    }
                }

                Button(
                    onClick = onNextQuestion,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("quiz_next_button")
                ) {
                    Text(
                        text = stringResource(
                            if (state.currentIndex < total - 1) {
                                R.string.quiz_next_question
                            } else {
                                R.string.quiz_view_results
                            }
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizSummarySection(
    state: QuizUiState.Active,
    onDiscussMistake: (Int) -> Unit,
    onReviewAllMistakes: () -> Unit,
    onTryAnother: () -> Unit
) {
    val total = state.session.questions.size
    val score = state.correctCount
    val encouragement = when {
        score == total -> "Outstanding work! You understood every single concept cleanly."
        score >= (total * 0.7).toInt() -> "Great job! You have a strong grasp of this topic, and reviewing the missed steps will make it even sharper."
        else -> "Well done for practicing! Every mistake is a stepping stone — let's walk through the tricky parts together."
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_summary_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.size(30.dp)
                )
            }

            Text(
                text = stringResource(R.string.quiz_summary_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Text(
                text = "$score / $total Correct",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = encouragement,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onTryAnother,
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .testTag("quiz_new_button")
        ) {
            Text(stringResource(R.string.quiz_try_another))
        }

        if (score < total) {
            Button(
                onClick = onReviewAllMistakes,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ),
                modifier = Modifier
                    .weight(1.35f)
                    .height(50.dp)
                    .testTag("review_all_mistakes_button")
            ) {
                Text(stringResource(R.string.quiz_review_with_tutor))
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        state.session.questions.forEachIndexed { idx, q ->
            val picked = state.selectedAnswers[idx]
            val wasCorrect = picked == q.correctOptionIndex
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(
                    1.dp,
                    if (wasCorrect) {
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (wasCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = if (wasCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Q${idx + 1}: ${q.question}",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "Correct answer: ${q.options.getOrElse(q.correctOptionIndex) { "" }}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = q.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!wasCorrect) {
                        TextButton(
                            onClick = { onDiscussMistake(idx) },
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Text(stringResource(R.string.quiz_discuss_tutor))
                        }
                    }
                }
            }
        }
    }
}
