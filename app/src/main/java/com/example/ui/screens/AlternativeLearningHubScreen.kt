package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AltLearningTab(val title: String, val icon: String, val subtitle: String) {
    STORIES("Stories", "📖", "Parallel Graded Reader (MeloLingua/LingQ)"),
    DIALOGUES("Dialogues", "💬", "Conversational Roleplays (Babbel/Busuu)"),
    AUDIO_IMMERSION("Audio Recall", "🎙️", "Hands-Free Spaced Audio (Pimsleur)"),
    GRAMMAR_FIDEL("Grammar", "📐", "Syntax, Stems & Paradigms (LingoDeer)"),
    LINGUISTICS("Linguistics", "🔬", "Auditory, Morphology, Syntax & Pragmatics"),
    IDIOMS_PROVERBS("Wax & Gold", "🍯", "Idioms, Proverbs & Poetry (ሰምና ወርቅ)"),
    GLOBAL_REPOS("Open Repos", "🌐", "Global Datasets, GitHub, Hugging Face & Archives"),
    CLOZE("Cloze Context", "🧩", "Contextual Fill-in-the-Blank (Clozemaster)")
}

@Composable
fun AlternativeLearningHubScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialTab: AltLearningTab = AltLearningTab.STORIES
) {
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val langColor = Color(selectedLanguage.primaryColorHex)
    var activeTab by remember { mutableStateOf(initialTab) }

    // Detail modal / active sheet states
    var activeStory by remember { mutableStateOf<GradedStory?>(null) }
    var activeDialogue by remember { mutableStateOf<DialogueScenario?>(null) }
    var showAudioModal by remember { mutableStateOf(false) }
    var showRewardSnackbar by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    // Top App Bar Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = onNavigateBack,
                                modifier = Modifier.testTag("alt_hub_back_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Column {
                                Text(
                                    text = "Advanced Learning Hub",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${selectedLanguage.flagEmoji} ${selectedLanguage.englishName} • Multi-Methodology",
                                    fontSize = 12.sp,
                                    color = langColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // Pro Modes Badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = langColor.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, langColor.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("⚡", fontSize = 12.sp)
                                Text(
                                    text = "Pro Modes",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = langColor
                                )
                            }
                        }
                    }

                    // Horizontal Scrollable Tab Bar for Methodologies
                    ScrollableTabRow(
                        selectedTabIndex = activeTab.ordinal,
                        edgePadding = 12.dp,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = langColor,
                        divider = {}
                    ) {
                        AltLearningTab.values().forEach { tab ->
                            val isSelected = activeTab == tab
                            Tab(
                                selected = isSelected,
                                onClick = { activeTab = tab },
                                modifier = Modifier.testTag("alt_tab_${tab.name.lowercase()}"),
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(tab.icon, fontSize = 15.sp)
                                        Text(
                                            text = tab.title,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                            fontSize = 13.sp,
                                            color = if (isSelected) langColor else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        },
        snackbarHost = {
            if (showRewardSnackbar != null) {
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    containerColor = HornEmerald,
                    contentColor = Color.White
                ) {
                    Text(showRewardSnackbar ?: "")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (activeTab) {
                AltLearningTab.STORIES -> StoriesTabContent(
                    viewModel = viewModel,
                    selectedLanguage = selectedLanguage,
                    onOpenStory = { story -> activeStory = story }
                )
                AltLearningTab.DIALOGUES -> DialoguesTabContent(
                    viewModel = viewModel,
                    selectedLanguage = selectedLanguage,
                    onOpenDialogue = { dialogue -> activeDialogue = dialogue }
                )
                AltLearningTab.AUDIO_IMMERSION -> AudioImmersionTabContent(
                    viewModel = viewModel,
                    selectedLanguage = selectedLanguage,
                    onStartSession = {
                        showAudioModal = true
                    }
                )
                AltLearningTab.GRAMMAR_FIDEL -> GrammarAndFidelTabContent(
                    viewModel = viewModel,
                    selectedLanguage = selectedLanguage
                )
                AltLearningTab.LINGUISTICS -> LinguisticDimensionsTabContent(
                    viewModel = viewModel,
                    selectedLanguage = selectedLanguage
                )
                AltLearningTab.IDIOMS_PROVERBS -> IdiomsAndProverbsTabContent(
                    viewModel = viewModel,
                    selectedLanguage = selectedLanguage,
                    onRewardEarned = { xp, gems, msg ->
                        viewModel.completeAlternativeActivity("idioms", xp, gems)
                        showRewardSnackbar = msg
                        coroutineScope.launch {
                            delay(3000)
                            showRewardSnackbar = null
                        }
                    }
                )
                AltLearningTab.GLOBAL_REPOS -> GlobalRepositoriesTabContent(
                    viewModel = viewModel,
                    selectedLanguage = selectedLanguage
                )
                AltLearningTab.CLOZE -> ClozeSpeedTrainerContent(
                    viewModel = viewModel,
                    selectedLanguage = selectedLanguage,
                    onRewardEarned = { xp, gems, msg ->
                        viewModel.completeAlternativeActivity("cloze", xp, gems)
                        showRewardSnackbar = msg
                        coroutineScope.launch {
                            delay(3000)
                            showRewardSnackbar = null
                        }
                    }
                )
            }

            // Full Graded Story Reader Overlay
            activeStory?.let { story ->
                GradedStoryReaderDialog(
                    story = story,
                    viewModel = viewModel,
                    onDismiss = { activeStory = null },
                    onComplete = { xp ->
                        viewModel.completeAlternativeActivity("story", xp, 10)
                        activeStory = null
                        showRewardSnackbar = "🎉 Story Completed! +$xp XP, +10 Gems 💎"
                        coroutineScope.launch {
                            delay(3000)
                            showRewardSnackbar = null
                        }
                    }
                )
            }

            // Real-Life Dialogue Roleplay Overlay
            activeDialogue?.let { dialogue ->
                DialogueRoleplayDialog(
                    dialogue = dialogue,
                    viewModel = viewModel,
                    onDismiss = { activeDialogue = null },
                    onComplete = { xp ->
                        viewModel.completeAlternativeActivity("dialogue", xp, 10)
                        activeDialogue = null
                        showRewardSnackbar = "🏆 Dialogue Mastered! +$xp XP, +10 Gems 💎"
                        coroutineScope.launch {
                            delay(3000)
                            showRewardSnackbar = null
                        }
                    }
                )
            }

            // Pimsleur Audio Immersion Active Session Overlay
            if (showAudioModal) {
                PimsleurAudioSessionDialog(
                    viewModel = viewModel,
                    selectedLanguage = selectedLanguage,
                    onDismiss = { showAudioModal = false },
                    onComplete = { xp ->
                        viewModel.completeAlternativeActivity("pimsleur", xp, 15)
                        showAudioModal = false
                        showRewardSnackbar = "🎙️ Audio Recall Completed! +$xp XP, +15 Gems 💎"
                        coroutineScope.launch {
                            delay(3000)
                            showRewardSnackbar = null
                        }
                    }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// 1. STORIES TAB (MeloLingua / Beelinguapp / LingQ Graded Parallel Reader)
// -------------------------------------------------------------

@Composable
private fun StoriesTabContent(
    viewModel: MainViewModel,
    selectedLanguage: HornLanguage,
    onOpenStory: (GradedStory) -> Unit
) {
    val stories: List<GradedStory> = remember(selectedLanguage) {
        viewModel.altLearningRepository.getStoriesForLanguage(selectedLanguage.id)
    }
    val langColor = Color(selectedLanguage.primaryColorHex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 60.dp)
    ) {
        // Banner card explaining the methodology
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, langColor.copy(alpha = 0.25f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(langColor.copy(alpha = 0.12f), Color.Transparent)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("📖", fontSize = 24.sp)
                            Text(
                                text = "Graded Parallel Stories",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Read authentic folklore, coffee traditions, and cultural heritage side-by-side with English translations, audio sentence playback, and tap-to-translate vocabulary tokens.",
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Stories List
        items(stories) { story: GradedStory ->
            StoryCardItem(
                story = story,
                langColor = langColor,
                onClick = { onOpenStory(story) }
            )
        }
    }
}

@Composable
private fun StoryCardItem(
    story: GradedStory,
    langColor: Color,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("story_card_${story.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = langColor.copy(alpha = 0.15f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(story.coverEmoji, fontSize = 14.sp)
                        Text(
                            text = story.cefrLevel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = langColor
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "⏱️ ${story.estimatedMinutes} min",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "💎 +${story.xpReward} XP",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = HornGold
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = story.titleNative,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = story.titleEnglish,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = langColor
                )
            }

            Text(
                text = story.summary,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().testTag("read_story_btn_${story.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = langColor)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Read & Listen Side-by-Side", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// -------------------------------------------------------------
// GRADED STORY FULL READER DIALOG WITH PARALLEL AUDIO & VOCAB TOKENS
// -------------------------------------------------------------

@Composable
fun GradedStoryReaderDialog(
    story: GradedStory,
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    onComplete: (Int) -> Unit
) {
    var showEnglishParallel by remember { mutableStateOf(true) }
    var selectedToken by remember { mutableStateOf<VocabularyToken?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_story_reader")) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = story.titleNative,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = story.titleEnglish,
                            fontSize = 12.sp,
                            color = HornEmerald,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Parallel English Translation Toggle
                    IconButton(
                        onClick = { showEnglishParallel = !showEnglishParallel },
                        modifier = Modifier.testTag("toggle_parallel_english")
                    ) {
                        Icon(
                            imageVector = if (showEnglishParallel) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle Translation",
                            tint = if (showEnglishParallel) HornEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                // Scrollable Story Content
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Cultural context box
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = HornGold.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, HornGold.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text("💡", fontSize = 16.sp)
                                Text(
                                    text = story.culturalBackground,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    items(story.paragraphs) { paragraph: StoryParagraph ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    paragraph.speakerName?.let { speaker ->
                                        Text(
                                            text = "🗣️ $speaker",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = HornEmerald
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            viewModel.speakText(
                                                paragraph.nativeSentence,
                                                paragraph.phoneticTransliteration,
                                                story.languageId
                                            )
                                        },
                                        modifier = Modifier.size(28.dp).testTag("play_para_${paragraph.id}")
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Listen",
                                            tint = HornEmerald,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                // Native Text
                                Text(
                                    text = paragraph.nativeSentence,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    lineHeight = 24.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                // Phonetic Transliteration
                                Text(
                                    text = paragraph.phoneticTransliteration,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )

                                // Parallel English translation
                                AnimatedVisibility(visible = showEnglishParallel) {
                                    Text(
                                        text = paragraph.englishSentence,
                                        fontSize = 13.5.sp,
                                        lineHeight = 18.sp,
                                        color = HornEmerald,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                // Interactive Tap-to-Translate Vocabulary Tokens
                                if (paragraph.vocabularyTokens.isNotEmpty()) {
                                    Text(
                                        text = "Tap word for vocabulary breakdown:",
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(paragraph.vocabularyTokens) { token: VocabularyToken ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = HornEmerald.copy(alpha = 0.12f),
                                                border = BorderStroke(1.dp, HornEmerald.copy(alpha = 0.3f)),
                                                modifier = Modifier
                                                    .clickable {
                                                        selectedToken = token
                                                        viewModel.speakText(token.word, token.phonetic, story.languageId)
                                                    }
                                                    .testTag("token_${token.word}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(token.word, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    Text("›", fontSize = 11.sp, color = HornEmerald)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Active Token Inspector Popup
                    selectedToken?.let { token ->
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = HornEmerald.copy(alpha = 0.15f),
                                border = BorderStroke(1.5.dp, HornEmerald),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "${token.word} (${token.phonetic})",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Translation: ${token.translation}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = HornEmerald
                                        )
                                        if (token.grammaticalRole.isNotEmpty()) {
                                            Text(
                                                text = "Role: ${token.grammaticalRole}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            viewModel.speakText(token.word, token.phonetic, story.languageId)
                                        }
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Pronounce", tint = HornEmerald)
                                    }
                                }
                            }
                        }
                    }
                }

                // Complete Story Button
                Button(
                    onClick = { onComplete(story.xpReward) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .testTag("finish_story_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = HornEmerald)
                ) {
                    Text("Complete Story (+${story.xpReward} XP)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 2. DIALOGUES TAB (Babbel / Busuu Conversational Roleplays)
// -------------------------------------------------------------

@Composable
private fun DialoguesTabContent(
    viewModel: MainViewModel,
    selectedLanguage: HornLanguage,
    onOpenDialogue: (DialogueScenario) -> Unit
) {
    val dialogues: List<DialogueScenario> = remember(selectedLanguage) {
        viewModel.altLearningRepository.getDialoguesForLanguage(selectedLanguage.id)
    }
    val langColor = Color(selectedLanguage.primaryColorHex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 60.dp)
    ) {
        // Banner card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, langColor.copy(alpha = 0.25f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(langColor.copy(alpha = 0.12f), Color.Transparent)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("💬", fontSize = 24.sp)
                            Text(
                                text = "Real-Life Conversational Dialogues",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Practice realistic scenarios—from bargaining at open-air souqs and ordering traditional coffee to greeting monastic scholars. Choose your responses, listen to native audio, and learn cultural etiquette.",
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Dialogues List
        items(dialogues) { dialogue: DialogueScenario ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDialogue(dialogue) }
                    .testTag("dialogue_card_${dialogue.id}")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = langColor.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(dialogue.coverEmoji, fontSize = 14.sp)
                                Text(
                                    text = dialogue.settingLocation,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = langColor
                                )
                            }
                        }

                        Text(
                            text = "💎 +${dialogue.xpReward} XP",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = HornGold
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = dialogue.titleNative,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = dialogue.title,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = langColor
                        )
                    }

                    Text(
                        text = dialogue.situation,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = { onOpenDialogue(dialogue) },
                        modifier = Modifier.fillMaxWidth().testTag("start_dialogue_btn_${dialogue.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = langColor)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Start Conversation Roleplay", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// DIALOGUE ROLEPLAY INTERACTIVE MODAL
// -------------------------------------------------------------

@Composable
fun DialogueRoleplayDialog(
    dialogue: DialogueScenario,
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    onComplete: (Int) -> Unit
) {
    var revealedTurnsCount by remember { mutableStateOf(1) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var optionFeedback by remember { mutableStateOf<Boolean?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = dialogue.titleNative,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = dialogue.title,
                            fontSize = 12.sp,
                            color = HornEmerald
                        )
                    }

                    Box(modifier = Modifier.size(36.dp))
                }

                // Etiquette Tip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HornEmerald.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, HornEmerald.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💡", fontSize = 14.sp)
                        Text(
                            text = dialogue.culturalEtiquetteTip,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                // Dialogue Turns Feed
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val visibleTurns = dialogue.turns.take(revealedTurnsCount)
                    items(visibleTurns) { turn: DialogueTurn ->
                        DialogueTurnBubble(turn = turn, viewModel = viewModel, languageId = dialogue.languageId)
                    }

                    // Interactive User Response Step
                    if (revealedTurnsCount <= dialogue.turns.size) {
                        val currentTurn = dialogue.turns[revealedTurnsCount - 1]
                        if (currentTurn.isUserTurn && optionFeedback != true) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Your Turn: Choose the best response",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = HornEmerald
                                    )
                                    currentTurn.userOptions.forEachIndexed { index, option ->
                                        OutlinedButton(
                                            onClick = {
                                                selectedOptionIndex = index
                                                if (index == currentTurn.correctOptionIndex) {
                                                    optionFeedback = true
                                                    viewModel.speakText(currentTurn.nativeText, currentTurn.phonetic, dialogue.languageId)
                                                    if (revealedTurnsCount < dialogue.turns.size) {
                                                        revealedTurnsCount++
                                                    }
                                                } else {
                                                    optionFeedback = false
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth().testTag("dialogue_option_$index"),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(
                                                1.5.dp,
                                                if (selectedOptionIndex == index) {
                                                    if (optionFeedback == true) HornEmerald else HeartRed
                                                } else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                            )
                                        ) {
                                            Text(
                                                text = option,
                                                fontSize = 13.sp,
                                                textAlign = TextAlign.Start,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }

                                    if (optionFeedback == false) {
                                        Text(
                                            text = "❌ Try again! Pick the polite, appropriate response.",
                                            color = HeartRed,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Next Turn or Complete Button
                if (revealedTurnsCount < dialogue.turns.size && dialogue.turns[revealedTurnsCount - 1].isUserTurn == false) {
                    Button(
                        onClick = { revealedTurnsCount++ },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HornEmerald)
                    ) {
                        Text("Continue Dialogue ›", fontWeight = FontWeight.Bold)
                    }
                } else if (revealedTurnsCount >= dialogue.turns.size) {
                    Button(
                        onClick = { onComplete(dialogue.xpReward) },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("finish_dialogue_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HornEmerald)
                    ) {
                        Text("Finish Conversation (+${dialogue.xpReward} XP)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogueTurnBubble(
    turn: DialogueTurn,
    viewModel: MainViewModel,
    languageId: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (turn.isUserTurn) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!turn.isUserTurn) {
            Surface(
                shape = CircleShape,
                color = HornEmerald.copy(alpha = 0.2f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(turn.speakerAvatar, fontSize = 18.sp)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (turn.isUserTurn) 16.dp else 4.dp,
                bottomEnd = if (turn.isUserTurn) 4.dp else 16.dp
            ),
            color = if (turn.isUserTurn) HornEmerald.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(
                1.dp,
                if (turn.isUserTurn) HornEmerald.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
            ),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = turn.speakerRole,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (turn.isUserTurn) HornEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    IconButton(
                        onClick = { viewModel.speakText(turn.nativeText, turn.phonetic, languageId) }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speak",
                            tint = HornEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Text(
                    text = turn.nativeText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = turn.phonetic,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = turn.englishText,
                    fontSize = 12.5.sp,
                    color = HornEmerald,
                    fontWeight = FontWeight.Medium
                )

                turn.grammarNote?.let { note ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        Text(
                            text = "💡 $note",
                            fontSize = 10.5.sp,
                            modifier = Modifier.padding(6.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (turn.isUserTurn) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = HornEmerald,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(turn.speakerAvatar, fontSize = 18.sp)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 3. AUDIO IMMERSION TAB (Pimsleur Hands-Free Spaced Recall)
// -------------------------------------------------------------

@Composable
private fun AudioImmersionTabContent(
    viewModel: MainViewModel,
    selectedLanguage: HornLanguage,
    onStartSession: () -> Unit
) {
    val prompts: List<PimsleurAudioPrompt> = remember(selectedLanguage) {
        viewModel.altLearningRepository.getAudioPromptsForLanguage(selectedLanguage.id)
    }
    val langColor = Color(selectedLanguage.primaryColorHex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 60.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, langColor.copy(alpha = 0.25f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(langColor.copy(alpha = 0.12f), Color.Transparent)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🎙️", fontSize = 24.sp)
                            Text(
                                text = "Hands-Free Audio Recall",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Based on the proven Pimsleur audio method. Hear an English prompt, pause 3 seconds to recall and speak out loud in ${selectedLanguage.englishName}, then hear the native speaker reveal and phonetic syllable breakdown.",
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = onStartSession,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("start_audio_immersion_btn"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = langColor)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Text("Start Audio Immersion Session", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }

        items(prompts) { prompt: PimsleurAudioPrompt ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = prompt.englishPrompt,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(
                            onClick = {
                                viewModel.speakText(prompt.targetNativeResponse, prompt.targetPhonetic, selectedLanguage.id)
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Pronounce", tint = langColor)
                        }
                    }

                    Text(
                        text = prompt.targetNativeResponse,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = langColor
                    )
                    Text(
                        text = prompt.targetPhonetic,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Syllable breakdown chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        items(prompt.breakdownPhonetics) { syllable: String ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = langColor.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, langColor.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = syllable,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = langColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "💡 ${prompt.usageContextTip}",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// PIMSLEUR AUDIO SESSION DIALOG WITH ACTIVE 3S COUNTDOWN
// -------------------------------------------------------------

@Composable
fun PimsleurAudioSessionDialog(
    viewModel: MainViewModel,
    selectedLanguage: HornLanguage,
    onDismiss: () -> Unit,
    onComplete: (Int) -> Unit
) {
    val prompts: List<PimsleurAudioPrompt> = remember(selectedLanguage) {
        viewModel.altLearningRepository.getAudioPromptsForLanguage(selectedLanguage.id)
    }
    var currentIndex by remember { mutableStateOf(0) }
    var isRevealed by remember { mutableStateOf(false) }
    var countdownSeconds by remember { mutableStateOf(3) }
    var isCountingDown by remember { mutableStateOf(true) }

    val currentPrompt = prompts.getOrNull(currentIndex)

    LaunchedEffect(currentIndex, isCountingDown) {
        if (isCountingDown) {
            countdownSeconds = 3
            while (countdownSeconds > 0) {
                delay(1000)
                countdownSeconds--
            }
            isRevealed = true
            isCountingDown = false
            currentPrompt?.let { prompt ->
                viewModel.speakText(prompt.targetNativeResponse, prompt.targetPhonetic, selectedLanguage.id)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, HornEmerald),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Prompt ${currentIndex + 1}/${prompts.size}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = HornEmerald
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                currentPrompt?.let { prompt ->
                    Text(
                        text = prompt.englishPrompt,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (isCountingDown) {
                        Surface(
                            shape = CircleShape,
                            color = HornEmerald.copy(alpha = 0.2f),
                            modifier = Modifier.size(80.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$countdownSeconds",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = HornEmerald
                                )
                            }
                        }
                        Text(
                            text = "🎙️ Speak out loud in ${selectedLanguage.englishName}!",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HornEmerald
                        )
                    } else if (isRevealed) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = HornEmerald.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, HornEmerald),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = prompt.targetNativeResponse,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = prompt.targetPhonetic,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HornEmerald
                                )

                                IconButton(
                                    onClick = {
                                        viewModel.speakText(prompt.targetNativeResponse, prompt.targetPhonetic, selectedLanguage.id)
                                    }
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Replay", tint = HornEmerald)
                                }
                            }
                        }
                    }

                    if (isRevealed) {
                        Button(
                            onClick = {
                                if (currentIndex + 1 < prompts.size) {
                                    currentIndex++
                                    isRevealed = false
                                    isCountingDown = true
                                } else {
                                    onComplete(30)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HornEmerald)
                        ) {
                            Text(
                                text = if (currentIndex + 1 < prompts.size) "Next Prompt ›" else "Finish Session (+30 XP)",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 4. GRAMMAR & FIDEL TAB (LingoDeer Structured Matrix & Fidel Syllabary)
// -------------------------------------------------------------

@Composable
private fun GrammarAndFidelTabContent(
    viewModel: MainViewModel,
    selectedLanguage: HornLanguage
) {
    val topics: List<GrammarTopic> = remember(selectedLanguage) {
        viewModel.altLearningRepository.getGrammarTopicsForLanguage(selectedLanguage.id)
    }
    val langColor = Color(selectedLanguage.primaryColorHex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 60.dp)
    ) {
        // Banner
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, langColor.copy(alpha = 0.25f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(langColor.copy(alpha = 0.12f), Color.Transparent)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("📐", fontSize = 24.sp)
                            Text(
                                text = "Linguistic Grammar & Script Matrix",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "LingoDeer-style explicit syntax breakdowns, SOV word order rules, suffix pronouns, triliteral root patterns, and Fidel syllabary sound charts.",
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Grammar Topics
        items(topics) { topic: GrammarTopic ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = topic.titleNative,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = langColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = topic.cefrLevel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = langColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = topic.title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = langColor
                    )

                    Text(
                        text = topic.coreRuleSummary,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Formulas
                    topic.formulas.forEach { formula ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = langColor.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, langColor.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Formula: $formula",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = langColor,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    // Examples with Audio
                    Text("Examples:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    topic.examples.forEach { example ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = example.nativeSentence,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = example.englishTranslation,
                                        fontSize = 12.sp,
                                        color = langColor
                                    )
                                    Text(
                                        text = example.breakdown,
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.speakText(example.nativeSentence, example.phonetic, selectedLanguage.id) }
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Play", tint = langColor, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }

                    // Mistakes to avoid
                    if (topic.commonMistakesToAvoid.isNotEmpty()) {
                        Text("⚠️ Common Pitfalls to Avoid:", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = HeartRed)
                        topic.commonMistakesToAvoid.forEach { mistake ->
                            Text(
                                text = "• $mistake",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 5. CLOZE CONTEXT SPEED TRAINER (Clozemaster High-Speed Sentence Drills)
// -------------------------------------------------------------

@Composable
private fun ClozeSpeedTrainerContent(
    viewModel: MainViewModel,
    selectedLanguage: HornLanguage,
    onRewardEarned: (Int, Int, String) -> Unit
) {
    val clozeList: List<ClozeSentence> = remember(selectedLanguage) {
        viewModel.altLearningRepository.getClozeSentencesForLanguage(selectedLanguage.id)
    }
    var currentExerciseIndex by remember { mutableStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var isCorrect by remember { mutableStateOf<Boolean?>(null) }
    val langColor = Color(selectedLanguage.primaryColorHex)

    val currentExercise = clozeList.getOrNull(currentExerciseIndex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 60.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, langColor.copy(alpha = 0.25f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(langColor.copy(alpha = 0.12f), Color.Transparent)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🧩", fontSize = 24.sp)
                            Text(
                                text = "Contextual Cloze Deletion",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Learn high-frequency syntax in full context rather than isolated flashcards (Clozemaster method). Fill the missing word to complete the sentence.",
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        currentExercise?.let { exercise ->
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, langColor.copy(alpha = 0.4f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Exercise ${currentExerciseIndex + 1} of ${clozeList.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = langColor
                        )

                        // Sentence with missing blank
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = exercise.sentenceWithBlank,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = exercise.englishTranslation,
                                    fontSize = 13.5.sp,
                                    color = langColor,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Cloze Options
                        exercise.options.forEachIndexed { index, opt ->
                            val isThisSelected = selectedOption == index
                            val buttonBorder = when {
                                isThisSelected && isCorrect == true -> BorderStroke(2.dp, HornEmerald)
                                isThisSelected && isCorrect == false -> BorderStroke(2.dp, HeartRed)
                                else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            }

                            OutlinedButton(
                                onClick = {
                                    if (isCorrect == null) {
                                        selectedOption = index
                                        if (index == exercise.correctIndex) {
                                            isCorrect = true
                                            viewModel.speakText(exercise.fullNativeSentence, languageId = selectedLanguage.id)
                                            onRewardEarned(15, 2, "✨ Correct! +15 XP")
                                        } else {
                                            isCorrect = false
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("cloze_opt_$index"),
                                shape = RoundedCornerShape(14.dp),
                                border = buttonBorder,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isThisSelected && isCorrect == true) HornEmerald.copy(alpha = 0.12f) else Color.Transparent
                                )
                            ) {
                                Text(
                                    text = opt,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Explanation Feedback
                        isCorrect?.let { correct ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (correct) HornEmerald.copy(alpha = 0.15f) else HeartRed.copy(alpha = 0.15f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (correct) "✅ ${exercise.grammarExplanation}" else "❌ Incorrect. Look closely at the context.",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (correct) HornEmerald else HeartRed,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            Button(
                                onClick = {
                                    if (currentExerciseIndex + 1 < clozeList.size) {
                                        currentExerciseIndex++
                                    } else {
                                        currentExerciseIndex = 0
                                    }
                                    selectedOption = null
                                    isCorrect = null
                                },
                                modifier = Modifier.fillMaxWidth().testTag("next_cloze_btn"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = langColor)
                            ) {
                                Text("Next Cloze Sentence ›", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 6. LINGUISTIC DIMENSIONS TAB (Auditory, Morphology, Syntax, Semantics, Pragmatics, Culture)
// =========================================================================

@Composable
private fun LinguisticDimensionsTabContent(
    viewModel: MainViewModel,
    selectedLanguage: HornLanguage
) {
    val dimensions = remember(selectedLanguage) {
        viewModel.altLearningRepository.getLinguisticDimensionsForLanguage(selectedLanguage.id)
    }
    val langColor = Color(selectedLanguage.primaryColorHex)
    var selectedBranch by remember { mutableStateOf<LinguisticBranch?>(null) }
    val filteredDimensions = remember(dimensions, selectedBranch) {
        if (selectedBranch == null) dimensions else dimensions.filter { it.branch == selectedBranch }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 60.dp)
    ) {
        // Hero Banner
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, langColor.copy(alpha = 0.25f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(langColor.copy(alpha = 0.14f), Color.Transparent)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🔬", fontSize = 24.sp)
                            Text(
                                text = "The 6 Fundamental Linguistic Pillars",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Auditory/Phonetics, Morphology, Syntax, Semantics, Pragmatics, and Cultural Context. Master how words are formed, pronounced, arranged, and interpreted in social life.",
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Branch Selection Chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedBranch == null,
                        onClick = { selectedBranch = null },
                        label = { Text("All 6 Pillars (${dimensions.size})", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = langColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                items(LinguisticBranch.values()) { branch ->
                    val isSelected = selectedBranch == branch
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedBranch = if (isSelected) null else branch },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(branch.icon, fontSize = 12.sp)
                                Text(branch.title, fontSize = 12.sp)
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = langColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Definition & Function Callout Box
        selectedBranch?.let { branch ->
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = langColor.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, langColor.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(branch.icon, fontSize = 18.sp)
                            Text(
                                text = branch.title,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = langColor
                            )
                        }
                        Text(
                            text = "📖 Definition: ${branch.definition}",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "⚙️ Function: ${branch.functionDescription}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Deep-Dive Cards
        items(filteredDimensions) { deepDive ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(deepDive.branch.icon, fontSize = 20.sp)
                            Column {
                                Text(
                                    text = deepDive.nativeTitle,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = deepDive.topicTitle,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = langColor
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = langColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = deepDive.branch.title,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = langColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = deepDive.coreConcept,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 18.sp
                    )

                    // Auditory or Technical Insight Box
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("🔊", fontSize = 13.sp)
                                Text(
                                    text = "Auditory / Structural Insight",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = deepDive.auditoryOrTechnicalNote,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    // Practical Application
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = HornEmerald.copy(alpha = 0.08f),
                        border = BorderStroke(0.5.dp, HornEmerald.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("💡", fontSize = 13.sp)
                                Text(
                                    text = "Practical Communication Rule",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = HornEmerald
                                )
                            }
                            Text(
                                text = deepDive.practicalApplication,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    // Examples
                    if (deepDive.examples.isNotEmpty()) {
                        Text(
                            text = "Authentic Linguistic Examples:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        deepDive.examples.forEach { example ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = example.nativeSentence,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = example.englishTranslation,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "🔬 ${example.breakdown}",
                                            fontSize = 11.sp,
                                            color = langColor
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.speakText(example.nativeSentence, phonetic = example.phonetic, languageId = selectedLanguage.id) }
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Pronounce",
                                            tint = langColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Cultural Etiquette / Historical Note
                    deepDive.culturalEtiquetteOrHistoricalNote?.let { note ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text("🏛️", fontSize = 14.sp)
                            Text(
                                text = "Cultural Context: $note",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 7. IDIOMS, PROVERBS & WAX/GOLD TAB (ተረትና ምሳሌ / ሰምና ወርቅ)
// =========================================================================

@Composable
private fun IdiomsAndProverbsTabContent(
    viewModel: MainViewModel,
    selectedLanguage: HornLanguage,
    onRewardEarned: (Int, Int, String) -> Unit
) {
    val idioms = remember(selectedLanguage) {
        viewModel.altLearningRepository.getIdiomsForLanguage(selectedLanguage.id)
    }
    val langColor = Color(selectedLanguage.primaryColorHex)
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var quizItem by remember { mutableStateOf<IdiomProverbItem?>(null) }

    val categories = remember(idioms) {
        listOf("All") + idioms.map { it.category }.distinct()
    }

    val filteredList = remember(idioms, selectedCategory, searchQuery) {
        idioms.filter { item ->
            val matchesCategory = (selectedCategory == "All" || item.category == selectedCategory)
            val matchesSearch = searchQuery.isBlank() ||
                item.nativeText.contains(searchQuery, ignoreCase = true) ||
                item.literalTranslation.contains(searchQuery, ignoreCase = true) ||
                item.figurativeMeaning.contains(searchQuery, ignoreCase = true) ||
                (item.waxMeaning?.contains(searchQuery, ignoreCase = true) == true) ||
                (item.goldMeaning?.contains(searchQuery, ignoreCase = true) == true)
            matchesCategory && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 60.dp)
    ) {
        // Hero Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, langColor.copy(alpha = 0.25f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(HornGold.copy(alpha = 0.15f), Color.Transparent)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🍯", fontSize = 24.sp)
                            Text(
                                text = "Wax & Gold (ሰምና ወርቅ) & Horn Proverbs",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Discover the world-renowned Ethiopian art of double entendre: the surface Wax (ሰም) melts away to reveal the profound hidden Gold (ወርቅ). Explore classical proverbs, idioms, and Qene wit.",
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Search & Category Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search proverbs, idioms, or poems...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = langColor) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = category },
                            label = { Text(category, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = langColor,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        // Idiom Cards
        items(filteredList) { item ->
            IdiomProverbCard(
                item = item,
                langColor = langColor,
                onSpeak = { text -> viewModel.speakText(text, languageId = selectedLanguage.id) },
                onLaunchQuiz = { quizItem = item }
            )
        }
    }

    // Mini Quiz Modal Dialog
    quizItem?.let { item ->
        IdiomQuizDialog(
            item = item,
            langColor = langColor,
            onDismiss = { quizItem = null },
            onComplete = {
                quizItem = null
                onRewardEarned(20, 5, "🎉 Wit Master! +20 XP & +5 Gems earned for unlocking the Gold!")
            }
        )
    }
}

@Composable
private fun IdiomProverbCard(
    item: IdiomProverbItem,
    langColor: Color,
    onSpeak: (String) -> Unit,
    onLaunchQuiz: () -> Unit
) {
    var isGoldRevealed by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = langColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = item.category,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = langColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = item.difficulty,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Native Text & Audio Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.nativeText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 24.sp
                    )
                    Text(
                        text = item.phonetic,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = langColor
                    )
                }

                IconButton(
                    onClick = { onSpeak(item.nativeText) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(langColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speak Proverb",
                            tint = langColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Literal & Figurative Meaning
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "🌱 Literal: \"${item.literalTranslation}\"",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "💡 Figurative: ${item.figurativeMeaning}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Wax and Gold Toggle / Reveal Button
            if (item.waxMeaning != null && item.goldMeaning != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HornGold.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, HornGold.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isGoldRevealed = !isGoldRevealed }
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("🍯", fontSize = 14.sp)
                                Text(
                                    text = if (isGoldRevealed) "Hide Wax & Gold Layers" else "Reveal Wax & Gold (ሰምና ወርቅ)",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = HornGold
                                )
                            }
                            Icon(
                                imageVector = if (isGoldRevealed) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle Gold",
                                tint = HornGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        AnimatedVisibility(visible = isGoldRevealed) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                                HorizontalDivider(color = HornGold.copy(alpha = 0.2f))
                                Text(
                                    text = "🕯️ ${item.waxMeaning}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.sp
                                )
                                Text(
                                    text = "👑 ${item.goldMeaning}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HornGold,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }
            }

            // Usage Context
            Text(
                text = "📜 Context: ${item.usageContext}",
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 15.sp
            )

            // Test Your Wit Challenge Button
            OutlinedButton(
                onClick = onLaunchQuiz,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, langColor.copy(alpha = 0.4f))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("🎯", fontSize = 14.sp)
                    Text("Test Your Wit (+20 XP)", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = langColor)
                }
            }
        }
    }
}

@Composable
private fun IdiomQuizDialog(
    item: IdiomProverbItem,
    langColor: Color,
    onDismiss: () -> Unit,
    onComplete: () -> Unit
) {
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var isSubmitted by remember { mutableStateOf(false) }

    // Prepare quiz choices: correct figurative meaning + 2 distractors
    val options = remember(item) {
        listOf(
            item.figurativeMeaning,
            "Literal physical interpretation without metaphorical depth",
            "A humorous statement intended solely for mocking adversaries"
        ).shuffled()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight(),
            border = BorderStroke(1.dp, langColor.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("🎯", fontSize = 20.sp)
                        Text(
                            text = "Test Your Wit (ፈተና)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = langColor.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = item.nativeText,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.phonetic,
                            fontSize = 12.sp,
                            color = langColor
                        )
                    }
                }

                Text(
                    text = "What is the true figurative wisdom (ወርቅ / ጥበብ) of this proverb?",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Options
                options.forEachIndexed { index, option ->
                    val isSelected = selectedOptionIndex == index
                    val isCorrectOption = option == item.figurativeMeaning
                    val containerColor = when {
                        isSubmitted && isCorrectOption -> HornEmerald.copy(alpha = 0.15f)
                        isSubmitted && isSelected && !isCorrectOption -> HeartRed.copy(alpha = 0.15f)
                        isSelected -> langColor.copy(alpha = 0.15f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = containerColor,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) langColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSubmitted) { selectedOptionIndex = index }
                    ) {
                        Text(
                            text = option,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp),
                            lineHeight = 17.sp
                        )
                    }
                }

                // Action Button
                if (!isSubmitted) {
                    Button(
                        onClick = {
                            if (selectedOptionIndex != null) {
                                isSubmitted = true
                            }
                        },
                        enabled = selectedOptionIndex != null,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = langColor)
                    ) {
                        Text("Verify Answer", fontWeight = FontWeight.Bold)
                    }
                } else {
                    val correct = selectedOptionIndex?.let { options[it] == item.figurativeMeaning } ?: false
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (correct) HornEmerald.copy(alpha = 0.15f) else HeartRed.copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (correct) "🎉 Excellent! You have decoded the true wisdom." else "❌ Look deeper into the figurative context.",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (correct) HornEmerald else HeartRed,
                                modifier = Modifier.padding(10.dp)
                            )
                        }

                        Button(
                            onClick = onComplete,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = langColor)
                        ) {
                            Text("Claim Reward & Continue ›", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 8. GLOBAL OPEN SOURCE REPOSITORIES, DATASETS & ARCHIVES TAB
// =========================================================================

@Composable
private fun GlobalRepositoriesTabContent(
    viewModel: MainViewModel,
    selectedLanguage: HornLanguage
) {
    val allRepositories = remember {
        viewModel.altLearningRepository.getGlobalRepositories()
    }
    val langColor = Color(selectedLanguage.primaryColorHex)
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    var copiedItemTitle by remember { mutableStateOf<String?>(null) }
    var filterByLanguageOnly by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedDomain by remember { mutableStateOf("All Domains") }

    val domains = remember(allRepositories) {
        listOf("All Domains") + allRepositories.map { it.primaryDomain }.distinct()
    }

    val displayList = remember(allRepositories, filterByLanguageOnly, selectedLanguage, searchQuery, selectedDomain) {
        allRepositories.filter { repo ->
            val matchesLang = !filterByLanguageOnly || repo.languagesCovered.any {
                it.equals(selectedLanguage.id, ignoreCase = true) || it.equals("All", ignoreCase = true)
            }
            val matchesDomain = (selectedDomain == "All Domains" || repo.primaryDomain == selectedDomain)
            val matchesSearch = searchQuery.isBlank() ||
                repo.title.contains(searchQuery, ignoreCase = true) ||
                repo.nativeName.contains(searchQuery, ignoreCase = true) ||
                repo.hostingPlatform.contains(searchQuery, ignoreCase = true) ||
                repo.description.contains(searchQuery, ignoreCase = true) ||
                repo.primaryDomain.contains(searchQuery, ignoreCase = true)
            matchesLang && matchesDomain && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 60.dp)
    ) {
        // Hero Header
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, langColor.copy(alpha = 0.25f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(HornPurple.copy(alpha = 0.14f), Color.Transparent)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🌐", fontSize = 24.sp)
                            Text(
                                text = "Global Open Source Language Repositories",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Curated world-class academic datasets, GitHub repositories, Hugging Face speech models, syntax treebanks, and liturgical manuscript archives for Horn of Africa languages.",
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Search and Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search GitHub, Hugging Face, datasets...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = langColor) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = filterByLanguageOnly,
                        onClick = { filterByLanguageOnly = !filterByLanguageOnly },
                        label = {
                            Text(
                                if (filterByLanguageOnly) "Showing ${selectedLanguage.englishName} Only" else "Show All Horn Languages",
                                fontSize = 11.5.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = langColor,
                            selectedLabelColor = Color.White
                        )
                    )

                    Text(
                        text = "${displayList.size} Repositories",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Domain Filter Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(domains) { domain ->
                        val isSelected = selectedDomain == domain
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedDomain = domain },
                            label = { Text(domain, fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HornPurple,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        // Copied Banner
        copiedItemTitle?.let { title ->
            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = HornEmerald.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, HornEmerald.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("📋", fontSize = 14.sp)
                        Text(
                            text = "Copied citation & link for $title to clipboard!",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = HornEmerald
                        )
                    }
                }
            }
        }

        // Repository Cards
        items(displayList) { repo ->
            GlobalRepositoryCard(
                repo = repo,
                langColor = langColor,
                onCopy = {
                    clipboardManager.setText(androidx.compose.ui.text.AnnotatedString("${repo.title}\n${repo.urlOrReference}\n${repo.description}"))
                    copiedItemTitle = repo.title
                }
            )
        }
    }
}

@Composable
private fun GlobalRepositoryCard(
    repo: GlobalRepositoryItem,
    langColor: Color,
    onCopy: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(repo.iconEmoji, fontSize = 24.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = repo.title,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 20.sp
                        )
                        Text(
                            text = repo.nativeName,
                            fontSize = 12.sp,
                            color = langColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = HornPurple.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = repo.hostingPlatform,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = HornPurple,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            // Badges Row
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "📁 ${repo.primaryDomain}",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = HornEmerald.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "⚖️ ${repo.licenseOrAccess}",
                        fontSize = 10.5.sp,
                        color = HornEmerald,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Description
            Text(
                text = repo.description,
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 17.sp
            )

            // Linguistic Value Box
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("💡", fontSize = 12.sp)
                    Text(
                        text = repo.linguisticValue,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )
                }
            }

            // Footer URL & Copy Citation Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🔗 ${repo.urlOrReference}",
                    fontSize = 11.sp,
                    color = HornTeal,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )

                FilledTonalButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = langColor.copy(alpha = 0.15f))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Link", tint = langColor, modifier = Modifier.size(13.dp))
                        Text("Copy Info", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = langColor)
                    }
                }
            }
        }
    }
}


