package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.HornLanguage
import com.example.data.models.UserProgress
import com.example.ui.theme.*

@Composable
fun TopStatsBar(
    progress: UserProgress,
    selectedLanguage: HornLanguage,
    onLanguageSelected: (HornLanguage) -> Unit,
    onLanguageClick: () -> Unit,
    onRefillHearts: () -> Unit,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onOpenFlashcards: () -> Unit = {},
    onOpenAltHub: () -> Unit = {},
    onOpenAITutor: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showHeartDialog by remember { mutableStateOf(false) }
    var showCourseDropdown by remember { mutableStateOf(false) }

    val langColor = Color(selectedLanguage.primaryColorHex)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Duolingo-style Top Course Squircle Button with dropdown caret
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showCourseDropdown = true }
                    .testTag("language_selector_chip"),
                color = langColor.copy(alpha = 0.14f),
                border = BorderStroke(1.5.dp, langColor.copy(alpha = 0.5f)),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = selectedLanguage.flagEmoji,
                        fontSize = 18.sp
                    )
                    Text(
                        text = selectedLanguage.nativeName,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        Icons.Default.ArrowDropDown,
                        contentDescription = "Switch Course",
                        tint = langColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Gamified Stat Badges (Streak, Gems, Hearts, Flashcards, AI Tutor, Theme)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Streak Flame Counter
                StatBadge(
                    icon = {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = "Streak",
                            tint = StreakFlame,
                            modifier = Modifier.size(17.dp)
                        )
                    },
                    value = "${progress.streakDays}",
                    tag = "stat_streak"
                )

                // Gems Counter
                StatBadge(
                    icon = { Text("💎", fontSize = 13.sp) },
                    value = "${progress.gems}",
                    tag = "stat_gems"
                )

                // Hearts Counter
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showHeartDialog = true }
                        .testTag("stat_hearts"),
                    color = HeartRed.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, HeartRed.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = "Hearts",
                            tint = HeartRed,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${progress.hearts}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = HeartRed
                        )
                    }
                }

                // Quick Flashcards Launcher Icon
                IconButton(
                    onClick = onOpenFlashcards,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .testTag("top_flashcards_button")
                ) {
                    Text("🃏", fontSize = 14.sp)
                }

                // Quick Advanced Learning Hub (Stories & Dialogues) Icon
                IconButton(
                    onClick = onOpenAltHub,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .testTag("top_alt_hub_button")
                ) {
                    Text("📖", fontSize = 14.sp)
                }

                // Quick AI Tutor Launcher Icon
                IconButton(
                    onClick = onOpenAITutor,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .testTag("top_ai_tutor_button")
                ) {
                    Text("🤖", fontSize = 14.sp)
                }

                // Theme Toggle (Light/Dark)
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.size(32.dp).testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Toggle Theme",
                        tint = if (isDarkTheme) HornGoldLight else TextMuted,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }

    // Duolingo Course Switcher Dropdown Dialog
    DuolingoLanguageSelectorDropdown(
        isVisible = showCourseDropdown,
        selectedLanguage = selectedLanguage,
        onLanguageSelected = { lang ->
            onLanguageSelected(lang)
            showCourseDropdown = false
        },
        onDismiss = { showCourseDropdown = false },
        onNavigateToFullOverview = {
            showCourseDropdown = false
            onLanguageClick()
        }
    )

    // Refill Hearts Dialog
    if (showHeartDialog) {
        AlertDialog(
            onDismissRequest = { showHeartDialog = false },
            title = { Text("❤️ Refill Hearts", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("You currently have ${progress.hearts}/${progress.maxHearts} hearts.")
                    Text("Refill full hearts instantly for 50 gems? (You have 💎 ${progress.gems} gems)")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRefillHearts()
                        showHeartDialog = false
                    },
                    enabled = progress.gems >= 50 && progress.hearts < progress.maxHearts,
                    colors = ButtonDefaults.buttonColors(containerColor = HornEmerald)
                ) {
                    Text("Refill (50 Gems)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showHeartDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun StatBadge(
    icon: @Composable () -> Unit,
    value: String,
    tag: String
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .testTag(tag),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            icon()
            Text(
                text = value,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
