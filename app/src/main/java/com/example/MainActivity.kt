package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.data.repository.LanguageRepository
import com.example.ui.components.HornBottomNavigation
import com.example.ui.components.TopStatsBar
import com.example.ui.components.WelcomeLanguageSetupDialog
import com.example.ui.navigation.ScreenRoute
import com.example.ui.screens.*
import com.example.ui.theme.HornLearnTheme
import com.example.ui.viewmodel.AITutorViewModel
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = LanguageRepository(applicationContext)

        setContent {
            var isDarkTheme by remember { mutableStateOf(false) }

            HornLearnTheme(darkTheme = isDarkTheme) {
                val mainViewModel: MainViewModel = viewModel()
                val tutorViewModel: AITutorViewModel = viewModel()

                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val userProgress by mainViewModel.userProgress.collectAsState()
                val selectedLanguage by mainViewModel.selectedLanguage.collectAsState()
                val nativeLanguage by mainViewModel.nativeLanguage.collectAsState()
                val hasCompletedLanguageSetup by mainViewModel.hasCompletedLanguageSetup.collectAsState()

                // Welcome / Language Onboarding Dialog: choose Native Tongue & Target Course
                if (!hasCompletedLanguageSetup) {
                    WelcomeLanguageSetupDialog(
                        initialNativeLang = nativeLanguage,
                        initialTargetLang = selectedLanguage,
                        initialDailyMinutes = userProgress.dailyGoalMinutes,
                        onConfirm = { native, target, minutes ->
                            mainViewModel.completeLanguageSetup(native, target, minutes)
                        },
                        onDismiss = {
                            mainViewModel.completeLanguageSetup(nativeLanguage, selectedLanguage, userProgress.dailyGoalMinutes)
                        },
                        isDismissible = true
                    )
                }

                // Keep AITutorViewModel in sync with selected language
                LaunchedEffect(selectedLanguage) {
                    tutorViewModel.setLanguage(selectedLanguage.englishName)
                }

                val isStudyFocusScreen = currentRoute?.startsWith("quiz") == true || currentRoute == ScreenRoute.Flashcards.route

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        // Show top stats header on non-study screens
                        if (!isStudyFocusScreen) {
                            TopStatsBar(
                                progress = userProgress,
                                selectedLanguage = selectedLanguage,
                                onLanguageSelected = { lang ->
                                    mainViewModel.selectLanguage(lang)
                                },
                                isDarkTheme = isDarkTheme,
                                onToggleTheme = { isDarkTheme = !isDarkTheme },
                                onLanguageClick = {
                                    navController.navigate(ScreenRoute.LanguageSelect.route)
                                },
                                onRefillHearts = { mainViewModel.refillHearts() },
                                onOpenFlashcards = {
                                    navController.navigate(ScreenRoute.Flashcards.route)
                                },
                                onOpenAltHub = {
                                    navController.navigate(ScreenRoute.AltHub.route)
                                },
                                onOpenAITutor = {
                                    navController.navigate(ScreenRoute.AITutor.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    },
                    bottomBar = {
                        // Bottom navigation bar across main app tabs
                        if (!isStudyFocusScreen && currentRoute != ScreenRoute.LanguageSelect.route) {
                            HornBottomNavigation(
                                currentRoute = currentRoute,
                                onNavigate = { route ->
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = ScreenRoute.Home.route,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // 1. Home / Curriculum Learning Track
                            composable(ScreenRoute.Home.route) {
                                HomeScreen(
                                    viewModel = mainViewModel,
                                    repository = repository,
                                    onNavigateToLanguages = {
                                        navController.navigate(ScreenRoute.LanguageSelect.route)
                                    },
                                    onStartLesson = { lesson ->
                                        mainViewModel.startLesson(lesson)
                                        navController.navigate(ScreenRoute.LessonQuiz.createRoute(lesson.id))
                                    },
                                    onNavigateToFlashcards = {
                                        navController.navigate(ScreenRoute.Flashcards.route)
                                    },
                                    onNavigateToLeaderboard = {
                                        navController.navigate(ScreenRoute.Leaderboard.route)
                                    },
                                    onNavigateToAltHub = { tab ->
                                        navController.navigate(ScreenRoute.AltHub.route)
                                    }
                                )
                            }

                            // 2. Language Selection Screen
                            composable(ScreenRoute.LanguageSelect.route) {
                                LanguageSelectScreen(
                                    viewModel = mainViewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            // 2.5 Alternative Learning Methodologies Hub (MeloLingua Stories, Babbel Dialogues, Pimsleur Audio, LingoDeer Grammar)
                            composable(ScreenRoute.AltHub.route) {
                                AlternativeLearningHubScreen(
                                    viewModel = mainViewModel,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }

                            // 3. Duolingo Lesson Quiz Runner
                            composable(
                                route = ScreenRoute.LessonQuiz.route,
                                arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                            ) {
                                LessonQuizScreen(
                                    viewModel = mainViewModel,
                                    onFinish = { navController.popBackStack() }
                                )
                            }

                            // 4. Swipe-based Spaced Repetition Flashcards
                            composable(ScreenRoute.Flashcards.route) {
                                SwipeFlashcardsScreen(
                                    viewModel = mainViewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            // 5. Global Leaderboard System (Firestore)
                            composable(ScreenRoute.Leaderboard.route) {
                                LeaderboardScreen(viewModel = mainViewModel)
                            }

                            // 6. Interactive Games Hub (Fidel Master, Word Blitz, Memory Pairs, Sentence Builder)
                            composable(ScreenRoute.Games.route) {
                                InteractiveGamesScreen(
                                    viewModel = mainViewModel,
                                    onNavigateToFlashcards = {
                                        navController.navigate(ScreenRoute.Flashcards.route)
                                    }
                                )
                            }

                            // 6. Inter-Language Dictionary & Ge'ez Comparative Roots & Reference Library
                            composable(ScreenRoute.Dictionary.route) {
                                DictionaryScreen(viewModel = mainViewModel)
                            }

                            // 7. AI Horn Language Tutor (Powered by Gemini 3.1 Pro Preview with thinking mode)
                            composable(ScreenRoute.AITutor.route) {
                                AITutorScreen(tutorViewModel = tutorViewModel)
                            }

                            // 8. Profile, Mastery Stats, and Room Vocabulary Vault
                            composable(ScreenRoute.Profile.route) {
                                ProfileScreen(
                                    viewModel = mainViewModel,
                                    onNavigateToFlashcards = {
                                        navController.navigate(ScreenRoute.Flashcards.route)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
