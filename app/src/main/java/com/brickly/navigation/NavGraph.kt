package com.brickly.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.runtime.remember
import com.brickly.FilamentHolder
import com.brickly.ui.dayview.DayViewScreen
import com.brickly.ui.modelpreview.ModelPreviewScreen
import com.brickly.ui.modelpreview.ModelPreviewViewModel
import com.brickly.ui.onboarding.OnboardingScreen
import com.brickly.ui.setup.SetupScreen

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    filamentHolder: FilamentHolder? = null
) {
    NavHost(
        navController = navController,
        startDestination = Route.Onboarding.path
    ) {
        composable(Route.Onboarding.path) {
            OnboardingScreen(
                viewModel = hiltViewModel(),
                onNavigateToSetup = {
                    navController.navigate(Route.Setup.createPath()) {
                        popUpTo(Route.Onboarding.path) { inclusive = true }
                    }
                }
            )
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
            SetupScreen(
                viewModel = hiltViewModel(),
                filamentHolder = filamentHolder,
                onNavigateToPreview = { modelSlug ->
                    navController.navigate(Route.ModelPreview.createPath(modelSlug))
                },
                onNavigateToCycleConfirmation = {
                    navController.navigate(Route.DayView.path) {
                        popUpTo(Route.Setup.path) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Route.ModelPreview.path,
            arguments = listOf(
                navArgument("modelSlug") {
                    type = NavType.StringType
                }
            )
        ) {
            val vm: ModelPreviewViewModel = hiltViewModel()
            val model = vm.model
            if (model != null) {
                ModelPreviewScreen(
                    model = model,
                    onChooseModel = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(Route.DayView.path) {
            DayViewScreen(
                viewModel = hiltViewModel(),
                onNavigateToSetup = {
                    navController.navigate(Route.Setup.createPath()) {
                        popUpTo(Route.DayView.path) { inclusive = true }
                    }
                },
                onNavigateToGallery = {
                    navController.navigate(Route.Gallery.path) {
                        popUpTo(Route.DayView.path) { inclusive = true }
                    }
                },
                onStartNewCycle = {
                    navController.navigate(Route.Setup.createPath()) {
                        popUpTo(Route.DayView.path) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.Gallery.path) {
            // Placeholder — Epic 3
        }

        composable(
            route = Route.GalleryDetail.ROUTE_PATTERN,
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
