package com.example.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.HornLanguage
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToGames: () -> Unit,
    onNavigateToDictionary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress by viewModel.userProgress.collectAsState()
    val completedLessonIds by viewModel.completedLessonIds.collectAsState()
    val vocabularyList by viewModel.vocabularyList.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()

    var showFreezeDialog by remember { mutableStateOf(false) }

    // Pulsing flame animation
    val infiniteTransition = rememberInfiniteTransition(label = "flame_pulse")
    val flameScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_scale"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Interactive Daily Practice Streak Flame Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .testTag("dashboard_streak_card"),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, StreakFlame.copy(alpha = 0.35f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(StreakFlame.copy(alpha = 0.12f), Color.Transparent)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = StreakFlame.copy(alpha = 0.2f),
                                    modifier = Modifier.size(54.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "🔥",
                                            fontSize = 28.sp,
                                            modifier = Modifier.scale(flameScale)
                                        )
                                    }
                                }

                                Column {
                                    Text(
                                        text = "${progress.streakDays} Day Practice Streak!",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = TextDark
                                    )
                                    Text(
                                        text = "Practice today to reach day ${progress.streakDays + 1}!",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clickable { showFreezeDialog = true }
                                    .testTag("streak_freeze_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("🛡️", fontSize = 13.sp)
                                    Text(
                                        text = "${progress.streakFreezeCount} Freezes",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // 7-Day Weekly Streak Tracker Circles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val daysOfWeek = listOf("M", "T", "W", "T", "F", "S", "S")
                            daysOfWeek.forEachIndexed { index, day ->
                                val isPracticed = (progress.activeDaysThisWeekMask and (1 shl index)) != 0
                                val isToday = (index == 2) // Wednesday/Today indicator

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = CircleShape,
                                        color = when {
                                            isPracticed -> StreakFlame
                                            isToday -> MaterialTheme.colorScheme.surfaceVariant
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        },
                                        border = if (isToday) androidx.compose.foundation.BorderStroke(2.dp, StreakFlame) else null
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (isPracticed) {
                                                Icon(
                                                    Icons.Default.Check,
                                                    contentDescription = "Completed",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = day,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = day,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Interactive Level XP Master Ring Card
        item {
            val currentLevel = (progress.totalXp / 100) + 1
            val currentLevelXp = progress.totalXp % 100
            val levelProgressFraction = currentLevelXp / 100f

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp)),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { levelProgressFraction },
                            modifier = Modifier.size(72.dp),
                            color = HornGold,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeWidth = 7.dp
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "LVL",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$currentLevel",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Horn Scholar Tier",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = HornGold.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "GOLD 🏆",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HornGold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${progress.totalXp} Total XP • ${100 - currentLevelXp} XP to Level ${currentLevel + 1}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { levelProgressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = HornGold,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        // 3. Language Mastery Circular Progress Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🌍 Horn Language Mastery",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(onClick = onNavigateToHome) {
                    Text("Go to Track", fontSize = 12.sp, color = HornEmerald, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(HornLanguage.entries) { lang ->
                    val isCurrent = (lang == selectedLanguage)
                    val completedCount = completedLessonIds.count { it.startsWith(lang.id) }
                    val fraction = (completedCount.toFloat() / 6f).coerceIn(0.08f, 1f)
                    val langColor = Color(lang.primaryColorHex)

                    Surface(
                        modifier = Modifier
                            .width(150.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                viewModel.selectLanguage(lang)
                                onNavigateToHome()
                            }
                            .testTag("dashboard_lang_${lang.id}"),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = if (isCurrent) 4.dp else 1.5.dp,
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (isCurrent) 2.dp else 1.dp,
                            color = if (isCurrent) langColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier.size(56.dp),
                                    color = langColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    strokeWidth = 5.dp
                                )
                                Text(lang.flagEmoji, fontSize = 22.sp)
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = lang.englishName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${(fraction * 100).toInt()}% Done",
                                    fontSize = 11.sp,
                                    color = langColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Daily Quests Interactive Cards
        item {
            Text(
                text = "🎯 Daily Quests & Rewards",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                QuestCard(
                    title = "Complete 2 Learning Modules",
                    reward = "+30 💎",
                    current = completedLessonIds.size.coerceAtMost(2),
                    target = 2,
                    isCompleted = completedLessonIds.size >= 2
                )
                QuestCard(
                    title = "Score 20+ in Fidel Master",
                    reward = "+20 ⭐",
                    current = if (progress.fidelMasterHighScore >= 20) 1 else 0,
                    target = 1,
                    isCompleted = progress.fidelMasterHighScore >= 20
                )
                QuestCard(
                    title = "Review 3 Words in Vocabulary Vault",
                    reward = "+15 💎",
                    current = vocabularyList.size.coerceAtMost(3),
                    target = 3,
                    isCompleted = vocabularyList.size >= 3
                )
            }
        }

        // 5. Mini-Game High Scores Arena
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🏆 Game Arena High Scores",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(onClick = onNavigateToGames) {
                    Text("Play Games", fontSize = 12.sp, color = HornEmerald, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GameScoreBadge(
                    title = "Fidel Master",
                    icon = "🔤",
                    score = "${progress.fidelMasterHighScore} pts",
                    color = HornEmerald,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToGames
                )
                GameScoreBadge(
                    title = "Word Blitz",
                    icon = "⚡",
                    score = "${progress.wordBlitzHighScore} pts",
                    color = HornTeal,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToGames
                )
                GameScoreBadge(
                    title = "Memory Pairs",
                    icon = "🃏",
                    score = "${progress.memoryPairsHighScore} pts",
                    color = HornPurple,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToGames
                )
            }
        }
    }

    // Streak Freeze Info / Purchase Dialog
    if (showFreezeDialog) {
        AlertDialog(
            onDismissRequest = { showFreezeDialog = false },
            title = {
                Text("🛡️ Streak Freeze Protection", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("A Streak Freeze protects your daily practice streak if you miss a day of practice.")
                    Text("You currently have: ${progress.streakFreezeCount} Freezes active.")
                    Text("Buy an extra Streak Freeze for 50 gems? (You have 💎 ${progress.gems} gems)")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (progress.gems >= 50) {
                            showFreezeDialog = false
                        }
                    },
                    enabled = progress.gems >= 50,
                    colors = ButtonDefaults.buttonColors(containerColor = HornEmerald),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Buy Freeze (50 💎)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFreezeDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun QuestCard(
    title: String,
    reward: String,
    current: Int,
    target: Int,
    isCompleted: Boolean
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isCompleted) CorrectBg.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isCompleted) SuccessGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { current.toFloat() / target },
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(6.dp)
                        .clip(CircleShape),
                    color = if (isCompleted) SuccessGreen else HornEmerald,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isCompleted) SuccessGreen else HornGold.copy(alpha = 0.2f)
            ) {
                Text(
                    text = if (isCompleted) "CLAIMED" else reward,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (isCompleted) Color.White else HornGold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun GameScoreBadge(
    title: String,
    icon: String,
    score: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        color = color.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 22.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(score, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = color)
        }
    }
}
