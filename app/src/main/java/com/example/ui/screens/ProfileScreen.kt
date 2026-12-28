package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.BadgeEntity
import com.example.data.models.HornLanguage
import com.example.ui.components.WelcomeLanguageSetupDialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    onNavigateToFlashcards: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val progress by viewModel.userProgress.collectAsState()
    val completedLessonIds by viewModel.completedLessonIds.collectAsState()
    val vocabularyList by viewModel.vocabularyList.collectAsState()
    val badgesFromDb by viewModel.badgesList.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val nativeLanguage by viewModel.nativeLanguage.collectAsState()

    var selectedBadgeFilter by remember { mutableStateOf("All") }

    val badges = remember(badgesFromDb) {
        if (badgesFromDb.isNotEmpty()) badgesFromDb else listOf(
            BadgeEntity("badge_streak_7", "7-Day Streak", "የ7 ቀን ጽናት", "Maintain a 7-day daily learning streak without missing a day", "🔥", "STREAK", 7, 3, false, 0, "Silver", 100),
            BadgeEntity("badge_words_100", "First 100 Words Learned", "የመጀመሪያዎቹ 100 ቃላት", "Learn, practice, and master 100 Horn language vocabulary words", "📚", "VOCABULARY", 100, 42, false, 0, "Gold", 150),
            BadgeEntity("badge_lang_master", "Language Master", "የቋንቋ መምህር", "Complete all advanced curriculum levels in any Horn language", "👑", "MASTERY", 8, 3, false, 0, "Diamond", 250),
            BadgeEntity("badge_fidel_pioneer", "Fidel Pioneer", "የፊደል አርበኛ", "Master the Ethiopic 7-vowel series and phonetic soundboard", "✨", "CULTURE", 1, 1, true, System.currentTimeMillis() - 86400000L, "Bronze", 50),
            BadgeEntity("badge_polyglot", "Horn Polyglot", "ባለብዙ ቋንቋ አዋቂ", "Practice lessons across 3 or more Horn of Africa languages", "🌍", "MASTERY", 3, 3, true, System.currentTimeMillis() - 43200000L, "Silver", 100),
            BadgeEntity("badge_grammar_guru", "Grammar Guru", "የሰዋስው ሊቅ", "Complete lessons covering verb stems, copulas, and noun cases", "🧠", "GRAMMAR", 5, 2, false, 0, "Gold", 120),
            BadgeEntity("badge_roots_scholar", "Leslau Roots Explorer", "የሥርወ-ቃል ተመራማሪ", "Inspect and study 10 comparative Semitic roots in Ge'ez Lexicon", "📜", "CULTURE", 10, 8, false, 0, "Gold", 150),
            BadgeEntity("badge_goal_crusher", "Goal Crusher", "የዕለት ግብ አሸናፊ", "Hit your chosen daily minutes goal 5 consecutive times", "🎯", "STREAK", 5, 2, false, 0, "Silver", 80)
        )
    }

    val filteredBadges = remember(badges, selectedBadgeFilter) {
        when (selectedBadgeFilter) {
            "Unlocked" -> badges.filter { it.isUnlocked }
            "In Progress" -> badges.filter { !it.isUnlocked }
            else -> badges
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // User Profile Header Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp)),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(60.dp),
                        shape = CircleShape,
                        color = HornEmerald.copy(alpha = 0.15f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Avatar",
                                tint = HornEmerald,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Horn Language Polyglot",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Level ${ (progress.totalXp / 100) + 1 } Scholar • ${vocabularyList.size} Words in Vault",
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Dual-Language Setup Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp)),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, HornEmerald.copy(alpha = 0.25f))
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🌐", fontSize = 20.sp)
                            Column {
                                Text(
                                    text = "Dual-Language Track (የቋንቋ ጥምረት)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Native tongue translates all lessons & options",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        FilledTonalButton(
                            onClick = { viewModel.reopenLanguageSetup() },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("change_languages_button")
                        ) {
                            Text("Change", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("🗣️ Native Tongue", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${nativeLanguage.flagEmoji} ${nativeLanguage.nativeName}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = HornEmerald.copy(alpha = 0.1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("🎯 Learning Target", fontSize = 11.sp, color = HornEmeraldDark)
                                Text(
                                    text = "${selectedLanguage.flagEmoji} ${selectedLanguage.nativeName}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = HornEmeraldDark
                                )
                            }
                        }
                    }
                }
            }
        }

        // Stats Summary Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatBox(
                    label = "Streak",
                    value = "${progress.streakDays} Days 🔥",
                    color = StreakFlame,
                    modifier = Modifier.weight(1f)
                )
                ProfileStatBox(
                    label = "Total XP",
                    value = "${progress.totalXp} ⭐",
                    color = XPYellow,
                    modifier = Modifier.weight(1f)
                )
                ProfileStatBox(
                    label = "Gems",
                    value = "${progress.gems} 💎",
                    color = GemBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Horn Language Mastery Meters
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp)),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "🌍 Horn Language Mastery Progress",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    HornLanguage.entries.forEach { lang ->
                        val completedCount = completedLessonIds.count { it.startsWith(lang.id) }
                        val fraction = (completedCount.toFloat() / 4f).coerceIn(0.05f, 1f)

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${lang.flagEmoji} ${lang.englishName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("${(fraction * 100).toInt()}%", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = Color(lang.primaryColorHex),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Room Vocabulary Vault Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "📖 Vocabulary Vault (${vocabularyList.size} Words)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                FilledTonalButton(
                    onClick = onNavigateToFlashcards,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = HornEmerald,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("practice_vault_flashcards_btn")
                ) {
                    Text("🃏 Drill SRS", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (vocabularyList.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Complete lessons or save words from the AI Tutor to build your personal vocabulary vault!",
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(vocabularyList.take(6)) { vocab ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(vocab.nativeText, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HornEmerald)
                                Text("[ ${vocab.phonetic} ]", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(vocab.englishMeaning, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            if (vocab.exampleNative.isNotEmpty()) {
                                Text("Ex: ${vocab.exampleNative}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        IconButton(onClick = { viewModel.speakText(vocab.nativeText, vocab.phonetic) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen", tint = HornEmerald, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // --- DEDICATED MILESTONE BADGES MODULE ---
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "🏆 Milestone Badges & Achievements",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${badges.count { it.isUnlocked }} of ${badges.size} Milestones Unlocked",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = HornGold.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "🏅 ${badges.count { it.isUnlocked } * 100} XP Earned",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = HornGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Badge Filter Row
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val filterOptions = listOf("All", "Unlocked", "In Progress")
                    items(filterOptions) { filter ->
                        val isSelected = (filter == selectedBadgeFilter)
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedBadgeFilter = filter },
                            label = { Text(filter, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HornEmerald,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("badge_filter_$filter")
                        )
                    }
                }
            }
        }

        // List of Milestone Badges
        items(filteredBadges) { badge ->
            val tierColor = when (badge.tier) {
                "Diamond" -> Color(0xFF00B8D9)
                "Gold" -> HornGold
                "Silver" -> Color(0xFF8993A4)
                else -> Color(0xFFCD7F32) // Bronze
            }

            val fraction = if (badge.requiredCount > 0)
                (badge.currentProgress.toFloat() / badge.requiredCount.toFloat()).coerceIn(0f, 1f)
            else 0f

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .testTag("badge_card_${badge.id}"),
                color = if (badge.isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                shadowElevation = if (badge.isUnlocked) 2.dp else 0.dp,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (badge.isUnlocked) tierColor.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Badge Medallion Emoji
                        Surface(
                            modifier = Modifier.size(54.dp),
                            shape = CircleShape,
                            color = if (badge.isUnlocked) tierColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(2.dp, tierColor)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(badge.iconEmoji, fontSize = 26.sp)
                            }
                        }

                        // Badge Info
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = badge.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = tierColor.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = badge.tier,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tierColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text(
                                text = badge.titleNative,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = HornEmerald
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = badge.description,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Status Icon / Pill
                        if (badge.isUnlocked) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = HornEmerald.copy(alpha = 0.12f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Unlocked", tint = HornEmerald, modifier = Modifier.size(14.dp))
                                    Text("UNLOCKED", fontWeight = FontWeight.Bold, fontSize = 9.5.sp, color = HornEmerald)
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = "Locked", tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(13.dp))
                                    Text("LOCKED", fontWeight = FontWeight.Bold, fontSize = 9.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Progress Track towards Milestone
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (badge.isUnlocked)
                                    "Completed: ${badge.requiredCount}/${badge.requiredCount} • Reward: +${badge.xpReward} XP"
                                else
                                    "Progress: ${badge.currentProgress}/${badge.requiredCount} (${(fraction * 100).toInt()}%)",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (badge.isUnlocked) "🎉 Milestone Reached" else "${badge.requiredCount - badge.currentProgress} left",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (badge.isUnlocked) HornEmerald else tierColor
                            )
                        }

                        LinearProgressIndicator(
                            progress = { if (badge.isUnlocked) 1f else fraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = if (badge.isUnlocked) HornEmerald else tierColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }

                    // Claim Reward button if unlocked
                    if (badge.isUnlocked) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { viewModel.claimBadgeReward(badge.id, badge.xpReward) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = HornEmerald),
                            modifier = Modifier.fillMaxWidth().testTag("claim_${badge.id}")
                        ) {
                            Text("CLAIMED • +${badge.xpReward} XP APPLIED ⭐", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp)),
        color = color.copy(alpha = 0.12f)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = color)
        }
    }
}
