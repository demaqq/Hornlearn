package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.TutorSpecialtyMode
import com.example.ui.theme.*
import com.example.ui.viewmodel.AITutorViewModel
import com.example.ui.viewmodel.ChatMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AITutorScreen(
    tutorViewModel: AITutorViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by tutorViewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val clipboardManager = LocalClipboardManager.current

    // Auto-scroll on new message
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    val supportedLanguages = listOf(
        "Amharic" to "🇪🇹 Amharic",
        "Ge'ez" to "📜 Ge'ez",
        "Afaan Oromoo" to "🌳 Oromo",
        "Tigrinya" to "🇪🇷 Tigrinya",
        "Somali" to "🇸🇴 Somali"
    )

    // Dynamic prompt suggestions based on selected language and mode
    val contextualPrompts = remember(uiState.selectedLanguage, uiState.specialtyMode) {
        when (uiState.specialtyMode) {
            TutorSpecialtyMode.WAX_AND_GOLD -> listOf(
                "Break down the Wax & Gold in: 'ሞኝ ነው አሉ ገበሬው ዘሩን መሬት ጣለው'",
                "Analyze the double entendre (ሰምና ወርቅ) in: 'እኔስ እወዳለሁ የጠዋት ፀሐይ'",
                "Explain the proverb 'ድር ቢያብር አንበሳ ያስር' and its cultural context",
                "Explain Classical Ge'ez Qene poetry: Sem (ሰም) vs Werq (ወርቅ) in monastic tradition"
            )

            TutorSpecialtyMode.LINGUISTIC_DIMENSIONS -> listOf(
                "Analyze the Auditory & Ejective consonants (ጠ, ጨ, ጰ, ጸ, ቀ) and gemination (መጥበቅ)",
                "Explain the Morphology: Triliteral roots (√C1-C2-C3) and derived verb stems (I, II, III)",
                "Break down the Syntax: Strict SOV order and construct state chains (-ä)",
                "Examine Pragmatics: Ethiopian honorific registers ('እርስዎ' ərswo) and politeness strategies"
            )

            TutorSpecialtyMode.GRAMMAR_ANALYSIS -> when (uiState.selectedLanguage) {
                "Amharic" -> listOf(
                    "Explain Amharic SOV word order & relative clauses with 'የ- / የም-'",
                    "How do possessive suffix pronouns work (-ዬ, -ህ, -ሽ, -ው, -ዋ)?",
                    "Break down the passive verb stem 'ተ-ሰብሮ' vs active 'ሰብሮ'"
                )
                "Ge'ez" -> listOf(
                    "Conjugate the 3 verbal stems: Type A (ቀተለ), Type B (ቀደሰ), Type C (ባረከ)",
                    "Explain the construct state (Status Constructus) with '-ä' ending",
                    "Difference between Jussive (ይቅትል) and Imperfect (ይቀትል)"
                )
                "Afaan Oromoo" -> listOf(
                    "Explain Oromo contrastive vowel length (aa, ee, ii, oo, uu)",
                    "How do Nominative (-ni/-ti) vs Dative (-f) noun cases work?",
                    "Explain the focus particles 'dha', 'tu', and 'ti'"
                )
                "Tigrinya" -> listOf(
                    "Explain Tigrinya continuous aspect with auxiliary 'ኣሎ' (alo)",
                    "How does the genitive particle 'ናይ' (Nay) function?",
                    "Explain direct object marking with 'ን-' (N-)"
                )
                "Somali" -> listOf(
                    "Explain the 3 focus particles: 'baa', 'ayaa', and 'waxaa'",
                    "How does gender polarity work in Somali plural nouns?",
                    "Explain definite article suffixes (-ka, -ta, -da, -ga)"
                )
                else -> listOf("Explain core syntactic rules and verb paradigms")
            }

            TutorSpecialtyMode.ETYMOLOGY_ROOTS -> listOf(
                "Trace the root √ ሰ-ለ-መ (s-l-m) across Ge'ez, Amharic, Tigrinya & Semitic cognates (Leslau)",
                "Explain the root √ ን-ጉ-ሥ (n-g-ś) and terms like 'ንጉሠ ነገሥት' / 'መንግሥት'",
                "Compare the word for 'Water' (ማይ / ውሃ / Bishaan / Biyo) across Horn families",
                "Trace biblical Aksumite loanwords from Greek & Ge'ez into modern languages"
            )

            TutorSpecialtyMode.WRITING_CORRECTOR -> listOf(
                "Proofread this Amharic sentence: 'እኔ ትላንት ወደ ገበያ ሄዳለሁ።'",
                "Check my Oromo greeting: 'Ashamaa nagaan dhuftanii?'",
                "Review my Ge'ez transcription: 'ስብሐት ለእግዚአብሔር በአርያም'",
                "Correct my Tigrinya email opening with proper polite honorifics"
            )

            TutorSpecialtyMode.ROLEPLAY_COACH -> listOf(
                "Let's roleplay: Ordering traditional Ethiopian coffee (ቡና) at a café",
                "Bargaining politely for spices (በርበሬ) at Addis Ababa Merkato",
                "Asking for bus directions in Asmara (ትግርኛ)",
                "Welcoming an honored guest home in Afaan Oromoo (Keessummaa Simachuu)"
            )

            TutorSpecialtyMode.LITURGICAL_MANUSCRIPTS -> listOf(
                "Translate & dissect the Marian hymn: 'ሰላም ለኪ ኦ ማርያም ድንግል በሕሊናኪ'",
                "Explain traditional Saint Yared musical notation (ዜማ: ግዕዝ፣ ዕዝል፣ አራራይ)",
                "Break down an inscription from King Ezana's Axumite trilingual stela",
                "Explain Ge'ez ecclesiastical numerals from ፩ to ፻ and ፼ (GeezOrg)"
            )

            TutorSpecialtyMode.ALL_AROUND -> listOf(
                "What public NLP datasets exist for Ge'ez and Amharic (e.g. AGE dataset)?",
                "Give me an introductory masterclass on ${uiState.selectedLanguage} linguistics",
                "What are the most important grammar rules every learner must master?",
                "How is ${uiState.selectedLanguage} related to other Afroasiatic languages?",
                "Teach me 5 essential polite cultural expressions with full breakdowns"
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header Title Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = HornEmerald.copy(alpha = 0.15f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("🧠", fontSize = 20.sp)
                                }
                            }

                            Column {
                                Text(
                                    text = "Horn Master AI Tutor",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Surface(shape = CircleShape, color = SuccessGreen, modifier = Modifier.size(6.dp)) {}
                                    Text(
                                        text = "Gemini 3.1 Pro Preview • High Reasoning",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = HornEmerald
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { tutorViewModel.clearChat() },
                            modifier = Modifier.testTag("clear_chat_button")
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Clear Chat", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Horizontal Language Selector Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        items(supportedLanguages) { (key, label) ->
                            val isSelected = uiState.selectedLanguage.equals(key, ignoreCase = true)
                            FilterChip(
                                selected = isSelected,
                                onClick = { tutorViewModel.setLanguage(key) },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HornEmerald,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("tutor_lang_chip_$key")
                            )
                        }
                    }

                    // Specialty Mode Segmented Tabs
                    ScrollableTabRow(
                        selectedTabIndex = uiState.specialtyMode.ordinal,
                        edgePadding = 12.dp,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = HornEmerald,
                        divider = {}
                    ) {
                        TutorSpecialtyMode.values().forEach { mode ->
                            val isSelected = uiState.specialtyMode == mode
                            Tab(
                                selected = isSelected,
                                onClick = { tutorViewModel.setSpecialtyMode(mode) },
                                modifier = Modifier.testTag("tutor_mode_${mode.name.lowercase()}"),
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(mode.icon, fontSize = 13.sp)
                                        Text(
                                            text = mode.title,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) HornEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Chat Input & Preset Prompts Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.ime)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    // Quick Contextual Prompt Pills
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        items(contextualPrompts) { prompt ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .clickable { tutorViewModel.sendQuery(prompt) }
                                    .testTag("preset_prompt_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("✨", fontSize = 11.sp)
                                    Text(
                                        text = prompt,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Input Field & Send Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.promptInput,
                            onValueChange = { tutorViewModel.onPromptChange(it) },
                            placeholder = {
                                Text(
                                    text = "Ask about ${uiState.selectedLanguage} grammar, Leslau roots...",
                                    fontSize = 12.5.sp
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_prompt_input"),
                            shape = RoundedCornerShape(20.dp),
                            maxLines = 4
                        )

                        FloatingActionButton(
                            onClick = { tutorViewModel.sendQuery() },
                            containerColor = HornEmerald,
                            contentColor = Color.White,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("send_ai_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send Query",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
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
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(uiState.messages, key = { it.id }) { message ->
                    if (message.isUser) {
                        UserMessageItem(message)
                    } else {
                        TutorMessageItem(
                            message = message,
                            onSpeak = { text -> tutorViewModel.speak(text) },
                            onCopy = { text ->
                                clipboardManager.setText(AnnotatedString(text))
                            },
                            onSaveVocab = { native, meaning ->
                                tutorViewModel.savePhraseToVocabulary(
                                    nativeText = native,
                                    phonetic = native,
                                    english = meaning
                                )
                            }
                        )
                    }
                }

                // Generating / Thinking Indicator
                if (uiState.isGenerating) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = HornPurple.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, HornPurple.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                    color = HornPurple
                                )
                                Column {
                                    Text(
                                        text = "Gemini 3.1 Pro Preview Reasoning...",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = HornPurple
                                    )
                                    Text(
                                        text = "Synthesizing Afroasiatic morphology, Leslau roots & syntactic rules",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Notification Snackbar
            uiState.savedVocabularyNotification?.let { note ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HornEmerald,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp)
                        .clickable { tutorViewModel.clearNotification() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.BookmarkAdded, contentDescription = "Saved", tint = Color.White, modifier = Modifier.size(18.dp))
                        Text(note, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun UserMessageItem(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp),
            color = HornEmerald,
            shadowElevation = 1.5.dp,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (message.specialtyMode != TutorSpecialtyMode.ALL_AROUND) {
                    Text(
                        text = "${message.specialtyMode.icon} ${message.specialtyMode.title}",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                Text(
                    text = message.text,
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun TutorMessageItem(
    message: ChatMessage,
    onSpeak: (String) -> Unit,
    onCopy: (String) -> Unit,
    onSaveVocab: (String, String) -> Unit
) {
    var isThinkingExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
            modifier = Modifier.widthIn(max = 340.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Tutor Header with Audio, Copy & Bookmark
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(shape = CircleShape, color = HornEmerald.copy(alpha = 0.15f), modifier = Modifier.size(26.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(message.specialtyMode.icon, fontSize = 13.sp)
                            }
                        }
                        Column {
                            Text(
                                text = "Horn Master Tutor",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = HornEmerald
                            )
                            if (message.specialtyMode != TutorSpecialtyMode.ALL_AROUND) {
                                Text(
                                    text = message.specialtyMode.title,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row {
                        IconButton(
                            onClick = { onSpeak(message.text) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen", tint = HornEmerald, modifier = Modifier.size(17.dp))
                        }

                        IconButton(
                            onClick = { onCopy(message.text) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        }

                        IconButton(
                            onClick = { onSaveVocab(message.text.take(30), "Saved from AI Master Tutor") },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = "Save to Vocab", tint = HornGold, modifier = Modifier.size(17.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Optional Expandable Thinking Steps (High Reasoning Level)
                message.thinkingSteps?.let { steps ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = HornPurple.copy(alpha = 0.08f),
                        border = BorderStroke(0.5.dp, HornPurple.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isThinkingExpanded = !isThinkingExpanded }
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("🧠", fontSize = 12.sp)
                                    Text(
                                        text = "AI Thinking Process (Reasoning Steps)",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HornPurple
                                    )
                                }
                                Icon(
                                    imageVector = if (isThinkingExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = "Toggle Thinking",
                                    tint = HornPurple,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            AnimatedVisibility(visible = isThinkingExpanded) {
                                Column(modifier = Modifier.padding(top = 6.dp)) {
                                    HorizontalDivider(color = HornPurple.copy(alpha = 0.2f))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = steps,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Message Text Content
                Text(
                    text = message.text,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
