package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.course.WordBank
import com.example.data.models.HornLanguage
import com.example.i18n.LocalStrings
import com.example.ui.components.BackBar
import com.example.util.TextToSpeechHelper
import com.example.util.VoiceRecorder
import com.example.util.shareZip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Lets a fluent speaker record the whole course on a phone, one phrase at a time, and send it as a zip.
 * Recordings play in lessons straight away on this phone. tools/add_voices.sh bundles them for everyone.
 */
@Composable
fun StudioScreen(language: HornLanguage, native: HornLanguage, onBack: () -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val speech = remember { TextToSpeechHelper.get(context) }
    val recorder = remember { VoiceRecorder(context.applicationContext) }
    val phrases = remember(language) {
        // Look-alike pairs come first. A couple of dozen clips switch on "Which one did you hear?" for the whole course.
        com.example.course.SoundBank.shared.pairs.filter { it.languageId == language.id }.flatMap { it.sides }.map { side ->
            com.example.course.Concept(side.id, "👂🏾", side.meaning + (language.id to if (side.exact) "${side.text}\n${side.sound}" else side.text))
        } + WordBank.concepts.values.filter { it.inLanguage(language.id) != null && WordBank.taughtIn(language.id, it.id) }
    }
    var version by remember { mutableIntStateOf(0) }
    val done = remember(language, version) { phrases.map { speech.clips.hasOwn(language.id, it.id) } }
    var index by remember(language) { mutableIntStateOf(done.indexOf(false).coerceAtLeast(0)) }
    var recording by remember { mutableStateOf(false) }
    var denied by remember { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { recorder.stop() } }

    fun finish() { recording = false; if (recorder.stop()) version++ }
    val toggle = rememberMicAction({ denied = true }) {
        if (recording) finish() else {
            denied = false
            speech.stop()
            recording = recorder.start(speech.clips.file(language.id, phrases[index].id))
        }
    }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            withContext(Dispatchers.IO) { runCatching { context.contentResolver.openInputStream(uri)?.use(speech.clips::import) } }
            version++
        }
    }

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        BackBar(s.studio, onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp), Arrangement.spacedBy(18.dp), Alignment.CenterHorizontally) {
            val count = done.count { it }
            Text("${language.nativeName}: ${s.recorded.format(count, phrases.size)}", style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator({ count.toFloat() / phrases.size.coerceAtLeast(1) }, Modifier.fillMaxWidth())
            val phrase = phrases[index]
            Surface(shape = RoundedCornerShape(24.dp), color = c.surface) {
                Column(Modifier.fillMaxWidth().heightIn(min = 220.dp).padding(24.dp), Arrangement.spacedBy(12.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
                    Text(phrase.emoji, style = MaterialTheme.typography.displaySmall)
                    Text(phrase.inLanguage(language.id)!!, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineLarge)
                    Text(phrase.inLanguage(native.id) ?: phrase.inLanguage("english")!!, color = c.onSurfaceVariant, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
                    if (done[index]) Icon(Icons.Default.CheckCircle, s.done, tint = c.primary)
                }
            }
            if (denied) Text(s.micNeeded, color = c.error)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton({ index-- }, enabled = index > 0 && !recording) { Icon(Icons.AutoMirrored.Filled.NavigateBefore, s.previous, Modifier.size(36.dp)) }
                RoundAction(if (recording) Icons.Default.Stop else Icons.Default.Mic, if (recording) s.stop else s.record, true, recording, "studio_record", toggle)
                RoundAction(Icons.Default.PlayArrow, s.yours, done[index] && !recording) { speech.playFile(speech.clips.file(language.id, phrase.id)) }
                IconButton({ index++ }, Modifier.testTag("studio_next"), enabled = index < phrases.lastIndex && !recording) { Icon(Icons.AutoMirrored.Filled.NavigateNext, s.nextOne, Modifier.size(36.dp)) }
            }
            OutlinedButton({
                scope.launch {
                    val zip = withContext(Dispatchers.IO) {
                        File(context.cacheDir, "shared/hornlearn-voices-${language.id}.zip").apply { parentFile!!.mkdirs(); outputStream().use { speech.clips.export(language.id, it) } }
                    }
                    shareZip(context, zip)
                }
            }, Modifier.fillMaxWidth().height(50.dp), enabled = count > 0 && !recording) { Text(s.shareClips) }
            TextButton({ pick.launch(arrayOf("application/zip", "application/octet-stream")) }, enabled = !recording) { Text(s.addClips) }
        }
    }
}
