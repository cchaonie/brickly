package com.brickly.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun NavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = Route.Onboarding.path
    ) {
        composable(Route.Onboarding.path) {
            // Placeholder — will be implemented in Story 1.2
        }

        composable(
            route = Route.Setup.path,
            arguments = listOf(
                navArgument("modelSlug") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            // Placeholder — Story 1.3, 1.4, 1.5
        }

        composable(Route.DayView.path) {
            // Placeholder — Epic 2
        }

        composable(Route.Gallery.path) {
            // Placeholder — Epic 3
        }

        composable(
            route = "gallery/{cycleId}",
            arguments = listOf(
                navArgument("cycleId") { type = NavType.LongType }
            )
        ) {
            // Placeholder — Epic 3
        }

        composable(Route.Preferences.path) {
            // Placeholder — Epic 3
        }
    }
}
