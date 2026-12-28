package com.example.ui.navigation

sealed class ScreenRoute(val route: String) {
    object Home : ScreenRoute("home")
    object Practice : ScreenRoute("practice")
    object Dictionary : ScreenRoute("dictionary")
    object Profile : ScreenRoute("profile")
    object Lesson : ScreenRoute("lesson/{lessonId}") {
        fun of(lessonId: String) = "lesson/$lessonId"
    }
    object Review : ScreenRoute("review")
    object Letters : ScreenRoute("letters")
    object Games : ScreenRoute("games")
    object AltHub : ScreenRoute("alt_hub")
    object Leaderboard : ScreenRoute("leaderboard")
    object AITutor : ScreenRoute("ai_tutor")

    object Studio : ScreenRoute("studio")
    object Library : ScreenRoute("library")

    companion object { val tabs = setOf("home", "practice", "dictionary", "profile") }
}
