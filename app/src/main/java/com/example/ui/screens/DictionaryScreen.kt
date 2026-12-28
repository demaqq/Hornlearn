package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.AgeParallelSentence
import com.example.data.models.CorpusDomain
import com.example.data.models.DictionaryEntry
import com.example.data.models.DictionaryTranslation
import com.example.data.models.GeezReferenceItem
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.util.FuzzySearchResult

enum class DictionaryViewMode {
    MULTI_LANGUAGE,
    AGE_PARALLEL_CORPUS,
    GEEZ_COMPARATIVE_ROOTS,
    SCHOLARLY_REFERENCES
}

@Composable
fun DictionaryScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val fuzzyResults by viewModel.fuzzyDictionaryResults.collectAsState()
    val searchQuery by viewModel.dictionarySearchQuery.collectAsState()
    val activeCategory by viewModel.selectedCategoryFilter.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val referenceLibrary = viewModel.geezReferenceLibrary

    var viewMode by remember { mutableStateOf(DictionaryViewMode.MULTI_LANGUAGE) }

    val categories = listOf(
        "All" to "🌍 All",
        "Greetings" to "👋 Greetings",
        "Basics" to "💬 Common Phrases",
        "Food & Drink" to "☕ Food & Coffee",
        "Verbs" to "🏃 Verbs",
        "Liturgical" to "📜 Ge'ez Liturgical",
        "Education" to "📚 Education",
        "Nature" to "☀️ Nature",
        "Places" to "🏠 Places",
        "Numbers" to "🔢 Numbers"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Title Header
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp)),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(HornEmerald.copy(alpha = 0.12f), Color.Transparent)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = HornEmerald.copy(alpha = 0.2f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("📖", fontSize = 22.sp)
                                }
                            }
                            Column {
                                Text(
                                    text = "Inter-Language Lexicon",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Real-Time Multi-Language Fuzzy Search Engine",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = HornEmerald
                                )
                            }
                        }

                        Text(
                            text = "Search across English, Amharic, Ge'ez, Afaan Oromoo, Tigrinya, and Somali with typo tolerance, phonetic matching, and Semitic root discovery.",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // View Mode Segmented Tab Bar (Multi-Language, Ge'ez Roots, References)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SegmentedTab(
                        title = "Lexicon Search",
                        icon = "🔍",
                        isSelected = viewMode == DictionaryViewMode.MULTI_LANGUAGE,
                        modifier = Modifier.weight(1f)
                    ) { viewMode = DictionaryViewMode.MULTI_LANGUAGE }

                    SegmentedTab(
                        title = "Ge'ez Roots",
                        icon = "📜",
                        isSelected = viewMode == DictionaryViewMode.GEEZ_COMPARATIVE_ROOTS,
                        modifier = Modifier.weight(1f)
                    ) { viewMode = DictionaryViewMode.GEEZ_COMPARATIVE_ROOTS }

                    SegmentedTab(
                        title = "AGE Corpus",
                        icon = "🇪🇹",
                        isSelected = viewMode == DictionaryViewMode.AGE_PARALLEL_CORPUS,
                        modifier = Modifier.weight(1f)
                    ) { viewMode = DictionaryViewMode.AGE_PARALLEL_CORPUS }

                    SegmentedTab(
                        title = "Scholarly Web",
                        icon = "🏛️",
                        isSelected = viewMode == DictionaryViewMode.SCHOLARLY_REFERENCES,
                        modifier = Modifier.weight(1f)
                    ) { viewMode = DictionaryViewMode.SCHOLARLY_REFERENCES }
                }
            }
        }

        // Content depending on selected Tab
        when (viewMode) {
            DictionaryViewMode.MULTI_LANGUAGE,
            DictionaryViewMode.GEEZ_COMPARATIVE_ROOTS -> {
                // Real-Time Search Input Box with fuzzy match indicator
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setDictionaryQuery(it) },
                        placeholder = {
                            Text(
                                if (viewMode == DictionaryViewMode.GEEZ_COMPARATIVE_ROOTS)
                                    "Search Semitic root (e.g. ሰለመ, ቀተለ, ማይ, book)..."
                                else
                                    "Search in English, ሰላም, Akkam, Nabad, May...",
                                fontSize = 13.5.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Search",
                                tint = HornEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setDictionaryQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(20.dp))
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dictionary_search_input"),
                        shape = RoundedCornerShape(18.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HornEmerald,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                    )
                }

                // Category & Common Phrases Filter Chips
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(categories) { (id, label) ->
                            val isSelected = activeCategory == id
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.setCategoryFilter(id) },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HornEmerald,
                                    selectedLabelColor = Color.White
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) HornEmerald else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("category_chip_$id")
                            )
                        }
                    }
                }

                // Search Results Stats Bar
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank())
                                "Found ${fuzzyResults.size} matches for \"$searchQuery\""
                            else
                                "Showing ${fuzzyResults.size} entries (Common phrases prioritized)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (searchQuery.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = HornEmerald.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "⚡ Real-Time Fuzzy",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HornEmerald,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // Display Filtered / Fuzzy Matched Entries
                if (fuzzyResults.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("🔍", fontSize = 32.sp)
                                Text(
                                    text = "No exact or fuzzy match found",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Try typing English (water, hello), Fidel (ሰላም, ውሃ), Qubee (Akkam), Somali (Nabad), or Semitic root (ቀተለ).",
                                    fontSize = 12.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(fuzzyResults, key = { it.entry.id }) { result ->
                        FuzzyDictionaryEntryCard(
                            result = result,
                            currentLanguageId = selectedLanguage.id,
                            onSpeak = { text, phonetic, langId ->
                                viewModel.speakText(text, phonetic, langId)
                            },
                            onToggleBookmark = { viewModel.toggleBookmark(result.entry.id) }
                        )
                    }
                }
            }

            // AGE Tripartite Parallel Corpus Tab
            DictionaryViewMode.AGE_PARALLEL_CORPUS -> {
                item {
                    Text(
                        text = "🇪🇹 AGE Tripartite Parallel Corpus (Amharic-Ge'ez-English)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                items(viewModel.ageCorpusRepository.getAllSentences(), key = { it.id }) { sentence ->
                    AgeParallelSentenceCard(
                        sentence = sentence,
                        onSpeakGeez = { viewModel.speakText(sentence.geezText, phonetic = sentence.geezPhonetic, languageId = "geez") },
                        onSpeakAmharic = { viewModel.speakText(sentence.amharicText, phonetic = sentence.amharicPhonetic, languageId = "amharic") }
                    )
                }
            }

            // Scholarly References & Web Lexicons Tab
            DictionaryViewMode.SCHOLARLY_REFERENCES -> {
                item {
                    Text(
                        text = "🏛️ Premier Horn Lexicons & Web Apps",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                items(referenceLibrary, key = { it.id }) { refItem ->
                    ScholarlyReferenceCard(item = refItem) { url ->
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    }
                }
            }
        }
    }
}

