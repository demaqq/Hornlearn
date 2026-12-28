package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.VocabularyItemEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun SwipeFlashcardsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val vocabularyFromDb by viewModel.vocabularyList.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()

    // Fallback deck if DB is still initializing
    val deck = remember(vocabularyFromDb, selectedLanguage) {
        if (vocabularyFromDb.isNotEmpty()) {
            vocabularyFromDb.shuffled().toMutableStateList()
        } else {
            mutableStateListOf(
                VocabularyItemEntity("fc_1", selectedLanguage.id, "ሰላም", "Selam", "Peace / Hello", "Greeting", "Basics", "ሰላም! እንዴት ነህ?", "Hello! How are you?"),
                VocabularyItemEntity("fc_2", selectedLanguage.id, "አመሰግናለሁ", "Ameseginalehu", "Thank you", "Phrase", "Basics", "በጣም አመሰግናለሁ!", "Thank you very much!"),
                VocabularyItemEntity("fc_3", selectedLanguage.id, "መጽሐፍ", "Metṣ’ḥäf", "Book", "Noun", "Education", "መጽሐፍ አነባለሁ", "I read a book"),
                VocabularyItemEntity("fc_4", selectedLanguage.id, "ውሃ", "Wuha", "Water", "Noun", "Food", "ውሃ መጠጣት እፈልጋለሁ", "I want to drink water"),
                VocabularyItemEntity("fc_5", selectedLanguage.id, "ቡና", "Buna", "Coffee", "Noun", "Culture", "ኢትዮጵያዊ ቡና", "Ethiopian coffee")
            )
        }
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var masteredCount by remember { mutableIntStateOf(0) }
    var reviewCount by remember { mutableIntStateOf(0) }
    var isSessionComplete by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val dragOffsetX = remember { Animatable(0f) }
    val dragOffsetY = remember { Animatable(0f) }

    val currentCard = deck.getOrNull(currentIndex)

    // Play pronunciation when card appears
    LaunchedEffect(currentCard?.id) {
        if (currentCard != null) {
            isFlipped = false
            dragOffsetX.snapTo(0f)
            dragOffsetY.snapTo(0f)
            viewModel.speakText(currentCard.nativeText, currentCard.phonetic)
        }
    }

    fun handleSwipe(isMastered: Boolean) {
        val card = currentCard ?: return
        coroutineScope.launch {
            // Animate card off screen in the direction of swipe
            val targetX = if (isMastered) 1000f else -1000f
            dragOffsetX.animateTo(targetX, tween(250))

            if (isMastered) {
                masteredCount++
                viewModel.updateWordMastery(card.id, true)
            } else {
                reviewCount++
                viewModel.updateWordMastery(card.id, false)
                // Spaced Repetition: Re-queue card to reinforce retention
                deck.add(card)
            }

            if (currentIndex + 1 < deck.size) {
                currentIndex++
                isFlipped = false
                dragOffsetX.snapTo(0f)
                dragOffsetY.snapTo(0f)
            } else {
                isSessionComplete = true
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("exit_flashcards_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "🃏 Spaced Repetition Flashcards",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${selectedLanguage.flagEmoji} ${selectedLanguage.englishName}",
                            fontSize = 11.5.sp,
                            color = HornEmerald,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = HornGold.copy(alpha = 0.15f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("⭐", fontSize = 12.sp)
                            Text("${masteredCount * 15} XP", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HornGoldDark)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val total = deck.size.coerceAtLeast(1)
                val progressFraction = (currentIndex.toFloat() / total.toFloat()).coerceIn(0f, 1f)

                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = HornEmerald,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    ) { innerPadding ->
        if (isSessionComplete || currentCard == null) {
            FlashcardSessionSummary(
                masteredCount = masteredCount,
                reviewCount = reviewCount,
                totalReviewed = masteredCount + reviewCount,
                onRestart = {
                    currentIndex = 0
                    masteredCount = 0
                    reviewCount = 0
                    isSessionComplete = false
                },
                onFinish = onBack
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Status Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Card ${currentIndex + 1} of ${deck.size}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("❌ $reviewCount Again", fontSize = 12.sp, color = HornCrimson, fontWeight = FontWeight.SemiBold)
                        Text("✅ $masteredCount Mastered", fontSize = 12.sp, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                    }
                }

                // 3D Flip & Draggable Card Container
                val flipRotation by animateFloatAsState(
                    targetValue = if (isFlipped) 180f else 0f,
                    animationSpec = tween(400),
                    label = "CardFlipAnimation"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val offsetX = dragOffsetX.value
                    val rotationAngle = (offsetX / 25f).coerceIn(-15f, 15f)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .fillMaxHeight(0.95f)
                            .graphicsLayer {
                                translationX = offsetX
                                rotationZ = rotationAngle
                                rotationY = flipRotation
                                cameraDistance = 14f * density
                            }
                            .pointerInput(currentCard.id) {
                                detectDragGestures(
                                    onDragEnd = {
                                        if (dragOffsetX.value > 180f) {
                                            handleSwipe(true) // Swiped Right: Mastered
                                        } else if (dragOffsetX.value < -180f) {
                                            handleSwipe(false) // Swiped Left: Review Again
                                        } else {
                                            coroutineScope.launch {
                                                dragOffsetX.animateTo(0f, tween(200))
                                            }
                                        }
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        coroutineScope.launch {
                                            dragOffsetX.snapTo(dragOffsetX.value + dragAmount.x)
                                        }
                                    }
                                )
                            }
                            .clickable { isFlipped = !isFlipped }
                            .testTag("swipeable_flashcard"),
                        shape = RoundedCornerShape(24.dp),
                        color = PureWhite,
                        shadowElevation = 4.dp,
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, WhiteBorder)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (flipRotation <= 90f) {
                                // --- FRONT SIDE: Native Script & Audio ---
                                FlashcardFrontContent(
                                    card = currentCard,
                                    languageFlag = selectedLanguage.flagEmoji,
                                    onSpeak = {
                                        viewModel.speakText(currentCard.nativeText, currentCard.phonetic)
                                    }
                                )
                            } else {
                                // --- BACK SIDE: Meaning, Grammar & Example ---
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer { rotationY = 180f }
                                ) {
                                    FlashcardBackContent(
                                        card = currentCard,
                                        onSpeak = {
                                            viewModel.speakText(currentCard.nativeText, currentCard.phonetic)
                                        }
                                    )
                                }
                            }

                            // Dynamic Swipe Stamps Overlay
                            if (offsetX > 60f) {
                                val alpha = (offsetX / 200f).coerceIn(0f, 0.9f)
                                Surface(
                                    modifier = Modifier
                                        .padding(20.dp)
                                        .align(Alignment.TopStart),
                                    shape = RoundedCornerShape(12.dp),
                                    color = SuccessGreen.copy(alpha = alpha),
                                    border = androidx.compose.foundation.BorderStroke(2.dp, PureWhite)
                                ) {
                                    Text(
                                        text = "MASTERED ✅",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp,
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            } else if (offsetX < -60f) {
                                val alpha = (-offsetX / 200f).coerceIn(0f, 0.9f)
                                Surface(
                                    modifier = Modifier
                                        .padding(20.dp)
                                        .align(Alignment.TopEnd),
                                    shape = RoundedCornerShape(12.dp),
                                    color = HornCrimson.copy(alpha = alpha),
                                    border = androidx.compose.foundation.BorderStroke(2.dp, PureWhite)
                                ) {
                                    Text(
                                        text = "AGAIN 🔄",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp,
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Interactive Bottom Action Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Review Again
                    Button(
                        onClick = { handleSwipe(false) },
                        colors = ButtonDefaults.buttonColors(containerColor = HornCrimson.copy(alpha = 0.12f), contentColor = HornCrimson),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("flashcard_again_btn")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Again", modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AGAIN", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Center: Flip Card
                    Surface(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .clickable { isFlipped = !isFlipped }
                            .testTag("flashcard_flip_btn"),
                        color = WhiteSurfaceSubtle,
                        border = androidx.compose.foundation.BorderStroke(1.dp, WhiteBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Flip, contentDescription = "Flip", tint = TextDark, modifier = Modifier.size(24.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Right: Got It / Mastered
                    Button(
                        onClick = { handleSwipe(true) },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = PureWhite),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("flashcard_mastered_btn")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Mastered", modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("GOT IT", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun FlashcardFrontContent(
    card: VocabularyItemEntity,
    languageFlag: String,
    onSpeak: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Card Tags
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = WhiteSurfaceSubtle,
                border = androidx.compose.foundation.BorderStroke(1.dp, WhiteBorder)
            ) {
                Text(
                    text = "$languageFlag ${card.category}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = HornEmerald,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = HornGold.copy(alpha = 0.12f)
            ) {
                Text(
                    text = card.partOfSpeech,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = HornGoldDark,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Center: Giant Native Script
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = card.nativeText,
                fontWeight = FontWeight.Bold,
                fontSize = 42.sp,
                textAlign = TextAlign.Center,
                color = TextDark,
                lineHeight = 50.sp
            )

            if (card.phonetic.isNotEmpty()) {
                Text(
                    text = "[ ${card.phonetic} ]",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = HornEmeraldDark
                )
            }

            // Audio Speaker Button
            FilledTonalIconButton(
                onClick = onSpeak,
                colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = HornEmerald.copy(alpha = 0.12f)),
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Speak Pronunciation",
                    tint = HornEmerald,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Bottom Card Instructions
        Text(
            text = "👆 Tap card to flip • Swipe right when mastered",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = TextMuted
        )
    }
}

@Composable
private fun FlashcardBackContent(
    card: VocabularyItemEntity,
    onSpeak: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = HornEmerald.copy(alpha = 0.12f)
            ) {
                Text(
                    text = "Meaning & Context",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = HornEmerald,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            IconButton(onClick = onSpeak, modifier = Modifier.size(36.dp)) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Hear Again", tint = HornEmerald, modifier = Modifier.size(22.dp))
            }
        }

        // Center: English Translation & Grammar
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = card.englishMeaning,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                textAlign = TextAlign.Center,
                color = TextDark
            )

            Text(
                text = "${card.nativeText} • [ ${card.phonetic} ]",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = HornEmeraldDark
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Example Sentence Box
            if (card.exampleNative.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WhiteSurfaceSubtle,
                    border = androidx.compose.foundation.BorderStroke(1.dp, WhiteBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Cultural Example:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted
                        )
                        Text(
                            text = card.exampleNative,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextDark
                        )
                        if (card.exampleEnglish.isNotEmpty()) {
                            Text(
                                text = "\"${card.exampleEnglish}\"",
                                fontSize = 12.5.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }

        // Bottom Actions Reminder
        Text(
            text = "⬅️ Swipe Left for Again • ➡️ Swipe Right for Mastered",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextMuted
        )
    }
}

@Composable
private fun FlashcardSessionSummary(
    masteredCount: Int,
    reviewCount: Int,
    totalReviewed: Int,
    onRestart: () -> Unit,
    onFinish: () -> Unit
) {
    val retentionRate = if (totalReviewed > 0) ((masteredCount.toFloat() / totalReviewed) * 100).toInt() else 100

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        color = PureWhite
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🎉", fontSize = 54.sp)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Flashcard Session Completed!",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                textAlign = TextAlign.Center,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Spaced repetition practice updated in your Room vault.",
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Score Summary Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = WhiteSurfaceSubtle,
                border = androidx.compose.foundation.BorderStroke(1.dp, WhiteBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$retentionRate%", fontWeight = FontWeight.Bold, fontSize = 26.sp, color = HornEmerald)
                        Text("Retention", fontSize = 12.sp, color = TextMuted)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$masteredCount", fontWeight = FontWeight.Bold, fontSize = 26.sp, color = SuccessGreen)
                        Text("Mastered", fontSize = 12.sp, color = TextMuted)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("+${masteredCount * 15}", fontWeight = FontWeight.Bold, fontSize = 26.sp, color = HornGoldDark)
                        Text("XP Earned", fontSize = 12.sp, color = TextMuted)
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = onRestart,
                colors = ButtonDefaults.buttonColors(containerColor = HornEmerald),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("flashcards_restart_btn")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Practice Again")
                Spacer(modifier = Modifier.width(8.dp))
                Text("PRACTICE AGAIN", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onFinish,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("flashcards_done_btn")
            ) {
                Text("FINISH & RETURN", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
            }
        }
    }
}
