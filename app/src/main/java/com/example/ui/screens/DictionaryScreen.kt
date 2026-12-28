package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.example.course.GrammarBank
import com.example.data.models.HornLanguage
import com.example.dictionary.Headword
import com.example.dictionary.WordBook
import com.example.i18n.AppStrings
import com.example.i18n.LocalStrings

/** Thousands of words, most common first. The language being learned leads and the learner's own language explains. */
@Composable
fun DictionaryScreen(
    book: WordBook?, found: List<Headword>?, query: String, saved: Set<String>, target: HornLanguage, native: HornLanguage,
    onQuery: (String) -> Unit, onBookmark: (String) -> Unit, onForms: (String) -> Unit, onSpeak: (String, String, String?) -> Unit
) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    var savedOnly by rememberSaveable { mutableStateOf(false) }
    val list = rememberLazyListState()
    LaunchedEffect(query, savedOnly) { list.scrollToItem(0) }
    // A meaning in the learner's own language comes first. Where there is none, English stands in.
    val shown = remember(found, savedOnly, saved, target, native) {
        found?.filter { (!savedOnly || it.id in saved) && it.word(target.id) != null }?.let { all ->
            if (query.isEmpty() && !savedOnly) all.filter { it.word(native.id) != null } else all
        }
    }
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
        if (book == null || shown == null) return@Column Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        if (shown.isEmpty()) Text(s.noResults, Modifier.fillMaxWidth().padding(32.dp), c.onSurfaceVariant, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
        LazyColumn(Modifier.testTag("dictionary_list"), list, PaddingValues(16.dp, 4.dp, 16.dp, 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(shown, key = { it.id }) { h ->
                EntryCard(h, book, target, native, h.id in saved, { onBookmark(h.id) }, onForms, onSpeak)
            }
        }
    }
}

private fun AppStrings.partOfSpeech(id: String): String? =
    when (id) { "noun" -> noun; "verb" -> verb; "adjective" -> adjective; "adverb" -> adverb; "pronoun" -> pronoun; else -> null }

@Composable
private fun EntryCard(
    h: Headword, book: WordBook, target: HornLanguage, native: HornLanguage, saved: Boolean,
    onBookmark: () -> Unit, onForms: (String) -> Unit, onSpeak: (String, String, String?) -> Unit
) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    var open by rememberSaveable(h.id) { mutableStateOf(false) }
    val word = h.word(target.id) ?: return
    fun all(l: HornLanguage) = if (l == HornLanguage.ENGLISH) h.id else h.senses[l.id]?.joinToString(", ") { it.text }
    Surface(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { open = !open }.testTag("entry_${h.id}"), color = c.surface) {
        Column(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 12.dp, end = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(word, style = MaterialTheme.typography.titleLarge)
                    Text(all(native) ?: h.id, color = c.primary, style = MaterialTheme.typography.bodyLarge)
                }
                IconButton({ onSpeak(word, target.id, h.conceptId) }) { Icon(Icons.AutoMirrored.Filled.VolumeUp, s.listen, tint = c.primary) }
                IconToggleButton(saved, { onBookmark() }, Modifier.testTag("bookmark_${h.id}")) {
                    Icon(if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, s.save)
                }
            }
            if (open) Column(Modifier.padding(top = 8.dp, end = 12.dp), Arrangement.spacedBy(8.dp)) {
                val line = listOfNotNull(if (Fidel.isEthiopic(word)) Fidel.reading(word, target.id) else null, s.partOfSpeech(h.partOfSpeech))
                if (line.isNotEmpty()) Text(line.joinToString(" · "), color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                h.senses[target.id]?.drop(1)?.takeIf { it.isNotEmpty() }?.let { more ->
                    Text(more.joinToString(", ") { it.text }, style = MaterialTheme.typography.titleMedium)
                }
                if (h.senses[target.id]?.first()?.confirmed == false) Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, Modifier.size(18.dp), c.secondary)
                    Spacer(Modifier.width(8.dp))
                    Text(s.unconfirmed, color = c.secondary, style = MaterialTheme.typography.bodySmall)
                }
                val examples = remember(h.id, target, native) { book.examples(h, target.id, native.id) }
                if (examples.isNotEmpty()) {
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    Text(s.examples, style = MaterialTheme.typography.titleSmall)
                    examples.forEach { (theirs, mine) ->
                        Column(Modifier.fillMaxWidth().clickable(onClickLabel = s.listen) { onSpeak(theirs, target.id, null) }) {
                            Text(theirs, style = MaterialTheme.typography.bodyLarge)
                            Text(mine, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                val rest = HornLanguage.entries.filter { it != target && it != native }.mapNotNull { l -> all(l)?.let { l to it } }
                if (rest.isNotEmpty()) {
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    rest.forEach { (l, text) ->
                        Row {
                            Text(l.nativeName, Modifier.width(120.dp), color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                            Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                if (GrammarBank.shared.rows("${h.id}.pres", target.id, native.id).isNotEmpty() || GrammarBank.shared.rows("${h.id}.now", target.id, native.id).isNotEmpty())
                    FilledTonalButton({ onForms(h.id) }, Modifier.testTag("forms_${h.id}")) { Text(s.allForms) }
            }
        }
    }
}
