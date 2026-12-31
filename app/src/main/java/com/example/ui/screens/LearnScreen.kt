package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.course.CourseLesson
import com.example.course.CourseUnit
import com.example.course.LessonKind
import com.example.course.Streak
import com.example.data.local.entities.LessonProgressEntity
import com.example.data.models.UserProgress
import com.example.i18n.LocalStrings
import com.example.ui.components.WovenBand
import com.example.ui.theme.HornGold
import com.example.ui.theme.UnitColors
import com.example.ui.viewmodel.WordStats
import java.time.LocalDate

@Composable
fun LearnScreen(
    units: List<CourseUnit>, culture: List<CourseLesson>, results: Map<String, LessonProgressEntity>,
    progress: UserProgress, stats: WordStats, showLetters: Boolean,
    onLesson: (String) -> Unit, onReview: () -> Unit, onLetters: () -> Unit
) {
    val s = LocalStrings.current
    val current = units.flatMap { it.lessons }.firstOrNull { it.id !in results }?.id
    val list = rememberLazyListState()
    // Open at the unit in progress instead of making returning learners scroll there.
    val unitIndex = units.indexOfFirst { u -> u.lessons.any { it.id == current } }
    LaunchedEffect(units.firstOrNull()?.id, results.isNotEmpty()) {
        if (unitIndex > 0) list.scrollToItem(1 + units.take(unitIndex).sumOf { it.lessons.size + 1 })
    }
    LazyColumn(Modifier.fillMaxSize().testTag("learn_list"), list, PaddingValues(bottom = 32.dp)) {
        item {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                GoalCard(progress)
                if (stats.due > 0) ActionRow(Icons.Default.Refresh, s.wordsDue.format(stats.due), s.reviewNow, onReview, "review_banner")
                if (showLetters) ActionRow(Icons.Default.Translate, s.letters, s.lettersInfo, onLetters, "letters_banner")
            }
        }
        units.forEach { unit ->
            unitItems(
                unit.id, "${unit.number}", unit.title, unit.emoji, UnitColors[(unit.number - 1) % UnitColors.size],
                unit.lessons, results, current, onLesson
            )
        }
        if (culture.isNotEmpty()) unitItems("culture", null, s.culture, "🏺", UnitColors[1], culture, results, null, onLesson)
    }
}

private fun LazyListScope.unitItems(
    key: String, number: String?, title: String, emoji: String, color: Color, lessons: List<CourseLesson>,
    results: Map<String, LessonProgressEntity>, current: String?, onLesson: (String) -> Unit
) {
    item(key) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 4.dp).clip(RoundedCornerShape(18.dp)).background(color)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    if (number != null) Text("${LocalStrings.current.unit} $number", color = Color.White.copy(alpha = .85f), style = MaterialTheme.typography.labelLarge)
                    Text(title, color = Color.White, style = MaterialTheme.typography.titleLarge)
                }
                Text(emoji, style = MaterialTheme.typography.headlineMedium)
            }
            WovenBand(Color.White.copy(alpha = .3f), Modifier.padding(bottom = 6.dp))
        }
    }
    itemsIndexed(lessons, key = { _, l -> l.id }) { i, l ->
        LessonRow(l, results[l.id], l.id == current, color, i > 0, i < lessons.lastIndex) { onLesson(l.id) }
    }
}

/** Nothing is locked. The suggested lesson is highlighted and any other can be opened. */
@Composable
private fun LessonRow(
    lesson: CourseLesson, result: LessonProgressEntity?, isCurrent: Boolean, color: Color,
    threadAbove: Boolean, threadBelow: Boolean, onClick: () -> Unit
) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    val done = result != null
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).testTag("lesson_${lesson.id}").padding(horizontal = 24.dp).heightIn(min = 72.dp).height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(44.dp).fillMaxHeight(), Alignment.Center) {
            Column(Modifier.fillMaxHeight()) {
                Box(Modifier.width(3.dp).weight(1f).background(if (!threadAbove) Color.Transparent else if (done || isCurrent) color else c.outline))
                Box(Modifier.width(3.dp).weight(1f).background(if (!threadBelow) Color.Transparent else if (done) color else c.outline))
            }
            Box(
                Modifier.size(if (isCurrent) 44.dp else 36.dp).clip(CircleShape).background(if (done || isCurrent) color else c.surfaceVariant),
                Alignment.Center
            ) {
                when {
                    done -> Icon(Icons.Default.Check, null, tint = Color.White)
                    isCurrent -> Icon(Icons.Default.PlayArrow, null, tint = Color.White)
                    lesson.kind == LessonKind.CHECKPOINT -> Icon(Icons.Default.Flag, null, tint = c.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    else -> Text("${lesson.number}", color = c.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                lesson.title.ifEmpty { s.checkpoint }, maxLines = 3, overflow = TextOverflow.Ellipsis,
                style = if (isCurrent) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge
            )
            if (result != null) Row {
                repeat(3) { Icon(Icons.Default.Star, null, Modifier.size(16.dp), if (it < result.starsEarned) HornGold else c.outline) }
            }
        }
        if (isCurrent) Text(s.start, Modifier.padding(start = 12.dp), color = color.takeIf { c.background.red > .5f } ?: c.primary, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun GoalCard(p: UserProgress) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(18.dp), color = c.surface) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    { (p.minutesPracticedToday.toFloat() / p.dailyGoalMinutes.coerceAtLeast(1)).coerceAtMost(1f) },
                    Modifier.size(52.dp), c.primary, 6.dp, c.outline
                )
                if (p.minutesPracticedToday >= p.dailyGoalMinutes) Icon(Icons.Default.Check, null, tint = c.primary)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(s.goal, style = MaterialTheme.typography.titleMedium)
                Text(s.minutesOf.format(p.minutesPracticedToday, p.dailyGoalMinutes), color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
            WeekDots(p)
        }
    }
}

@Composable
private fun WeekDots(p: UserProgress) {
    val c = MaterialTheme.colorScheme
    val today = LocalDate.now().toEpochDay()
    val last = runCatching { LocalDate.parse(p.lastActiveDate).toEpochDay() }.getOrNull()
    val day = Streak.dayOfWeek(today)
    val mask = if (last != null && today - last <= day) p.activeDaysThisWeekMask else 0
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(7) { i ->
            val on = mask and (1 shl i) != 0
            Box(Modifier.size(width = 8.dp, height = if (i == day) 26.dp else 18.dp).align(Alignment.CenterVertically)
                .clip(CircleShape).background(if (on) c.secondary else c.outline))
        }
    }
}

@Composable
fun ActionRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, detail: String, onClick: () -> Unit, tag: String = "") {
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick).testTag(tag), color = c.surface) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(c.primaryContainer), Alignment.Center) {
                Icon(icon, null, tint = c.onPrimaryContainer)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(detail, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(Icons.Default.ChevronRight, null, tint = c.onSurfaceVariant)
        }
    }
}
