package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.course.*
import com.example.data.models.HornLanguage
import com.example.data.repository.ProgressRepository
import com.example.i18n.LocalStrings
import com.example.ui.components.WovenBand
import com.example.ui.components.WovenProgress
import com.example.ui.theme.HornGold
import com.example.ui.viewmodel.LessonSummary
import com.example.ui.viewmodel.LessonUiState
import com.example.util.VoiceQuality

@Composable
fun LessonScreen(state: LessonUiState, voiceOf: (Spoken) -> VoiceQuality, onSpeak: (Spoken) -> Unit, onAnswer: (Boolean) -> Unit, onNext: () -> Unit, onClose: () -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    var confirmLeave by remember { mutableStateOf(false) }
    val started = (state.step > 1 || state.wasCorrect != null) && state.summary == null
    val leave = { if (started) confirmLeave = true else onClose() }
    BackHandler { leave() }

    if (confirmLeave) AlertDialog(
        { confirmLeave = false }, { TextButton({ confirmLeave = false }) { Text(s.stay) } },
        dismissButton = { TextButton(onClose) { Text(s.leave, color = c.error) } },
        title = { Text(s.leaveTitle) }, text = { Text(s.leaveBody) }
    )
    state.summary?.let { return Summary(it, onClose) }
    if (state.loading) return Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
    val exercise = state.exercise ?: return Column(Modifier.fillMaxSize().padding(32.dp), Arrangement.Center, Alignment.CenterHorizontally) {
        Text(s.nothingDue, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(20.dp))
        BigButton(s.done, onClose)
    }

    // Selection state belongs to one exercise and is discarded with it.
    key(state.step) {
        var picked by remember { mutableStateOf<String?>(null) }
        val placed = remember { mutableStateListOf<Int>() }
        val strokes = remember { mutableStateListOf<List<androidx.compose.ui.geometry.Offset>>() }
        val context = LocalContext.current
        val haptics = LocalHapticFeedback.current
        fun submit(right: Boolean) {
            if (!right) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onAnswer(right)
        }
        Column(Modifier.fillMaxSize().background(c.background).statusBarsPadding()) {
            Row(Modifier.padding(start = 4.dp, end = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(leave, Modifier.testTag("close_lesson")) { Icon(Icons.Default.Close, s.leave) }
                WovenProgress(state.progress, Modifier.weight(1f))
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                when (exercise) {
                    is Exercise.Intro -> IntroCard(exercise, voiceOf(exercise.word), onSpeak)
                    is Exercise.Choose -> ChooseBody(exercise, picked, state.wasCorrect, (exercise.audio ?: exercise.shown)?.let(voiceOf) ?: VoiceQuality.NONE, onSpeak) { picked = it }
                    is Exercise.Match -> MatchBody(exercise, state.wasCorrect != null) { mistakes -> submit(mistakes <= 1) }
                    is Exercise.Arrange -> ArrangeBody(exercise, placed, state.wasCorrect)
                    is Exercise.Tip -> TipCard(exercise)
                    is Exercise.Table -> FormTableCard(exercise.emoji, exercise.rows, exercise.languageId, onSpeak, exercise.title)
                    is Exercise.Contrast -> ContrastCard(exercise, voiceOf, onSpeak)
                    is Exercise.Speak -> SpeakBody(exercise, onSpeak)
                    is Exercise.Trace -> TraceBody(exercise, strokes, state.wasCorrect != null)
                }
            }
            val ready = when (exercise) {
                is Exercise.Choose -> picked != null
                is Exercise.Arrange -> placed.isNotEmpty()
                is Exercise.Trace -> strokes.isNotEmpty()
                else -> true
            }
            Footer(exercise, state.wasCorrect, ready, onNext) {
                submit(when (exercise) {
                    is Exercise.Choose -> picked == exercise.answer
                    is Exercise.Arrange -> exercise.isCorrect(placed.map { exercise.tiles[it] })
                    is Exercise.Trace -> scoreTrace(context, exercise.letter.text, strokes).passed
                    else -> true
                })
            }
        }
    }
}

@Composable
private fun Footer(e: Exercise, wasCorrect: Boolean?, ready: Boolean, onNext: () -> Unit, onCheck: () -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    val context = LocalContext.current
    Surface(color = when (wasCorrect) { null -> c.background; true -> c.primaryContainer; false -> c.errorContainer }) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(20.dp, 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (wasCorrect != null) {
                val ink = if (wasCorrect) c.onPrimaryContainer else c.onErrorContainer
                Row(Modifier.semantics { liveRegion = LiveRegionMode.Polite }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (wasCorrect) Icons.Default.CheckCircle else Icons.Default.Info, null, tint = ink)
                    Spacer(Modifier.width(8.dp))
                    Text(if (wasCorrect) s.correct else s.notQuite, Modifier.weight(1f), color = ink, style = MaterialTheme.typography.titleLarge)
                    IconButton({ report(context, e) }) { Icon(Icons.Default.OutlinedFlag, s.report, tint = ink) }
                }
                val answer = when (e) { is Exercise.Choose -> e.answer; is Exercise.Arrange -> e.answerText; else -> null }
                if (!wasCorrect && answer != null) Text("${s.answerIs}: $answer", color = ink, style = MaterialTheme.typography.titleMedium)
                (e as? Exercise.Choose)?.note?.let { Text(it, color = ink, style = MaterialTheme.typography.bodyMedium) }
                if (!wasCorrect) Text(s.comesBack, color = ink, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                BigButton(s.next, onNext, danger = !wasCorrect)
            } else if (!e.graded) BigButton(s.next, onNext)
            else if (e !is Exercise.Match) BigButton(s.check, onCheck, enabled = ready)
        }
    }
}

