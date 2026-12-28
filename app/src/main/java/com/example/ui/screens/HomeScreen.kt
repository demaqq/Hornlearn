package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.*
import com.example.data.repository.LanguageRepository
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    repository: LanguageRepository,
    onNavigateToLanguages: () -> Unit,
    onStartLesson: (Lesson) -> Unit,
    onNavigateToFlashcards: () -> Unit = {},
    onNavigateToLeaderboard: () -> Unit = {},
    onNavigateToAltHub: (AltLearningTab) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val nativeLanguage by viewModel.nativeLanguage.collectAsState()
    val progress by viewModel.userProgress.collectAsState()
    val completedLessonIds by viewModel.completedLessonIds.collectAsState()
    val vocabularyList by viewModel.vocabularyList.collectAsState()
    val leaderboardList by viewModel.globalLeaderboard.collectAsState()
    val curriculumUnits by viewModel.curriculumUnits.collectAsState()
    val selectedTier by viewModel.selectedProficiencyTier.collectAsState()

    var selectedLessonForStart by remember { mutableStateOf<Lesson?>(null) }

    val allLessons = remember(curriculumUnits) {
        curriculumUnits.flatMap { it.lessons }.distinctBy { it.id }
    }

    val displayUnits = remember(curriculumUnits, selectedTier) {
        if (selectedTier == null) curriculumUnits
        else curriculumUnits.filter { it.tier == selectedTier }
    }

    val brandColor = Color(selectedLanguage.primaryColorHex)

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Premium Language Header Hero Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onNavigateToLanguages() }
                        .testTag("language_header_banner"),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 3.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, brandColor.copy(alpha = 0.3f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(brandColor.copy(alpha = 0.12f), Color.Transparent)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(selectedLanguage.flagEmoji, fontSize = 24.sp)
                                    Text(
                                        text = selectedLanguage.englishName,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = brandColor.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = selectedLanguage.nativeName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = brandColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = selectedLanguage.description,
                                    fontSize = 12.5.sp,
                                    lineHeight = 17.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = HornEmerald.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, HornEmerald.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = "🗣️ ${nativeLanguage.nativeName} ➔ 🎯 ${selectedLanguage.nativeName}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = HornEmeraldDark,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = "📚 ${allLessons.size} Lessons in ${curriculumUnits.size} Units",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = brandColor.copy(alpha = 0.15f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Switch Language",
                                        tint = brandColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Interactive Daily Learning Goal Progress Ring Card
            item {
                val goalMinutes = progress.dailyGoalMinutes.coerceAtLeast(5)
                val practicedMinutes = progress.minutesPracticedToday
                val progressFraction = (practicedMinutes.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)
                val animatedProgress by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = progressFraction,
                    animationSpec = androidx.compose.animation.core.tween(durationMillis = 700),
                    label = "GoalRingProgress"
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .testTag("daily_goal_card"),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.5.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, brandColor.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("🎯", fontSize = 22.sp)
                                Column {
                                    Text(
                                        text = "Daily Learning Goal",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (practicedMinutes >= goalMinutes)
                                            "Goal Achieved! 🎉 2x Streak Active"
                                        else
                                            "${goalMinutes - practicedMinutes} min remaining today",
                                        fontSize = 11.5.sp,
                                        color = if (practicedMinutes >= goalMinutes) HornEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = { viewModel.addMinutesPracticed(5) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("add_5_min_practice")
                            ) {
                                Text("+5m Drill", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Progress Ring with time text inside
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(92.dp)
                            ) {
                                CircularProgressIndicator(
                                    progress = { 1f },
                                    modifier = Modifier.fillMaxSize(),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    strokeWidth = 9.dp
                                )
                                CircularProgressIndicator(
                                    progress = { animatedProgress },
                                    modifier = Modifier.fillMaxSize(),
                                    color = if (practicedMinutes >= goalMinutes) HornEmerald else brandColor,
                                    strokeWidth = 9.dp
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${practicedMinutes}/${goalMinutes}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "mins",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Goal Target Controls & Description
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Choose your daily commitment:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(10, 20, 30).forEach { mins ->
                                        val isSelected = (goalMinutes == mins)
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { viewModel.setDailyGoalMinutes(mins) },
                                            label = {
                                                Text(
                                                    text = "${mins}m",
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    fontSize = 12.sp
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = brandColor,
                                                selectedLabelColor = Color.White
                                            ),
                                            modifier = Modifier.testTag("goal_chip_${mins}m")
                                        )
                                    }
                                }

                                Text(
                                    text = "🔥 Protect your ${progress.streakDays}-day streak by completing lessons & mini games daily.",
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Advanced Alternative Learning Methodologies Hub (Stories, Dialogues, Pimsleur Audio, Grammar Matrix, Cloze)
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, brandColor.copy(alpha = 0.3f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("pro_learning_hub_banner")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(brandColor.copy(alpha = 0.12f), Color.Transparent)
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = brandColor.copy(alpha = 0.2f),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("⚡", fontSize = 18.sp)
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Advanced Learning Hub",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Stories • Dialogues • Audio Recall • Grammar",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = brandColor
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = { onNavigateToAltHub(AltLearningTab.STORIES) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = brandColor.copy(alpha = 0.2f)),
                                modifier = Modifier.testTag("open_alt_hub_btn")
                            ) {
                                Text(
                                    text = "Explore All",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = brandColor
                                )
                            }
                        }

                        // Horizontal Quick Method Selector Pills
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, brandColor.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onNavigateToAltHub(AltLearningTab.STORIES) }
                                        .testTag("quick_mode_stories")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp).width(130.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("📖 Parallel Stories", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Text("Dual-text reader with line audio", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("MeloLingua style", fontSize = 9.5.sp, color = brandColor, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, brandColor.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onNavigateToAltHub(AltLearningTab.DIALOGUES) }
                                        .testTag("quick_mode_dialogues")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp).width(130.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("💬 Live Dialogues", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Text("Market & cafe roleplays", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Babbel / Busuu style", fontSize = 9.5.sp, color = brandColor, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, brandColor.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onNavigateToAltHub(AltLearningTab.AUDIO_IMMERSION) }
                                        .testTag("quick_mode_audio")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp).width(130.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("🎙️ Audio Recall", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Text("Hands-free speaking & audio", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Pimsleur style", fontSize = 9.5.sp, color = brandColor, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, brandColor.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onNavigateToAltHub(AltLearningTab.GRAMMAR_FIDEL) }
                                        .testTag("quick_mode_grammar")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp).width(130.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("📐 Grammar Matrix", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Text("Syntax & Fidel charts", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("LingoDeer style", fontSize = 9.5.sp, color = brandColor, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, brandColor.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onNavigateToAltHub(AltLearningTab.IDIOMS_PROVERBS) }
                                        .testTag("quick_mode_wax_gold")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp).width(130.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("🍯 Wax & Gold", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Text("ሰምና ወርቅ & Proverbs", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Poetic Wit style", fontSize = 9.5.sp, color = brandColor, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, brandColor.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onNavigateToAltHub(AltLearningTab.LINGUISTICS) }
                                        .testTag("quick_mode_linguistics")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp).width(130.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("🔬 6 Pillars", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Text("Auditory, Syntax, Pragmatics", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Deep Linguistics", fontSize = 9.5.sp, color = brandColor, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, brandColor.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onNavigateToAltHub(AltLearningTab.GLOBAL_REPOS) }
                                        .testTag("quick_mode_global_repos")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp).width(130.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("🌐 Open Repos", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Text("Global Datasets & Archives", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Hugging Face & GitHub", fontSize = 9.5.sp, color = brandColor, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, brandColor.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onNavigateToAltHub(AltLearningTab.CLOZE) }
                                        .testTag("quick_mode_cloze")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp).width(130.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("🧩 Cloze Trainer", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Text("Sentence blank fill drills", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Clozemaster style", fontSize = 9.5.sp, color = brandColor, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Spaced Repetition Flashcards Hero Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onNavigateToFlashcards() }
                        .testTag("home_flashcards_card"),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, HornEmerald.copy(alpha = 0.25f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(HornEmerald.copy(alpha = 0.08f), Color.Transparent)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = HornEmerald.copy(alpha = 0.15f),
                                    modifier = Modifier.size(52.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("🃏", fontSize = 26.sp)
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Swipe Flashcards",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = HornEmerald
                                        ) {
                                            Text(
                                                text = "SPACED REPETITION",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Practice ${vocabularyList.size} words with 3D flip cards & native pronunciation audio.",
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = onNavigateToFlashcards,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = HornEmerald,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("start_flashcards_home_btn")
                            ) {
                                Text("DRILL ⚡", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }

            // Global Leaderboard League Banner Card
            item {
                val leader = leaderboardList.firstOrNull()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onNavigateToLeaderboard() }
                        .testTag("home_leaderboard_card"),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, HornGold.copy(alpha = 0.35f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(HornGold.copy(alpha = 0.10f), Color.Transparent)
                                )
                            )
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = HornGold.copy(alpha = 0.2f),
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("🏆", fontSize = 22.sp)
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Global Horn Leaderboard",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = HornGold.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = "LIVE",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = HornGold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = if (leader != null)
                                            "👑 #1 ${leader.displayName} (${leader.totalXp} XP)"
                                        else
                                            "Compete with top learners across the Horn!",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = onNavigateToLeaderboard,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = HornGold,
                                    contentColor = Color.Black
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("view_rankings_home_btn")
                            ) {
                                Text("RANKINGS 🏅", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Ethiopic Fidel Character Soundboard (For Ethiopic Scripts)
            if (selectedLanguage.scriptType == ScriptType.ETHIOPIC) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("🔤", fontSize = 16.sp)
                                Text(
                                    text = "Ethiopic Fidel Soundboard (7 Vowel Orders)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "Tap to Listen",
                                fontSize = 11.sp,
                                color = HornEmerald,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(viewModel.fidelCharacters) { fidelChar ->
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            val firstOrder = fidelChar.series.firstOrNull()
                                            if (firstOrder != null) {
                                                viewModel.speakText(firstOrder.glyph, firstOrder.phonetic)
                                            }
                                        },
                                    color = MaterialTheme.colorScheme.surface,
                                    shadowElevation = 1.5.dp,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, brandColor.copy(alpha = 0.25f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = fidelChar.baseGlyph,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = brandColor
                                        )
                                        Text(
                                            text = fidelChar.series.firstOrNull()?.phonetic ?: "",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Daily Motivation Quest Banner
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp)),
                    color = HornGold.copy(alpha = 0.1f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HornGold.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🎯", fontSize = 26.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily Goal: Complete 2 Lessons",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val completedCount = completedLessonIds.size.coerceAtMost(2)
                            LinearProgressIndicator(
                                progress = { completedCount / 2f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = HornGold,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                        Text(
                            text = "+30 💎",
                            fontWeight = FontWeight.Bold,
                            color = HornGold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Section Header & Tier Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Partitioned Curriculum Units",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Beginner (A1-A2) ➔ Intermediate (B1-B2) ➔ Advanced (C1-C2)",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${completedLessonIds.count { id -> allLessons.any { it.id == id } }} / ${allLessons.size} Done",
                            fontSize = 12.sp,
                            color = HornEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Proficiency Tier Selector Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedTier == null,
                            onClick = { viewModel.selectProficiencyTier(null) },
                            label = { Text("All Tiers (${curriculumUnits.size})", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brandColor.copy(alpha = 0.2f),
                                selectedLabelColor = brandColor
                            )
                        )
                        ProficiencyTier.values().forEach { tier ->
                            val count = curriculumUnits.count { it.tier == tier }
                            FilterChip(
                                selected = selectedTier == tier,
                                onClick = {
                                    viewModel.selectProficiencyTier(if (selectedTier == tier) null else tier)
                                },
                                label = {
                                    Text(
                                        "${tier.badgeIcon} ${tier.levelCode} ($count)",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(tier.colorHex).copy(alpha = 0.2f),
                                    selectedLabelColor = Color(tier.colorHex)
                                )
                            )
                        }
                    }
                }
            }

            // Display Partitioned Curriculum Units
            displayUnits.forEach { unit ->
                item(key = unit.id) {
                    val unitLessons = unit.lessons
                    val completedInUnit = unitLessons.count { completedLessonIds.contains(it.id) }
                    val unitProgressFraction = if (unitLessons.isNotEmpty()) completedInUnit.toFloat() / unitLessons.size else 0f
                    val tierColor = Color(unit.tier.colorHex)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp)),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.5.dp, tierColor.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Unit Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = tierColor.copy(alpha = 0.15f),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(unit.iconEmoji, fontSize = 22.sp)
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = unit.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (unit.amharicTitle.isNotBlank()) {
                                            Text(
                                                text = unit.amharicTitle,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = tierColor
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = tierColor.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = unit.tier.levelCode,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = tierColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = unit.description,
                                fontSize = 12.sp,
                                lineHeight = 16.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            // Unit Progress Bar
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "$completedInUnit / ${unitLessons.size} Completed",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${(unitProgressFraction * 100).toInt()}%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tierColor
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { unitProgressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = tierColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }

                            // Curved Path / Lessons in this Unit
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                unitLessons.forEachIndexed { idx, lesson ->
                                    val isCompleted = completedLessonIds.contains(lesson.id)
                                    val isUnlocked = isCompleted || idx == 0 || completedLessonIds.contains(unitLessons.getOrNull(idx - 1)?.id)
                                    val horizontalOffset = when (idx % 3) {
                                        0 -> 0.dp
                                        1 -> 28.dp
                                        else -> (-28).dp
                                    }

                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        LessonNodeCard(
                                            lesson = lesson,
                                            isCompleted = isCompleted,
                                            isUnlocked = isUnlocked,
                                            horizontalOffset = horizontalOffset,
                                            onClick = {
                                                if (isUnlocked) {
                                                    selectedLessonForStart = lesson
                                                }
                                            }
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

    // Lesson Start Confirm Sheet
    selectedLessonForStart?.let { lesson ->
        AlertDialog(
            onDismissRequest = { selectedLessonForStart = null },
            icon = {
                Surface(
                    shape = CircleShape,
                    color = HornEmerald.copy(alpha = 0.15f),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = "Start",
                            tint = HornEmerald,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            },
            title = {
                Text(lesson.title, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(lesson.description, textAlign = TextAlign.Center, fontSize = 14.sp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(8.dp), color = XPYellow.copy(alpha = 0.2f)) {
                            Text("⭐ +${lesson.xpReward} XP", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 12.sp)
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = GemBlue.copy(alpha = 0.2f)) {
                            Text("💎 +${lesson.gemReward} Gems", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val toStart = lesson
                        selectedLessonForStart = null
                        onStartLesson(toStart)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HornEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("start_lesson_button")
                ) {
                    Text("START LESSON", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { selectedLessonForStart = null },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun LessonNodeCard(
    lesson: Lesson,
    isCompleted: Boolean,
    isUnlocked: Boolean,
    horizontalOffset: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    val nodeColor = when {
        isCompleted -> SuccessGreen
        isUnlocked -> HornEmerald
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .offset(x = horizontalOffset)
            .padding(vertical = 8.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .clickable(enabled = isUnlocked) { onClick() }
                .testTag("lesson_node_${lesson.id}"),
            color = nodeColor,
            shadowElevation = if (isUnlocked) 4.dp else 0.dp,
            border = androidx.compose.foundation.BorderStroke(
                width = 3.dp,
                color = if (isUnlocked) Color.White.copy(alpha = 0.35f) else Color.Transparent
            )
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isCompleted) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                } else if (isUnlocked) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "Active",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                } else {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = lesson.categoryName,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
