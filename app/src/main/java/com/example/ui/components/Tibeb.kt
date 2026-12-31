package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private fun DrawScope.diamond(x: Float, step: Float, inset: Float, color: Color) {
    val h = size.height
    drawPath(Path().apply {
        moveTo(x + step * inset, h / 2)
        lineTo(x + step / 2, h * inset)
        lineTo(x + step * (1 - inset), h / 2)
        lineTo(x + step / 2, h * (1 - inset))
        close()
    }, color)
}

private fun DrawScope.weave(color: Color) {
    val step = size.height * 1.6f
    var x = 0f
    while (x < size.width) {
        diamond(x, step, 0f, color)
        diamond(x, step, .3f, Color.Black.copy(alpha = .22f))
        x += step
    }
}

/** A woven border in the spirit of handloom cloth from across the Horn. */
@Composable
fun WovenBand(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(10.dp).clipToBounds()) { weave(color) }
}

/** Lesson progress shown as cloth being woven. */
@Composable
fun WovenProgress(progress: Float, modifier: Modifier = Modifier) {
    val value = progress.coerceIn(0f, 1f)
    val thread = MaterialTheme.colorScheme.secondary
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier.height(12.dp).clip(shape).background(MaterialTheme.colorScheme.outline)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f) }
    ) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(value).clip(shape).background(MaterialTheme.colorScheme.primary)) {
            Canvas(Modifier.fillMaxSize()) { weave(thread) }
        }
    }
}
