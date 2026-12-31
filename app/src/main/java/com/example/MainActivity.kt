package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.ai.TutorViewModel
import com.example.i18n.LocalStrings
import com.example.i18n.stringsFor
import com.example.ui.components.BackBar
import com.example.ui.components.BottomTabs
import com.example.ui.components.CourseBar
import com.example.ui.navigation.ScreenRoute
import com.example.ui.screens.*
import com.example.ui.theme.HornLearnTheme
import com.example.ui.viewmodel.LessonViewModel
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    /** Exposed for UI tests. */
    @androidx.annotation.VisibleForTesting internal var nav: androidx.navigation.NavController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val main: MainViewModel = viewModel()
            val mode by main.themeMode.collectAsStateWithLifecycle()
            val dark = when (mode) { "light" -> false; "dark" -> true; else -> isSystemInDarkTheme() }
            LaunchedEffect(dark) {
                val clear = android.graphics.Color.TRANSPARENT
                val bars = if (dark) SystemBarStyle.dark(clear) else SystemBarStyle.light(clear, clear)
                enableEdgeToEdge(bars, bars)
            }
            HornLearnTheme(dark) { HornLearnApp(main) }
        }
    }
}

@Composable
fun HornLearnApp(main: MainViewModel) {
    val native by main.nativeLanguage.collectAsStateWithLifecycle()
    val target by main.selectedLanguage.collectAsStateWithLifecycle()
    val setupDone by main.hasCompletedLanguageSetup.collectAsStateWithLifecycle()
    val progress by main.userProgress.collectAsStateWithLifecycle()
    CompositionLocalProvider(LocalStrings provides stringsFor(native.id)) {
        Surface(color = MaterialTheme.colorScheme.background) {
            if (!setupDone) SetupScreen(
                native, target, progress.dailyGoalMinutes, main.canCancelSetup, main::cancelLanguageSetup, main::completeLanguageSetup
            ) else MainNavigation(main)
        }
    }
}