@Composable
private fun BigButton(text: String, onClick: () -> Unit, enabled: Boolean = true, danger: Boolean = false) {
    val c = MaterialTheme.colorScheme
    Button(
        onClick, Modifier.fillMaxWidth().height(54.dp).testTag("primary_action"), enabled, RoundedCornerShape(16.dp),
        ButtonDefaults.buttonColors(if (danger) c.error else c.primary, if (danger) c.onError else c.onPrimary)
    ) { Text(text, style = MaterialTheme.typography.titleMedium) }
}

@Composable
private fun SpeakButton(spoken: Spoken, voice: VoiceQuality, large: Boolean = false, onSpeak: (Spoken) -> Unit) {
    val c = MaterialTheme.colorScheme
    val usable = voice != VoiceQuality.NONE
    Box(
        Modifier.size(if (large) 96.dp else 52.dp).clip(CircleShape).background(if (usable) c.primary else c.surfaceVariant)
            .clickable(usable) { onSpeak(spoken) }, Alignment.Center
    ) {
        Icon(
            Icons.AutoMirrored.Filled.VolumeUp, LocalStrings.current.play, Modifier.size(if (large) 44.dp else 26.dp),
            if (usable) c.onPrimary else c.onSurfaceVariant
        )
    }
}

@Composable
private fun IntroCard(e: Exercise.Intro, voice: VoiceQuality, onSpeak: (Spoken) -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    Text(s.newWord, color = c.secondary, style = MaterialTheme.typography.titleMedium)
    Surface(shape = RoundedCornerShape(24.dp), color = c.surface) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(Modifier.padding(24.dp), Arrangement.spacedBy(10.dp), Alignment.CenterHorizontally) {
                Text(e.emoji, style = MaterialTheme.typography.displayLarge)
                Text(e.word.text, textAlign = TextAlign.Center, style = MaterialTheme.typography.displaySmall)
                if (e.word.sound.isNotEmpty()) Text(e.word.sound, color = c.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
                e.withThe?.let { Text("→  $it", color = c.onSurfaceVariant, style = MaterialTheme.typography.titleMedium) }
                Text(e.meaning, textAlign = TextAlign.Center, color = c.primary, style = MaterialTheme.typography.headlineSmall)
                SpeakButton(e.word, voice, onSpeak = onSpeak)
                e.alike?.let { Text("${s.looksLike}: $it", color = c.secondary, style = MaterialTheme.typography.labelLarge) }
                if (e.sameAsNative) Text(s.sameWord, color = c.secondary, style = MaterialTheme.typography.labelLarge)
            }
            WovenBand(c.primary.copy(alpha = .5f), Modifier.padding(bottom = 10.dp))
        }
    }
    val note = when (voice) { VoiceQuality.NATIVE -> null; VoiceQuality.APPROXIMATE -> s.approxVoice; VoiceQuality.NONE -> s.noVoice }
    if (note != null) Text(note, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    val context = LocalContext.current
    // The message sends people to a setting that is hard to find, so this opens it.
    if (voice == VoiceQuality.NONE) TextButton({ runCatching { context.startActivity(android.content.Intent("com.android.settings.TTS_SETTINGS")) } }) { Text(s.voiceSettings) }
    if (e.relatives.isNotEmpty()) Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(s.relatives, style = MaterialTheme.typography.titleSmall)
        e.relatives.forEach { (id, text) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                val language = HornLanguage.entries.first { it.id == id }
                Text(language.nativeName, Modifier.width(120.dp), color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                Text(text, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

/** Two look-alikes, one above the other, each with its own reading, meaning and voice. */
@Composable
private fun ContrastCard(e: Exercise.Contrast, voiceOf: (Spoken) -> VoiceQuality, onSpeak: (Spoken) -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    Text(s.soundPairs, color = c.secondary, style = MaterialTheme.typography.titleMedium)
    Surface(shape = RoundedCornerShape(24.dp), color = c.surface) {
        Column(Modifier.fillMaxWidth().testTag("contrast")) {
            e.sides.forEachIndexed { i, (word, meaning) ->
                if (i > 0) WovenBand(c.primary.copy(alpha = .5f))
                Row(Modifier.fillMaxWidth().padding(24.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
                        Text(word.text, style = MaterialTheme.typography.displaySmall)
                        if (word.sound.isNotEmpty()) Text(word.sound, color = c.primary, style = MaterialTheme.typography.headlineSmall)
                        Text(meaning, color = c.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
                    }
                    SpeakButton(word, voiceOf(word), onSpeak = onSpeak)
                }
            }
        }
    }
    val worst = e.sides.maxOf { voiceOf(it.first) }
    if (worst != VoiceQuality.NATIVE) Text(when { e.sides.any { it.first.exact } -> s.noRecording; worst == VoiceQuality.NONE -> s.noVoice; else -> s.approxVoice }, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun ChooseBody(e: Exercise.Choose, picked: String?, wasCorrect: Boolean?, voice: VoiceQuality, onSpeak: (Spoken) -> Unit, onPick: (String) -> Unit) {
    val c = MaterialTheme.colorScheme
    Text(e.prompt, style = MaterialTheme.typography.headlineSmall)
    if (e.kind == ChooseKind.LISTEN || e.kind == ChooseKind.HEAR) Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), Alignment.Center) {
        SpeakButton(e.audio!!, voice, large = true, onSpeak)
    } else if (e.shown != null) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        if (e.kind == ChooseKind.MEANING || e.kind == ChooseKind.QUESTION) SpeakButton(e.shown, voice, onSpeak = onSpeak)
        else if (e.emoji != null) Text(e.emoji, style = MaterialTheme.typography.displaySmall)
        Column {
            Text(e.shown.text, style = if (e.shown.text.length > 14) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.displaySmall)
            // For letters the sound is the answer, so it stays hidden.
            e.meaning?.let { Text(it, color = c.primary, style = MaterialTheme.typography.titleMedium) }
            if (e.kind != ChooseKind.SOUND && e.kind != ChooseKind.FORM && e.shown.sound.isNotEmpty())
                Text(e.shown.sound, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        e.options.forEachIndexed { i, option ->
            val right = wasCorrect != null && option == e.answer
            val wrong = wasCorrect == false && option == picked
            val on = option == picked
            val edge by animateColorAsState(when { right -> c.primary; wrong -> c.error; on -> c.primary; else -> c.outline }, label = "edge")
            Surface(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).testTag("option_$i")
                    .selectable(on, wasCorrect == null, Role.RadioButton) { onPick(option) },
                RoundedCornerShape(16.dp), when { right -> c.primaryContainer; wrong -> c.errorContainer; on -> c.primaryContainer; else -> c.surface },
                border = BorderStroke(if (on || right) 2.dp else 1.dp, edge)
            ) {
                Row(Modifier.heightIn(min = 58.dp).padding(18.dp, 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(option, Modifier.weight(1f), style = if (e.kind == ChooseKind.LETTER) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium)
                    if (right) Icon(Icons.Default.Check, null, tint = c.primary)
                    if (wrong) Icon(Icons.Default.Close, null, tint = c.error)
                }
            }
        }
    }
}

@Composable
private fun MatchBody(e: Exercise.Match, finished: Boolean, onFinished: (Int) -> Unit) {
    val c = MaterialTheme.colorScheme
    val left = remember { e.pairs.shuffled() }
    val right = remember { e.pairs.shuffled() }
    val solved = remember { mutableStateListOf<String>() }
    var a by remember { mutableStateOf<String?>(null) }
    var b by remember { mutableStateOf<String?>(null) }
    var miss by remember { mutableStateOf<Pair<String, String>?>(null) }
    var mistakes by remember { mutableIntStateOf(0) }
    fun evaluate() {
        val x = a ?: return
        val y = b ?: return
        if (e.pairs.any { it.second == x && it.third == y }) {
            solved += x; miss = null
            if (solved.size == e.pairs.size) onFinished(mistakes)
        } else { miss = x to y; mistakes++ }
        a = null; b = null
    }
    Text(LocalStrings.current.match, style = MaterialTheme.typography.headlineSmall)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(true, false).forEach { isLeft ->
            Column(Modifier.weight(1f), Arrangement.spacedBy(10.dp)) {
                (if (isLeft) left else right).forEach { pair ->
                    val text = if (isLeft) pair.second else pair.third
                    val done = pair.second in solved
                    val on = text == if (isLeft) a else b
                    val wrong = miss?.let { text == if (isLeft) it.first else it.second } == true
                    Surface(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).testTag(if (isLeft) "left_${pair.second}" else "right_${pair.second}")
                            .selectable(on, !done && !finished, Role.Button) { miss = null; if (isLeft) a = text else b = text; evaluate() },
                        RoundedCornerShape(16.dp), when { done -> c.surfaceVariant; wrong -> c.errorContainer; on -> c.primaryContainer; else -> c.surface },
                        border = BorderStroke(if (on) 2.dp else 1.dp, when { wrong -> c.error; on -> c.primary; else -> c.outline })
                    ) {
                        Box(Modifier.heightIn(min = 62.dp).padding(8.dp), Alignment.Center) {
                            Text(text, textAlign = TextAlign.Center, color = if (done) c.onSurfaceVariant.copy(alpha = .6f) else c.onSurface, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArrangeBody(e: Exercise.Arrange, placed: MutableList<Int>, wasCorrect: Boolean?) {
    val c = MaterialTheme.colorScheme
    val (instruction, meaning) = e.prompt.split('|', limit = 2).let { it[0] to it.getOrNull(1) }
    Text(instruction, style = MaterialTheme.typography.headlineSmall)
    if (meaning != null) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        e.emoji?.let { Text(it, style = MaterialTheme.typography.displaySmall) }
        Text(meaning, style = MaterialTheme.typography.titleLarge)
    }
    val ink = when (wasCorrect) { null -> c.outline; true -> c.primary; false -> c.error }
    Surface(Modifier.fillMaxWidth(), RoundedCornerShape(18.dp), c.surface, border = BorderStroke(2.dp, ink)) {
        FlowRow(Modifier.heightIn(min = 76.dp).padding(10.dp).testTag("answer_area"), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
            placed.toList().forEach { i -> Tile(e.tiles[i], true, wasCorrect == null, "placed_$i") { placed.remove(i) } }
        }
    }
    FlowRow(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), Arrangement.spacedBy(10.dp)) {
        e.tiles.forEachIndexed { i, t -> Tile(t, i !in placed, i !in placed && wasCorrect == null, "tile_$i") { placed.add(i) } }
    }
}

@Composable
private fun Tile(text: String, visible: Boolean, enabled: Boolean, tag: String, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(
        Modifier.clip(RoundedCornerShape(12.dp)).clickable(enabled, onClick = onClick).testTag(tag), RoundedCornerShape(12.dp),
        if (visible) c.surfaceVariant else c.outline.copy(alpha = .35f), border = BorderStroke(1.dp, c.outline)
    ) {
        Box(Modifier.defaultMinSize(50.dp, 50.dp).padding(horizontal = 14.dp), Alignment.Center) {
            Text(text, color = if (visible) c.onSurface else c.onSurface.copy(alpha = 0f), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun Summary(r: LessonSummary, onClose: () -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().background(c.background).systemBarsPadding().padding(24.dp), Arrangement.SpaceBetween, Alignment.CenterHorizontally) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), Arrangement.spacedBy(18.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
            WovenBand(c.primary)
            Row {
                val stars = ProgressRepository.stars(r.accuracy)
                repeat(3) { Icon(Icons.Default.Star, null, Modifier.size(56.dp), if (it < stars) HornGold else c.outline) }
            }
            Text(if (r.accuracy == 100) s.perfect else s.lessonDone, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineMedium)
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.surface).padding(horizontal = 20.dp, vertical = 8.dp)) {
                Fact(s.accuracy, "${r.accuracy}%")
                Fact("XP", "+${r.reward.xp}")
                Fact(s.streak, "${r.reward.streak}")
                Fact(s.minutes.replaceFirstChar { it.uppercase() }, "%d:%02d".format(r.seconds / 60, r.seconds % 60))
            }
            WovenBand(c.primary)
        }
        BigButton(s.done, onClose)
    }
}

@Composable
private fun Fact(label: String, value: String) = Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
    Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
    Text(value, style = MaterialTheme.typography.titleLarge)
}

/** Lets a learner pass a mistake on by any app they like. Native speakers are the best reviewers there are. */
private fun report(context: Context, e: Exercise) {
    val text = "HornLearn: ${e.conceptId ?: "question"}\n" + when (e) {
        is Exercise.Choose -> "${e.prompt} ${e.shown?.text.orEmpty()}\n${e.options.joinToString(" / ")}\n= ${e.answer}"
        is Exercise.Arrange -> "${e.prompt.replace('|', ' ')}\n= ${e.answerText}"
        is Exercise.Match -> e.pairs.joinToString("\n") { "${it.second} = ${it.third}" }
        is Exercise.Intro -> "${e.word.text} = ${e.meaning}"
        is Exercise.Speak -> "${e.word.text} = ${e.meaning}"
        is Exercise.Trace -> "${e.letter.text} = ${e.sound}"
        is Exercise.Tip -> e.text
        is Exercise.Contrast -> e.sides.joinToString("\n") { (w, m) -> "${w.text} ${w.sound} = $m" }
        is Exercise.Table -> e.rows.joinToString("\n") { "${it.full} = ${it.meaning}" }
    }
    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), null))
}
