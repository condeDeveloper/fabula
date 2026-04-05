package com.fabula.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fabula.app.ui.create.CreateStoryScreen
import com.fabula.app.ui.home.HomeScreen
import com.fabula.app.ui.library.LibraryScreen
import com.fabula.app.ui.onboarding.OnboardingScreen
import com.fabula.app.ui.story.StoryDetailScreen

@Composable
fun FabulaNavGraph(
    navViewModel: NavViewModel = hiltViewModel(),
) {
    val onboardingComplete by navViewModel.onboardingComplete.collectAsState()

    // Render nothing until DataStore emits — avoids a wrong-destination flash on first frame.
    if (onboardingComplete == null) return

    val startDestination = if (onboardingComplete == true) {
        Screen.Home.route
    } else {
        Screen.Onboarding.route
    }

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {

        // ── Onboarding ────────────────────────────────────────────────────────
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                },
            )
        }

        // ── Home ──────────────────────────────────────────────────────────────
        composable(Screen.Home.route) {
            HomeScreen(
                onCreateStory = { navController.navigate(Screen.CreateStory.route) },
                onOpenLibrary = { navController.navigate(Screen.Library.route) },
                onStoryClick  = { storyId ->
                    navController.navigate(Screen.StoryDetail.createRoute(storyId))
                },
            )
        }

        // ── Library ───────────────────────────────────────────────────────────
        composable(Screen.Library.route) {
            LibraryScreen(
                onNavigateBack = { navController.popBackStack() },
                onStoryClick   = { storyId ->
                    navController.navigate(Screen.StoryDetail.createRoute(storyId))
                },
                onCreateStory  = { navController.navigate(Screen.CreateStory.route) },
            )
        }

        // ── Create story ──────────────────────────────────────────────────────
        composable(Screen.CreateStory.route) {
            CreateStoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onStoryCreated = { storyId ->
                    // Replace CreateStory with StoryDetail — back goes to Home/Library
                    navController.navigate(Screen.StoryDetail.createRoute(storyId)) {
                        popUpTo(Screen.CreateStory.route) { inclusive = true }
                    }
                },
            )
        }

        // ── Story detail ──────────────────────────────────────────────────────
        composable(
            route = Screen.StoryDetail.route,
            arguments = listOf(navArgument("storyId") { type = NavType.LongType }),
        ) {
            StoryDetailScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
