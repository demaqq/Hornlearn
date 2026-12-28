package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.example.data.models.LeaderboardEntry
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

@Composable
fun LeaderboardScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val leaderboardList by viewModel.globalLeaderboard.collectAsState()
    val activeFilter by viewModel.leaderboardFilter.collectAsState()
    val userProgress by viewModel.userProgress.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val isPublishing by viewModel.isPublishingScore.collectAsState()
    val publishStatusMsg by viewModel.publishScoreSuccess.collectAsState()

    var currentUser by remember {
        mutableStateOf(viewModel.leaderboardRepository.getCurrentUser())
    }
    var authError by remember { mutableStateOf<String?>(null) }
    var isSigningIn by remember { mutableStateOf(false) }

    val languages = listOf(
        "all" to "🌍 All",
        "amharic" to "🇪🇹 Amharic",
        "tigrinya" to "🇪🇷 Tigrinya",
        "oromifa" to "🌳 Afaan Oromoo",
        "geez" to "📜 Ge'ez",
        "somali" to "🇸🇴 Somali"
    )

    // Calculate user rank relative to loaded leaderboard
    val userRank = remember(leaderboardList, userProgress.totalXp) {
        val higher = leaderboardList.count { it.totalXp > userProgress.totalXp }
        higher + 1
    }

    val topThree = remember(leaderboardList) {
        leaderboardList.take(3)
    }

    val restOfLeaderboard = remember(leaderboardList) {
        if (leaderboardList.size > 3) leaderboardList.drop(3) else emptyList()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Screen Header Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .testTag("leaderboard_header"),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(HornGold.copy(alpha = 0.12f), Color.Transparent)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = HornGold.copy(alpha = 0.2f),
                                modifier = Modifier.size(50.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.EmojiEvents,
                                        contentDescription = "Trophy",
                                        tint = HornGold,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = "Learners by XP",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Updates as people publish their scores",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = "Sign in to add your score. Only people who choose to publish appear here.",
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 2. Language Filter Chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(languages) { (id, label) ->
                    val isSelected = activeFilter == id
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setLeaderboardFilter(id) },
                        label = {
                            Text(
                                text = label,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HornEmerald,
                            selectedLabelColor = Color.White
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) HornEmerald else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("filter_$id")
                    )
                }
            }
        }

        // 3. User's Own Cloud Rank Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .testTag("user_ranking_card"),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                border = BorderStroke(1.5.dp, HornEmerald.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = HornEmerald,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (leaderboardList.isEmpty()) "–" else "#$userRank",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color.White
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = currentUser?.displayName ?: "You",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${selectedLanguage.flagEmoji} Studying ${selectedLanguage.englishName}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // XP and Streak Indicators
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = StreakFlame.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "${userProgress.streakDays}🔥",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StreakFlame,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = HornGold.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "${userProgress.totalXp}⭐",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HornGold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    // Action buttons: Google Sign In or Publish to Cloud
                    if (currentUser == null) {
                        OutlinedButton(
                            onClick = {
                                isSigningIn = true
                                authError = null
                                coroutineScope.launch {
                                    try {
                                        // Generated by google-services.json, so it may be absent in a local build.
                                        val clientRes = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
                                        if (clientRes == 0) {
                                            authError = "Google sign-in isn't set up in this build."
                                            return@launch
                                        }
                                        val clientId = context.getString(clientRes)
                                        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
                                        val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
                                        val activity = context as? Activity
                                        if (activity == null) {
                                            authError = "Unable to launch Google Sign-In from this context."
                                            return@launch
                                        }
                                        val result = CredentialManager.create(context).getCredential(activity, request)
                                        val credential = result.credential
                                        if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                            val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                                            val authCred = GoogleAuthProvider.getCredential(idToken, null)
                                            val signedInUser = viewModel.leaderboardRepository.signInWithCredential(authCred)
                                            currentUser = signedInUser
                                            viewModel.publishScoreToLeaderboard(signedInUser?.displayName)
                                        }
                                    } catch (e: Exception) {
                                        authError = e.localizedMessage ?: "Sign-in cancelled or unavailable"
                                    } finally {
                                        isSigningIn = false
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_google_signin_leaderboard"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HornEmerald)
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = HornEmerald)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Connecting to Google...", fontSize = 12.5.sp)
                            } else {
                                Icon(Icons.Default.Person, contentDescription = "Sign in", tint = HornEmerald, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sign in with Google to Publish Score", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = HornEmerald)
                            }
                        }
                    } else {
                        Button(
                            onClick = { viewModel.publishScoreToLeaderboard() },
                            enabled = !isPublishing,
                            colors = ButtonDefaults.buttonColors(containerColor = HornEmerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_publish_score")
                        ) {
                            if (isPublishing) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Publishing…", fontSize = 12.5.sp)
                            } else {
                                Icon(Icons.Default.CloudUpload, contentDescription = "Sync", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sync Score to Global Leaderboard", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Status alerts
                    AnimatedVisibility(visible = publishStatusMsg != null, enter = fadeIn(), exit = fadeOut()) {
                        publishStatusMsg?.let { msg ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (msg.contains("failed", ignoreCase = true) || msg.contains("error", ignoreCase = true))
                                    MaterialTheme.colorScheme.errorContainer
                                else
                                    HornEmerald.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = msg,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { viewModel.clearPublishStatus() }
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = authError != null) {
                        authError?.let { err ->
                            Text(
                                text = "Notice: $err",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Podium Top 3 Display
        if (topThree.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .testTag("leaderboard_podium"),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "👑 Hall of Fame Champions",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            // 2nd Place (Silver)
                            if (topThree.size >= 2) {
                                PodiumStep(
                                    entry = topThree[1],
                                    rank = 2,
                                    crownColor = Color(0xFFC0C0C0),
                                    pedestalHeight = 90.dp,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            // 1st Place (Gold - Tallest)
                            if (topThree.isNotEmpty()) {
                                PodiumStep(
                                    entry = topThree[0],
                                    rank = 1,
                                    crownColor = HornGold,
                                    pedestalHeight = 115.dp,
                                    modifier = Modifier.weight(1.1f)
                                )
                            }

                            // 3rd Place (Bronze)
                            if (topThree.size >= 3) {
                                PodiumStep(
                                    entry = topThree[2],
                                    rank = 3,
                                    crownColor = Color(0xFFCD7F32),
                                    pedestalHeight = 75.dp,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 5. Leaderboard Rankings #4+
        item {
            Text(
                text = if (leaderboardList.isEmpty()) "No scores yet. Be the first to publish yours." else "More learners",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
            )
        }

        itemsIndexed(restOfLeaderboard) { index, entry ->
            val rankNumber = index + 4
            LeaderboardRankRow(entry = entry, rank = rankNumber)
        }
    }
}

@Composable
private fun PodiumStep(
    entry: LeaderboardEntry,
    rank: Int,
    crownColor: Color,
    pedestalHeight: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Crown or medal indicator
        Text(
            text = when (rank) {
                1 -> "🥇"
                2 -> "🥈"
                else -> "🥉"
            },
            fontSize = if (rank == 1) 28.sp else 22.sp
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Avatar
        Surface(
            shape = CircleShape,
            color = crownColor.copy(alpha = 0.2f),
            border = BorderStroke(2.dp, crownColor),
            modifier = Modifier.size(if (rank == 1) 50.dp else 42.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = entry.languageFlag,
                    fontSize = if (rank == 1) 22.sp else 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = entry.displayName,
            fontWeight = FontWeight.Bold,
            fontSize = if (rank == 1) 12.5.sp else 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Text(
            text = "${entry.totalXp} XP",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = HornEmerald
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Pedestal Box
        Surface(
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            color = crownColor.copy(alpha = 0.15f),
            border = BorderStroke(1.dp, crownColor.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(pedestalHeight)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "#$rank",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = crownColor
                )
            }
        }
    }
}

@Composable
private fun LeaderboardRankRow(
    entry: LeaderboardEntry,
    rank: Int
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .testTag("rank_row_$rank"),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Rank number
                Text(
                    text = "#$rank",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(32.dp)
                )

                // Avatar flag circle
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = entry.languageFlag, fontSize = 18.sp)
                    }
                }

                // Name and language
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.displayName,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${entry.languageName} • ${entry.wordsMastered} Words Mastered",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // XP and Streak
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (entry.streakDays > 0) {
                    Text(
                        text = "${entry.streakDays}🔥",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = StreakFlame
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = HornEmerald.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "${entry.totalXp} ⭐",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = HornEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