@Composable
private fun FuzzyDictionaryEntryCard(
    result: FuzzySearchResult,
    currentLanguageId: String,
    onSpeak: (String, String, String) -> Unit,
    onToggleBookmark: () -> Unit
) {
    val entry = result.entry
    var isExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { isExpanded = !isExpanded }
            .testTag("dict_entry_${entry.id}"),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (result.isCommonPhrase) 3.dp else 1.5.dp,
        border = BorderStroke(
            if (result.isCommonPhrase) 1.5.dp else 1.dp,
            if (result.isCommonPhrase) HornEmerald.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Bar: English Title + Badges + Audio
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = entry.englishWord,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = entry.partOfSpeech,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (result.isCommonPhrase) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = HornEmerald.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "🌟 COMMON",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = HornEmerald,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Category pill + Expand Icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = HornGold.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = entry.category,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = HornGold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Icon(
                        if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Fuzzy Match Reason Highlight Banner (if searched)
            if (result.matchReasons.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = HornEmerald.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("🎯", fontSize = 12.sp)
                        Text(
                            text = "Match: ${result.matchReasons.joinToString(" • ")}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = HornEmerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Primary Highlight Translation (Selected Language)
            val primaryTrans = entry.translations[currentLanguageId] ?: entry.translations["amharic"]
            if (primaryTrans != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = HornEmerald.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, HornEmerald.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = primaryTrans.nativeText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = primaryTrans.phonetic,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = HornEmerald
                            )
                            if (primaryTrans.exampleSentenceNative.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "e.g. \"${primaryTrans.exampleSentenceNative}\" (${primaryTrans.exampleSentenceEnglish})",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = { onSpeak(primaryTrans.nativeText, primaryTrans.phonetic, currentLanguageId) },
                            modifier = Modifier.testTag("speak_btn_${entry.id}_$currentLanguageId")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(HornEmerald.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Listen",
                                    tint = HornEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Semitic Root Tag (if available)
            if (entry.geezRoot != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("📜", fontSize = 13.sp)
                    Text(
                        text = "Semitic Root: ${entry.geezRoot}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = HornGold
                    )
                }
            }

            // Expanded 5-Language Comparative View
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

                    Text(
                        text = "All 5 Horn Languages Translation Matrix",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // 5 Language Rows
                    TranslationRowItem(flag = "🇪🇹", name = "Amharic", trans = entry.translations["amharic"], onSpeak = { onSpeak(it.nativeText, it.phonetic, "amharic") })
                    TranslationRowItem(flag = "🇪🇷", name = "Tigrinya", trans = entry.translations["tigrinya"], onSpeak = { onSpeak(it.nativeText, it.phonetic, "tigrinya") })
                    TranslationRowItem(flag = "🌳", name = "Afaan Oromoo", trans = entry.translations["oromifa"], onSpeak = { onSpeak(it.nativeText, it.phonetic, "oromifa") })
                    TranslationRowItem(flag = "📜", name = "Ge'ez", trans = entry.translations["geez"], onSpeak = { onSpeak(it.nativeText, it.phonetic, "geez") })
                    TranslationRowItem(flag = "🇸🇴", name = "Somali", trans = entry.translations["somali"], onSpeak = { onSpeak(it.nativeText, it.phonetic, "somali") })

                    // Comparative Notes
                    if (!entry.comparativeNotes.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Comparative Linguistic Notes:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = entry.comparativeNotes,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TranslationRowItem(
    flag: String,
    name: String,
    trans: DictionaryTranslation?,
    onSpeak: (DictionaryTranslation) -> Unit
) {
    if (trans == null) return

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(flag, fontSize = 16.sp)
                Column {
                    Text(
                        text = "$name: ${trans.nativeText}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = trans.phonetic,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = { onSpeak(trans) }
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Pronounce",
                    tint = HornEmerald,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun SegmentedTab(
    title: String,
    icon: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
        shadowElevation = if (isSelected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(icon, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) HornEmerald else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScholarlyReferenceCard(
    item: GeezReferenceItem,
    onOpenUrl: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp)),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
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
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = HornEmerald.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = item.badgeLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = HornEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = item.yearOrEdition,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = item.title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = item.description,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Key features list
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                item.keyFeatures.forEach { feature ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("•", fontSize = 12.sp, color = HornEmerald)
                        Text(feature, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Button(
                onClick = { onOpenUrl(item.webUrl) },
                colors = ButtonDefaults.buttonColors(containerColor = HornEmerald),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open Online Corpus / Reference", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AgeParallelSentenceCard(
    sentence: AgeParallelSentence,
    onSpeakGeez: () -> Unit,
    onSpeakAmharic: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header: Domain Badge & Source Reference
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = HornGold.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "${sentence.domain.badgeIcon} ${sentence.domain.label}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = HornGoldDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = sentence.sourceReference,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 1. Ge'ez Sentence
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HornGold.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "📜 ግዕዝ (Ge'ez)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = HornGoldDark
                    )
                    IconButton(onClick = onSpeakGeez) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speak Ge'ez",
                            tint = HornGoldDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = sentence.geezText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (sentence.geezPhonetic.isNotBlank()) {
                    Text(
                        text = sentence.geezPhonetic,
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2. Amharic Sentence
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HornEmerald.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "🇪🇹 አማርኛ (Amharic)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = HornEmerald
                    )
                    IconButton(onClick = onSpeakAmharic) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speak Amharic",
                            tint = HornEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = sentence.amharicText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (sentence.amharicPhonetic.isNotBlank()) {
                    Text(
                        text = sentence.amharicPhonetic,
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 3. English Translation
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "🇬🇧 English Translation",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = sentence.englishText,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // 4. Linguistic Notes
            val notes = sentence.linguisticNotes
            if (!notes.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("💡", fontSize = 12.sp)
                        Text(
                            text = notes,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

