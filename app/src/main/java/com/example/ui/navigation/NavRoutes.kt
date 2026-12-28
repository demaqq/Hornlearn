package com.example.ui.navigation

sealed class ScreenRoute(val route: String, val title: String) {
    object Home : ScreenRoute("home", "Learn")
    object LanguageSelect : ScreenRoute("language_select", "Languages")
    object LessonQuiz : ScreenRoute("quiz/{lessonId}", "Quiz") {
        fun createRoute(lessonId: String) = "quiz/$lessonId"
    }
    object Flashcards : ScreenRoute("flashcards", "Flashcards")
    object AltHub : ScreenRoute("alt_hub", "Advanced Hub")
    object Leaderboard : ScreenRoute("leaderboard", "Leaderboard")
    object Games : ScreenRoute("games", "Games")
    object Dictionary : ScreenRoute("dictionary", "Dictionary")
    object AITutor : ScreenRoute("ai_tutor", "AI Tutor")
    object Profile : ScreenRoute("profile", "Profile")
}
