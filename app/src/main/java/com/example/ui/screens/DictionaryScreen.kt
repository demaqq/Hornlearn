package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.course.Fidel
import com.example.data.models.DictionaryEntry
import com.example.data.models.HornLanguage
import com.example.i18n.LocalStrings
import com.example.util.FuzzySearchResult

/** Every word in every language. Shown target first, with the meaning in the learner's own language. */
@Composable
fun DictionaryScreen(
    results: List<FuzzySearchResult>, query: String, target: HornLanguage, native: HornLanguage,
    onQuery: (String) -> Unit, onBookmark: (String) -> Unit, onSpeak: (DictionaryEntry, String, String) -> Unit
) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    var savedOnly by rememberSaveable { mutableStateOf(false) }
    val shown = results.map { it.entry }.filter { (!savedOnly || it.isBookmarked) && it.word(target.id) != null }
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            query, onQuery, Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("dictionary_search"), placeholder = { Text(s.search) }, singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, null) }, shape = RoundedCornerShape(16.dp),
            trailingIcon = { if (query.isNotEmpty()) IconButton({ onQuery("") }) { Icon(Icons.Default.Close, s.clear) } }
        )
        Row(Modifier.padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp)) {
            FilterChip(!savedOnly, { savedOnly = false }, { Text(s.all) })
            FilterChip(savedOnly, { savedOnly = true }, { Text(s.saved) })
        }
        if (shown.isEmpty()) Text(s.noResults, Modifier.fillMaxWidth().padding(32.dp), c.onSurfaceVariant, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
        LazyColumn(contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(shown, key = { it.id }) { EntryCard(it, target, native, { onBookmark(it.id) }) { text, language -> onSpeak(it, text, language) } }
        }
    }
}

private fun DictionaryEntry.word(languageId: String): String? =
    if (languageId == "english") englishWord else translations[languageId]?.nativeText?.takeIf { it.isNotBlank() }

@Composable
private fun EntryCard(e: DictionaryEntry, target: HornLanguage, native: HornLanguage, onBookmark: () -> Unit, onSpeak: (String, String) -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    var open by rememberSaveable(e.id) { mutableStateOf(false) }
    val word = e.word(target.id)!!
    Surface(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { open = !open }.testTag("entry_${e.id}"), color = c.surface) {
        Column(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 12.dp, end = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(word, style = MaterialTheme.typography.titleLarge)
                    Text(e.word(native.id) ?: e.englishWord, color = c.primary, style = MaterialTheme.typography.bodyLarge)
                }
                IconButton({ onSpeak(word, target.id) }) { Icon(Icons.AutoMirrored.Filled.VolumeUp, s.listen, tint = c.primary) }
                IconToggleButton(e.isBookmarked, { onBookmark() }, Modifier.testTag("bookmark_${e.id}")) {
                    Icon(if (e.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, s.save)
                }
            }
            if (open) Column(Modifier.padding(top = 8.dp, end = 12.dp), Arrangement.spacedBy(6.dp)) {
                if (Fidel.isEthiopic(word)) Text(Fidel.romanize(word), color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                e.translations[target.id]?.exampleSentenceNative?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                HornLanguage.entries.filter { it != target && it != native }.forEach { l ->
                    e.word(l.id)?.let { text ->
                        Row {
                            Text(l.nativeName, Modifier.width(120.dp), color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                            Text(text, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}
