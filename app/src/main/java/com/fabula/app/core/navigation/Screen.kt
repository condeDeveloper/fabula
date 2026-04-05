package com.fabula.app.core.navigation

sealed class Screen(val route: String) {
    data object Onboarding  : Screen("onboarding")
    data object Home        : Screen("home")
    data object CreateStory : Screen("create_story")
    data object Library     : Screen("library")
    data object StoryDetail : Screen("story/{storyId}") {
        fun createRoute(storyId: Long) = "story/$storyId"
    }
}
