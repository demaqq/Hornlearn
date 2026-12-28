package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.QuestionType
import com.example.data.repository.BilingualTranslationEngine
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun LessonQuizScreen(
    viewModel: MainViewModel,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lesson by viewModel.activeLesson.collectAsState()
    val questionIdx by viewModel.currentQuestionIndex.collectAsState()
    val selectedAnswer by viewModel.selectedAnswerIndex.collectAsState()
    val isChecked by viewModel.isAnswerChecked.collectAsState()
    val isCorrect by viewModel.isAnswerCorrect.collectAsState()
    val lessonCompleted by viewModel.lessonCompleted.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val nativeLanguage by viewModel.nativeLanguage.collectAsState()

    val currentQuestion = lesson?.questions?.getOrNull(questionIdx)
    val bilingualQ = remember(currentQuestion, selectedLanguage.id, nativeLanguage.id) {
        currentQuestion?.let {
            BilingualTranslationEngine.buildBilingualQuestion(
                question = it,
                targetLanguageId = selectedLanguage.id,
                nativeLanguageId = nativeLanguage.id
            )
        }
    }

    if (lesson == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No active lesson.")
        }
        return
    }

    if (lessonCompleted) {
        LessonCompletionOverlay(
            xpReward = lesson?.xpReward ?: 20,
            gemReward = lesson?.gemReward ?: 5,
            onFinish = onFinish
        )
        return
    }

    val totalQuestions = lesson?.questions?.size ?: 1
    val progressFraction = (questionIdx + 1).toFloat() / totalQuestions

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onFinish,
                        modifier = Modifier.testTag("exit_quiz_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Quiz")
                    }

                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .height(10.dp)
                            .clip(CircleShape),
                        color = HornEmerald,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    // Bilingual Language Pair Badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = HornEmerald.copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HornEmerald.copy(alpha = 0.3f)),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = "${nativeLanguage.flagEmoji} ➔ ${selectedLanguage.flagEmoji}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = "${questionIdx + 1}/$totalQuestions",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        },
        bottomBar = {
            // Bottom Verification Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = when {
                    !isChecked -> MaterialTheme.colorScheme.surface
                    isCorrect -> CorrectBg
                    else -> WrongBg
                },
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isChecked) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (isCorrect) "🎉 Excellent! (ትክክል ነው)" else "❌ Not quite right (እንደገና ይሞክሩ)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = if (isCorrect) HornEmeraldDark else HornCrimson
                            )
                        }

                        if (!isCorrect && currentQuestion != null) {
                            val correctOpt = bilingualQ?.options?.getOrNull(currentQuestion.correctAnswerIndex)
                            val correctText = if (correctOpt != null && correctOpt.translation.isNotBlank() && correctOpt.translation != correctOpt.text) {
                                "${correctOpt.text} (${correctOpt.translation})"
                            } else {
                                currentQuestion.options.getOrNull(currentQuestion.correctAnswerIndex) ?: ""
                            }
                            Text(
                                text = "Correct answer: $correctText",
                                fontSize = 14.sp,
                                color = HornCrimson,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Button(
                            onClick = { viewModel.nextQuestion() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCorrect) SuccessGreen else HornCrimson
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("continue_quiz_button")
                        ) {
                            Text("CONTINUE", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.checkAnswer() },
                            enabled = selectedAnswer != null,
                            colors = ButtonDefaults.buttonColors(containerColor = HornEmerald),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("check_answer_button")
                        ) {
                            Text("CHECK ANSWER", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            currentQuestion?.let { q ->
                // Auto-play correct pronunciation on question entry using Android TTS
                LaunchedEffect(q.id) {
                    if (q.targetWordOrPhrase.isNotEmpty()) {
                        viewModel.speakText(q.targetWordOrPhrase, q.phoneticTransliteration)
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Bilingual Prompts
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = bilingualQ?.promptNative ?: q.prompt,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (bilingualQ != null && bilingualQ.promptPrimary.isNotBlank() && bilingualQ.promptPrimary != bilingualQ.promptNative) {
                            Text(
                                text = bilingualQ.promptPrimary,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    if (q.targetWordOrPhrase.isNotEmpty()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { viewModel.speakText(q.targetWordOrPhrase, q.phoneticTransliteration) },
                            color = HornEmerald.copy(alpha = 0.08f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, HornEmerald.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = q.targetWordOrPhrase,
                                            fontSize = 30.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = HornEmerald
                                        )
                                        if (q.phoneticTransliteration.isNotEmpty()) {
                                            Text(
                                                text = "[ ${q.phoneticTransliteration} ]",
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { viewModel.speakText(q.targetWordOrPhrase, q.phoneticTransliteration) },
                                        modifier = Modifier.testTag("audio_speak_button")
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Listen Pronunciation",
                                            tint = HornEmerald,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }

                                // Prominent Bilingual Translation Badge
                                val targetTrans = bilingualQ?.targetTranslation ?: ""
                                if (targetTrans.isNotBlank() && targetTrans != q.targetWordOrPhrase) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, HornGold.copy(alpha = 0.45f)),
                                        shadowElevation = 1.dp
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(nativeLanguage.flagEmoji, fontSize = 16.sp)
                                            Text(
                                                text = "${nativeLanguage.nativeName} ትርጉም: ",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = targetTrans,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "🔊 Tap anywhere to replay pronunciation",
                                    fontSize = 11.sp,
                                    color = HornEmeraldDark,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Cultural Tip Callout
                    val culturalTip = bilingualQ?.culturalTip ?: q.culturalTip
                    culturalTip?.let { tip ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp)),
                            color = HornGold.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("💡", fontSize = 18.sp)
                                Text(
                                    text = tip,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Options List with Bilingual Translation in User's Native Tongue
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        q.options.forEachIndexed { index, option ->
                            val isSelected = (selectedAnswer == index)
                            val optionColor = when {
                                isChecked && isSelected && isCorrect -> SuccessGreen
                                isChecked && isSelected && !isCorrect -> HornCrimson
                                isSelected -> HornEmerald
                                else -> MaterialTheme.colorScheme.surface
                            }

                            val bOption = bilingualQ?.options?.getOrNull(index)

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(enabled = !isChecked) { viewModel.selectAnswer(index) }
                                    .testTag("quiz_option_$index"),
                                color = if (isSelected) optionColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) optionColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                ),
                                shadowElevation = 2.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = bOption?.text ?: option,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) optionColor else MaterialTheme.colorScheme.onSurface
                                        )

                                        // Bilingual Subtitle in Learner's Native Language
                                        if (bOption != null && bOption.translation.isNotBlank() && bOption.translation != bOption.text) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.padding(top = 3.dp)
                                            ) {
                                                Text(nativeLanguage.flagEmoji, fontSize = 12.sp)
                                                Text(
                                                    text = bOption.translation,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isSelected) optionColor else MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Quick TTS speaker button for this option
                                        IconButton(
                                            onClick = { viewModel.speakText(option, "") },
                                            modifier = Modifier.size(32.dp).testTag("tts_option_$index")
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "Hear Option",
                                                tint = HornEmerald.copy(alpha = 0.8f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Text(
                                            text = "${index + 1}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonCompletionOverlay(
    xpReward: Int,
    gemReward: Int,
    onFinish: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HornEmerald)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("🎉", fontSize = 64.sp)
            Text(
                text = "Lesson Complete!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "You've mastered new East African phrases!",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("⭐", fontSize = 24.sp)
                        Text("+$xpReward XP", fontWeight = FontWeight.Bold, color = TextDark)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("💎", fontSize = 24.sp)
                        Text("+$gemReward Gems", fontWeight = FontWeight.Bold, color = TextDark)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onFinish,
                colors = ButtonDefaults.buttonColors(containerColor = HornGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("finish_lesson_button")
            ) {
                Text("CONTINUE TO HOME", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 16.sp)
            }
        }
    }
}
