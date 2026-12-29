package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.course.Fidel
import com.example.course.GeezGuide
import com.example.course.GrammarBank
import com.example.course.GrammarNotes
import com.example.course.Spoken
import com.example.data.models.HornLanguage
import com.example.i18n.LocalStrings
import com.example.ui.components.BackBar

/** The grammar of the whole course in one place: each unit's note and tables, or one verb in every tense. */
@Composable
fun GrammarScreen(target: HornLanguage, native: HornLanguage, verb: String?, onSpeak: (Spoken) -> Unit, onPractise: (String) -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    val bank = GrammarBank.shared
    Column(Modifier.fillMaxSize()) {
        BackBar(s.grammar, onBack)
        if (verb != null) {
            val tables = remember(verb, target, native) { bank.tables.keys.filter { it.substringBefore('.') == verb }.map { it to bank.rows(it, target.id, native.id) }.filter { it.second.isNotEmpty() } }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items(tables, key = { it.first }) { (id, rows) -> FormTableCard(bank.tables.getValue(id).emoji, rows, target.id, onSpeak) }
            }
            return@Column
        }
        val units = remember(target, native) { bank.unitsFor(target.id, native.id) }
        LazyColumn(Modifier.testTag("grammar_list"), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(units, key = { it.id }) { u ->
                var open by rememberSaveable(u.id) { mutableStateOf(false) }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { open = !open }.testTag("grammar_${u.id}"), color = if (open) c.primaryContainer else c.surface) {
                        Row(Modifier.padding(16.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                            Text(u.emoji, style = MaterialTheme.typography.headlineSmall)
                            Text(u.title[native.id] ?: u.title.getValue(if (native.id == "geez") "amharic" else "english"), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                            Icon(if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null)
                        }
                    }
                    if (open) {
                        GrammarNotes.forUnit(target.id, u.id, native.id)?.let { Text(it, Modifier.padding(horizontal = 4.dp), style = MaterialTheme.typography.bodyLarge) }
                        u.tables.forEach { t -> FormTableCard(bank.tables.getValue(t).emoji, bank.rows(t, target.id, native.id), target.id, onSpeak) }
                        Button({ onPractise("${target.id}_g_${u.id}_0") }, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) { Text(s.practice) }
                    }
                }
            }
            if (target == HornLanguage.GEEZ) items(GeezGuide.chapters, key = { "guide_${it.id}" }) { ch ->
                var open by rememberSaveable("guide_${ch.id}") { mutableStateOf(false) }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { open = !open }.testTag("guide_${ch.id}"), color = if (open) c.secondaryContainer else c.surface) {
                        Row(Modifier.padding(16.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                            Text(ch.emoji, style = MaterialTheme.typography.headlineSmall)
                            Text(if (native == HornLanguage.AMHARIC) ch.titleAmharic else ch.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                            Icon(if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null)
                        }
                    }
                    if (open) {
                        Text(if (native == HornLanguage.AMHARIC) ch.textAmharic else ch.text, Modifier.padding(horizontal = 4.dp), style = MaterialTheme.typography.bodyLarge)
                        ch.examples.forEach { e ->
                            Surface(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClickLabel = s.listen) { onSpeak(Spoken(e.geez, target.id)) }, color = c.surface) {
                                Column(Modifier.padding(14.dp)) {
                                    Text(e.geez, color = c.primary, style = MaterialTheme.typography.titleLarge)
                                    Text(Fidel.reading(e.geez, target.id), color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                                    Text(e.meaning(native.id), style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