@Composable
private fun MainNavigation(main: MainViewModel) {
    val s = LocalStrings.current
    val nav = rememberNavController()
    (androidx.activity.compose.LocalActivity.current as? MainActivity)?.nav = nav
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val native by main.nativeLanguage.collectAsStateWithLifecycle()
    val target by main.selectedLanguage.collectAsStateWithLifecycle()
    val progress by main.userProgress.collectAsStateWithLifecycle()
    val stats by main.wordStats.collectAsStateWithLifecycle()
    val units by main.units.collectAsStateWithLifecycle()
    val letters by main.fidelLessons.collectAsStateWithLifecycle()
    val culture by main.culture.collectAsStateWithLifecycle()
    val results by main.lessonResults.collectAsStateWithLifecycle()
    val badges by main.badgesList.collectAsStateWithLifecycle()
    val isTab = route == null || route in ScreenRoute.tabs
    // A second tap while the screen fades out would pop the screen below as well, or leave nothing at all.
    val backFrom: (androidx.navigation.NavBackStackEntry) -> () -> Unit = { entry -> { if (nav.currentBackStackEntry?.id == entry.id) nav.popBackStack() } }
    val openScreen: (String) -> Unit = { nav.navigate(it) { launchSingleTop = true } }
    val context = androidx.compose.ui.platform.LocalContext.current
    // Without a voice nothing would happen, so say why.
    val speak: (String, String, String?) -> Unit = { text, language, clip ->
        if (main.canSpeak(language, clip)) main.speakText(text, languageId = language, clipId = clip)
        else android.widget.Toast.makeText(context, s.noVoice, android.widget.Toast.LENGTH_LONG).show()
    }
    val openLesson: (String) -> Unit = { nav.navigate(ScreenRoute.Lesson.of(it)) { launchSingleTop = true } }

    Scaffold(
        topBar = { if (isTab) CourseBar(progress, target, native, main::selectLanguage) },
        bottomBar = {
            if (isTab) BottomTabs(route, stats.due) {
                nav.navigate(it) {
                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true; restoreState = true
                }
            }
        }
    ) { pad ->
        // Full-screen routes draw behind the system bars and handle their own insets.
        val inset = if (isTab) Modifier.padding(pad).consumeWindowInsets(pad) else Modifier
        NavHost(nav, ScreenRoute.Home.route, Modifier.fillMaxSize().then(inset)) {
            composable(ScreenRoute.Home.route) {
                LearnScreen(units, culture, results, progress, stats, letters.isNotEmpty(), openLesson,
                    { openScreen(ScreenRoute.Review.route) }, { openScreen(ScreenRoute.Letters.route) })
            }
            composable(ScreenRoute.Practice.route) { PracticeScreen(
                    stats, letters.isNotEmpty(), showStories = target.id != "english", showReading = com.example.course.Reading.available(target.id, native.id),
                    // The tutor and rankings need Firebase. Without it they would only disappoint.
                    showOnline = TutorViewModel.isSetUp(androidx.compose.ui.platform.LocalContext.current), isEnglish = native.id == "english"
                ) { openScreen(it) } }
            composable(ScreenRoute.Dictionary.route) {
                val book by main.wordBook.collectAsStateWithLifecycle()
                val found by main.foundWords.collectAsStateWithLifecycle()
                val query by main.wordQuery.collectAsStateWithLifecycle()
                val saved by main.savedWords.collectAsStateWithLifecycle()
                DictionaryScreen(
                    book, found, query, saved, target, native, main::setWordQuery, main::toggleBookmark,
                    { openScreen(ScreenRoute.Grammar.of(it)) }
                , speak)
            }
            composable(ScreenRoute.Profile.route) {
                val mode by main.themeMode.collectAsStateWithLifecycle()
                val reminder by main.reminderOn.collectAsStateWithLifecycle()
                ProfileScreen(progress, stats, badges, native, target, mode, reminder, main.showDoubling.collectAsStateWithLifecycle().value, main::setShowDoubling,
                    main.tigrinyaPha.collectAsStateWithLifecycle().value, main::setTigrinyaPha, main::setReminder, { openScreen(ScreenRoute.Studio.route) }, main::reopenLanguageSetup, main::setThemeMode,
                    main::setDailyGoalMinutes, main::buyFreeze, main::claimBadge)
            }
            composable(ScreenRoute.Lesson.route) { Lesson(it.arguments?.getString("lessonId"), backFrom(it)) }
            composable(ScreenRoute.Review.route) { Lesson(null, backFrom(it)) }
            composable(ScreenRoute.Grammar.route, listOf(androidx.navigation.navArgument("verb") { nullable = true; defaultValue = null })) {
                GrammarScreen(target, native, it.arguments?.getString("verb"), { spoken -> speak(spoken.text, spoken.languageId, spoken.clipId) }, openLesson, backFrom(it))
            }
            composable(ScreenRoute.Reading.route) { entry ->
                val stories by main.stories.collectAsStateWithLifecycle()
                ReadingScreen(stories, target, native, { speak(it, target.id, null) }, { main.completeAlternativeActivity("reading", 10, 1) }, backFrom(entry))
            }
            composable(ScreenRoute.Letters.route) { entry -> LettersScreen(letters, results, { speak(it, target.id, null) }, openLesson, backFrom(entry)) }
            composable(ScreenRoute.Games.route) { GamesScreen(target.id, native.id, progress, main::recordGame, backFrom(it)) }
            composable(ScreenRoute.AltHub.route) { AlternativeLearningHubScreen(main, backFrom(it)) }
            composable(ScreenRoute.Studio.route) { StudioScreen(target, native, backFrom(it)) }
            composable(ScreenRoute.Library.route) { Column { BackBar(s.library, backFrom(it)); LibraryScreen(main) } }
            composable(ScreenRoute.Leaderboard.route) {
                val entries by main.globalLeaderboard.collectAsStateWithLifecycle()
                val filter by main.leaderboardFilter.collectAsStateWithLifecycle()
                RankingsScreen(entries, filter, main.leaderboardRepository, main::setLeaderboardFilter, main::publishScore, backFrom(it))
            }
            composable(ScreenRoute.AITutor.route) { entry ->
                val tutor: TutorViewModel = viewModel()
                LaunchedEffect(target, native) { tutor.setLanguages(target, native) }
                val state by tutor.state.collectAsStateWithLifecycle()
                TutorScreen(state, TutorViewModel.isSetUp(androidx.compose.ui.platform.LocalContext.current), tutor::ask, backFrom(entry))
            }
        }
    }
}

@Composable
private fun Lesson(id: String?, onClose: () -> Unit) {
    val vm: LessonViewModel = viewModel()
    LaunchedEffect(id) { vm.load(id) }
    val state by vm.state.collectAsStateWithLifecycle()
    LessonScreen(state, vm::voiceOf, vm::speak, vm::answer, vm::next, onClose)
}
