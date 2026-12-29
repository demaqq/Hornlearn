package com.example.ui.screens

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.course.*
import com.example.data.local.entities.LessonProgressEntity
import com.example.data.models.GameType
import com.example.data.models.UserProgress
import com.example.i18n.LocalStrings
import com.example.ui.components.BackBar
import com.example.ui.navigation.ScreenRoute
import com.example.ui.viewmodel.WordStats
import com.example.ui.viewmodel.promptsFrom
import kotlinx.coroutines.delay

@Composable
fun PracticeScreen(stats: WordStats, showLetters: Boolean, showStories: Boolean, showReading: Boolean, showOnline: Boolean, isEnglish: Boolean = true, onOpen: (String) -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    // These two are written in English only so far, and say so.
    val english = if (isEnglish) "" else " (English)"
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), Arrangement.spacedBy(12.dp)) {
        Surface(shape = RoundedCornerShape(20.dp), color = c.primaryContainer) {
            Column(Modifier.fillMaxWidth().padding(20.dp), Arrangement.spacedBy(10.dp)) {
                Text(s.review, color = c.onPrimaryContainer, style = MaterialTheme.typography.headlineSmall)
                Text(if (stats.due > 0) s.wordsDue.format(stats.due) else s.nothingDue, color = c.onPrimaryContainer, style = MaterialTheme.typography.bodyLarge)
                if (stats.due > 0) Button({ onOpen(ScreenRoute.Review.route) }, Modifier.fillMaxWidth().height(52.dp).testTag("review_now"), shape = RoundedCornerShape(16.dp)) {
                    Text(s.reviewNow, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        if (showLetters) ActionRow(Icons.Default.Translate, s.letters, s.lettersInfo, { onOpen(ScreenRoute.Letters.route) }, "open_letters")
        ActionRow(Icons.Default.TableChart, s.grammar, s.grammarInfo, { onOpen(ScreenRoute.Grammar.of()) }, "open_grammar")
        if (showReading) ActionRow(Icons.AutoMirrored.Filled.MenuBook, s.reading, s.readingInfo, { onOpen(ScreenRoute.Reading.route) }, "open_reading")
        if (showStories) ActionRow(Icons.Default.AutoStories, s.stories + english, s.storiesInfo, { onOpen(ScreenRoute.AltHub.route) }, "open_stories")
        ActionRow(Icons.Default.Timer, s.games, s.gamesInfo, { onOpen(ScreenRoute.Games.route) }, "open_games")
        if (showOnline) ActionRow(Icons.AutoMirrored.Filled.Chat, s.tutor, s.tutorInfo, { onOpen(ScreenRoute.AITutor.route) }, "open_tutor")
        if (showLetters) ActionRow(Icons.Default.HistoryEdu, s.library + english, s.libraryInfo, { onOpen(ScreenRoute.Library.route) }, "open_library")
        if (showOnline) ActionRow(Icons.Default.EmojiEvents, s.rankings, s.rankingsInfo, { onOpen(ScreenRoute.Leaderboard.route) }, "open_rankings")
    }
}

/** The full letter chart, grouped into the lessons that teach it. Tap a letter to hear it. */
@Composable
fun LettersScreen(lessons: List<CourseLesson>, results: Map<String, LessonProgressEntity>, onSpeak: (String) -> Unit, onLesson: (String) -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize()) {
        BackBar(s.letters, onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            items(lessons, key = { it.id }) { lesson ->
                Surface(shape = RoundedCornerShape(18.dp), color = c.surface) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), Arrangement.spacedBy(6.dp)) {
                        lesson.families.forEach { f ->
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                f.glyphs.forEachIndexed { i, g ->
                                    Column(
                                        Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(c.surfaceVariant)
                                            .clickable { onSpeak(g.toString()) }.padding(vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("$g", style = MaterialTheme.typography.titleLarge)
                                        Text(f.sound(i), color = c.onSurfaceVariant, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                        val done = lesson.id in results
                        FilledTonalButton({ onLesson(lesson.id) }, Modifier.fillMaxWidth().height(48.dp).testTag("letters_${lesson.number}"), shape = RoundedCornerShape(14.dp)) {
                            if (done) { Icon(Icons.Default.Check, null); Spacer(Modifier.width(6.dp)) }
                            Text(if (done) s.practice else s.start)
                        }
                    }
                }
            }
        }
    }
}

/** One-minute rounds on real course content. Score counts right answers only. */
@Composable
fun GamesScreen(languageId: String, nativeId: String, progress: UserProgress, onScore: (GameType, Int) -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    var game by rememberSaveable { mutableStateOf<GameType?>(null) }
    var round by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        BackBar(s.games) { if (game != null) game = null else onBack() }
        val active = game
        if (active == null) Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
            ActionRow(Icons.Default.Bolt, s.wordGame, "${s.best}: ${progress.wordBlitzHighScore}", { round++; game = GameType.WORD_BLITZ }, "game_words")
            if (Fidel.familiesFor(languageId).isNotEmpty())
                ActionRow(Icons.Default.Translate, s.letterGame, "${s.best}: ${progress.fidelMasterHighScore}", { round++; game = GameType.FIDEL_BLITZ }, "game_letters")
        } else key(round) { Blitz(active, languageId, nativeId, { onScore(active, it) }) { round++ } }
    }
}

@Composable
private fun Blitz(type: GameType, languageId: String, nativeId: String, onScore: (Int) -> Unit, onAgain: () -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    // Kept through a rotation, with the same questions in the same order.
    val seed = rememberSaveable { System.nanoTime() }
    val questions = remember {
        val factory = ExerciseFactory(languageId, nativeId, promptsFrom(s), canHear = { false })
        val lessons = if (type == GameType.FIDEL_BLITZ) Course.fidelLessons(languageId)
        else Course.units(languageId, nativeId).flatMap { it.lessons }.filter { it.kind == LessonKind.WORDS }
        lessons.flatMap(factory::forLesson).filterIsInstance<Exercise.Choose>().shuffled(kotlin.random.Random(seed))
    }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var left by rememberSaveable { mutableIntStateOf(60) }
    var last by remember { mutableStateOf<Boolean?>(null) }
    var saved by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (left > 0) { delay(1000); left-- }
        if (!saved) { saved = true; onScore(score) }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), Arrangement.spacedBy(16.dp)) {
        if (left == 0 || questions.isEmpty()) {
            Text(s.timeUp, Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineMedium)
            Text("${s.score}: $score", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = c.primary, style = MaterialTheme.typography.headlineSmall)
            Button(onAgain, Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp)) { Text(s.playAgain) }
            return@Column
        }
        val q = questions[index % questions.size]
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("${s.score}: $score", color = when (last) { false -> c.error; else -> c.primary }, style = MaterialTheme.typography.titleLarge)
            Text("$left", style = MaterialTheme.typography.titleLarge)
        }
        LinearProgressIndicator({ left / 60f }, Modifier.fillMaxWidth())
        Text(q.prompt, style = MaterialTheme.typography.titleMedium)
        Text(q.shown?.text.orEmpty(), Modifier.fillMaxWidth().padding(vertical = 12.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.displaySmall)
        q.options.forEach { o ->
            OutlinedButton(
                { last = o == q.answer; if (last == true) score++; index++ },
                Modifier.fillMaxWidth().heightIn(min = 56.dp), shape = RoundedCornerShape(16.dp)
            ) { Text(o, style = MaterialTheme.typography.titleMedium) }
        }
    }
}
