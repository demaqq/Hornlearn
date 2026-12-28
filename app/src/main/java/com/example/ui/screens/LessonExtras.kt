package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Paint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.course.Exercise
import com.example.course.FormRow
import com.example.course.Spoken
import com.example.course.Tracing
import com.example.i18n.LocalStrings
import com.example.util.TextToSpeechHelper
import com.example.util.VoiceRecorder
import java.io.File

@Composable
fun TipCard(e: Exercise.Tip) {
    val c = MaterialTheme.colorScheme
    Text(LocalStrings.current.tip, color = c.secondary, style = MaterialTheme.typography.titleMedium)
    Surface(shape = RoundedCornerShape(24.dp), color = c.secondaryContainer) {
        Column(Modifier.fillMaxWidth().padding(24.dp), Arrangement.spacedBy(14.dp)) {
            Icon(Icons.Default.Lightbulb, null, Modifier.size(36.dp), c.onSecondaryContainer)
            Text(e.text, color = c.onSecondaryContainer, style = MaterialTheme.typography.titleLarge.copy(lineHeight = MaterialTheme.typography.headlineSmall.lineHeight * 1.1f))
        }
    }
}

/** A verb in every person. The part that changes is coloured, and each line can be heard. */
@Composable
fun FormTableCard(emoji: String, rows: List<FormRow>, languageId: String, onSpeak: (Spoken) -> Unit, title: String? = null) {
    val c = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(20.dp), color = c.surface) {
        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp).testTag("form_table")) {
            // The first line names the table: "I go", "I went", "I don't go".
            Text("$emoji  ${title ?: rows.firstOrNull()?.meaning.orEmpty()}", Modifier.padding(16.dp, 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            rows.forEachIndexed { i, r ->
                if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = c.outline.copy(alpha = .4f))
                Row(
                    Modifier.fillMaxWidth().clickable(onClickLabel = LocalStrings.current.listen) { onSpeak(Spoken(r.full, languageId, r.id)) }.heightIn(min = 52.dp).padding(16.dp, 8.dp),
                    Arrangement.spacedBy(12.dp), Alignment.CenterVertically
                ) {
                    Text(
                        buildAnnotatedString {
                            if (r.lead.isNotEmpty()) append(r.lead + " ")
                            withStyle(SpanStyle(color = c.primary, fontWeight = FontWeight.Bold)) { append(r.form) }
                        }, Modifier.weight(1.3f), style = MaterialTheme.typography.titleMedium
                    )
                    Text(r.meaning, Modifier.weight(1f), c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

/** Runs an action once the microphone is allowed, asking first when needed. */
@Composable
fun rememberMicAction(onDenied: () -> Unit = {}, action: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val current by rememberUpdatedState(action)
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { if (it) current() else onDenied() }
    return {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) current()
        else ask.launch(Manifest.permission.RECORD_AUDIO)
    }
}

@Composable
fun SpeakBody(e: Exercise.Speak, onSpeak: (Spoken) -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    val context = LocalContext.current
    val recorder = remember { VoiceRecorder(context.applicationContext) }
    // The learner's attempt is temporary and never leaves the phone.
    val mine = remember { File(context.cacheDir, "my_voice.m4a").apply { delete() } }
    var recording by remember { mutableStateOf(false) }
    var ready by remember { mutableStateOf(false) }
    var denied by remember { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { recorder.stop(); mine.delete() } }
    val toggle = rememberMicAction({ denied = true }) {
        if (recording) { ready = recorder.stop() || ready; recording = false } else {
            TextToSpeechHelper.get(context).stop()
            recording = recorder.start(mine)
        }
    }
    Text(s.sayIt, style = MaterialTheme.typography.headlineSmall)
    Text(e.word.text, style = if (e.word.text.length > 14) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall)
    if (e.word.sound.isNotEmpty()) Text(e.word.sound, color = c.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
    Text(e.meaning, color = c.primary, style = MaterialTheme.typography.titleLarge)
    Text(if (denied) s.micNeeded else s.listenFirst, color = if (denied) c.error else c.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly, Alignment.Top) {
        RoundAction(Icons.AutoMirrored.Filled.VolumeUp, s.model, !recording) { onSpeak(e.word) }
        RoundAction(if (recording) Icons.Default.Stop else Icons.Default.Mic, if (recording) s.stop else s.record, true, recording, "record", toggle)
        RoundAction(Icons.Default.PlayArrow, s.yours, ready && !recording) { TextToSpeechHelper.get(context).playFile(mine) }
    }
}

@Composable
fun RoundAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, enabled: Boolean, active: Boolean = false, tag: String = "", onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.width(96.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        FilledIconButton(
            onClick, Modifier.size(72.dp).testTag(tag), enabled,
            colors = IconButtonDefaults.filledIconButtonColors(if (active) c.error else c.primary, if (active) c.onError else c.onPrimary)
        ) { Icon(icon, label, Modifier.size(32.dp)) }
        Spacer(Modifier.height(6.dp))
        Text(label, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge)
    }
}

/** Strokes are kept as fractions of the square, so scoring does not depend on screen size. */
@Composable
fun TraceBody(e: Exercise.Trace, strokes: SnapshotStateList<List<Offset>>, locked: Boolean) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    val context = LocalContext.current
    val typeface = remember { ResourcesCompat.getFont(context, R.font.horn_regular) }
    Text(s.trace, style = MaterialTheme.typography.headlineSmall)
    Text(e.sound, color = c.primary, style = MaterialTheme.typography.headlineSmall)
    Surface(Modifier.fillMaxWidth().aspectRatio(1f), RoundedCornerShape(24.dp), c.surface, border = BorderStroke(2.dp, c.outline)) {
        val guide = c.outline.toArgb()
        val ink = c.primary
        Canvas(
            Modifier.fillMaxSize().semantics { contentDescription = "${e.letter.text}, ${e.sound}" }.testTag("trace_area")
                .pointerInput(locked) {
                    if (locked) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        fun at(p: Offset) = Offset((p.x / size.width).coerceIn(0f, 1f), (p.y / size.height).coerceIn(0f, 1f))
                        strokes.add(listOf(at(down.position)))
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            change.consume()
                            strokes[strokes.lastIndex] = strokes.last() + at(change.position)
                        }
                    }
                }
        ) {
            drawIntoCanvas { drawLetter(it.nativeCanvas, e.letter.text, size.width, typeface, guide) }
            strokes.forEach { stroke ->
                if (stroke.size == 1) drawCircle(ink, size.width * .03f, Offset(stroke[0].x * size.width, stroke[0].y * size.height))
                else drawPath(Path().apply {
                    stroke.forEachIndexed { i, p -> if (i == 0) moveTo(p.x * size.width, p.y * size.height) else lineTo(p.x * size.width, p.y * size.height) }
                }, ink, style = Stroke(size.width * .06f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
    if (!locked) TextButton({ strokes.clear() }, Modifier.testTag("trace_clear"), enabled = strokes.isNotEmpty()) {
        Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(6.dp)); Text(s.clear)
    }
}

private fun drawLetter(canvas: android.graphics.Canvas, text: String, side: Float, typeface: android.graphics.Typeface?, color: Int) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.typeface = typeface; this.color = color; textSize = side }
    val box = android.graphics.Rect()
    paint.getTextBounds(text, 0, text.length, box)
    // Fit the ink of the letter, not its line height, to 76% of the square.
    paint.textSize = side * side * .76f / maxOf(box.width(), box.height()).coerceAtLeast(1)
    paint.getTextBounds(text, 0, text.length, box)
    canvas.drawText(text, side / 2 - box.exactCenterX(), side / 2 - box.exactCenterY(), paint)
}

fun scoreTrace(context: android.content.Context, letter: String, strokes: List<List<Offset>>): Tracing.Score {
    val n = Tracing.SIZE
    fun raster(draw: (android.graphics.Canvas) -> Unit): BooleanArray {
        val bitmap = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888)
        draw(android.graphics.Canvas(bitmap))
        val pixels = IntArray(n * n).also { bitmap.getPixels(it, 0, n, 0, 0, n, n) }
        bitmap.recycle()
        return BooleanArray(n * n) { pixels[it] ushr 24 > 100 }
    }
    val guide = raster { drawLetter(it, letter, n.toFloat(), ResourcesCompat.getFont(context, R.font.horn_regular), -0x1000000) }
    val ink = raster { canvas ->
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = -0x1000000; style = Paint.Style.STROKE; strokeWidth = n * .06f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
        strokes.forEach { stroke ->
            if (stroke.size == 1) canvas.drawPoint(stroke[0].x * n, stroke[0].y * n, paint)
            stroke.zipWithNext { a, b -> canvas.drawLine(a.x * n, a.y * n, b.x * n, b.y * n, paint) }
        }
    }
    return Tracing.score(guide, ink)
}
