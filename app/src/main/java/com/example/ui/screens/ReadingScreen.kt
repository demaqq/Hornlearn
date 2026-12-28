package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.course.Story
import com.example.data.models.HornLanguage
import com.example.i18n.LocalStrings
import com.example.ui.components.BackBar

/** Read first, look up second: each line keeps its meaning hidden until the learner taps it. */
@Composable
fun ReadingScreen(stories: List<Story>, target: HornLanguage, native: HornLanguage, onSpeak: (String) -> Unit, onFinished: () -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    var finished by rememberSaveable { mutableStateOf(emptyList<String>()) }
    val readable = remember(stories, target, native) { stories.filter { it.has(target.id) && it.has(native.id) } }
    val story = stories.firstOrNull { it.id == openId }
    BackHandler(story != null) { openId = null }
    Column(Modifier.fillMaxSize()) {
        BackBar(s.reading) { if (story != null) openId = null else onBack() }
        if (story == null) LazyColumn(Modifier.testTag("story_list"), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(readable, key = { it.id }) { st ->
                Surface(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { openId = st.id }.testTag("story_${st.id}"), color = c.surface) {
                    Row(Modifier.padding(16.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                        Text(st.emoji, style = MaterialTheme.typography.headlineMedium)
                        Column {
                            Text(st.title(target.id), style = MaterialTheme.typography.titleMedium)
                            Text(st.title(native.id), color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        } else LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            item { Text("${story.emoji}  ${s.tapMeaning}", Modifier.padding(bottom = 8.dp), c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium) }
            itemsIndexed(story.lines) { i, line ->
                var shown by rememberSaveable(story.id, i) { mutableStateOf(false) }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { shown = !shown }.testTag("line_$i").padding(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(line[target.id].orEmpty(), style = MaterialTheme.typography.titleMedium.copy(lineHeight = MaterialTheme.typography.titleMedium.fontSize * 1.6f))
                        if (shown) Text(line[native.id].orEmpty(), Modifier.padding(top = 4.dp), c.primary, style = MaterialTheme.typography.bodyLarge)
                    }
                    IconButton({ onSpeak(line[target.id].orEmpty()) }) { Icon(Icons.AutoMirrored.Filled.VolumeUp, s.listen, tint = c.primary) }
                }
            }
            item {
                Button({ if (story.id !in finished) { finished = finished + story.id; onFinished() }; openId = null }, Modifier.fillMaxWidth().padding(top = 12.dp).height(52.dp).testTag("story_done"), shape = RoundedCornerShape(16.dp)) { Text(s.done) }
            }
        }
    }
}
