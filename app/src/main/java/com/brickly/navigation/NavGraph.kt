package com.brickly.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.brickly.FilamentHolder
import com.brickly.data.repository.ModelRegistry
import com.brickly.ui.dayview.DayViewScreen
import com.brickly.ui.gallery.GalleryDetailScreen
import com.brickly.ui.gallery.GalleryScreen
import com.brickly.ui.gallery.GalleryViewModel
import com.brickly.ui.modelbrowser.ModelBrowserScreen
import com.brickly.ui.modelbrowser.ModelBrowserViewModel
import com.brickly.ui.modelpreview.ModelPreviewScreen
import com.brickly.ui.modelpreview.ModelPreviewViewModel
import com.brickly.ui.onboarding.OnboardingScreen
import com.brickly.ui.preferences.PreferencesScreen
import com.brickly.ui.preferences.PreferencesViewModel
import com.brickly.ui.setup.SetupScreen

@Composable
fun NavGraph(
    startDestination: String = Route.Onboarding.path,
    navController: NavHostController = rememberNavController(),
    filamentHolder: FilamentHolder? = null
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Route.Onboarding.path) {
            OnboardingScreen(
                viewModel = hiltViewModel(),
                onNavigateToSetup = {
                    navController.navigate(Route.Setup.createPath()) {
                        popUpTo(Route.Onboarding.path) { inclusive = true }
                    }
                },
                onNavigateToDayView = {
                    navController.navigate(Route.DayView.path) {
                        popUpTo(Route.Onboarding.path) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Route.Setup.path) {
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
                onNavigateToPreferences = {
                    navController.navigate(Route.Preferences.path)
                },
                onNavigateToModelBrowser = {
                    navController.navigate(Route.ModelBrowser.path)
                },
                onStartNewCycle = {
                    navController.navigate(Route.Setup.createPath()) {
                        popUpTo(Route.DayView.path) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.ModelBrowser.path) {
            val vm: ModelBrowserViewModel = hiltViewModel()
            ModelBrowserScreen(
                viewModel = vm,
                onModelTapped = { model ->
                    navController.navigate(Route.ModelPreview.createPath(model.slug))
                }
            )
        }

        composable(Route.Gallery.path) {
            GalleryScreen(
                viewModel = hiltViewModel(),
                onCycleTapped = { cycleId ->
                    navController.navigate("gallery/$cycleId")
                },
                onNavigateToSetup = {
                    navController.navigate(Route.Setup.createPath()) {
                        popUpTo(Route.Gallery.path) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Route.GalleryDetail.ROUTE_PATTERN,
            arguments = listOf(
                navArgument("cycleId") { type = NavType.LongType }
            )
        ) { entry ->
            val cycleId = entry.arguments?.getLong("cycleId") ?: return@composable
            val galleryVm = hiltViewModel<GalleryViewModel>()
            val cyclesWithCount by galleryVm.observeCyclesWithCounts().collectAsState(initial = emptyList())
            val found = cyclesWithCount.find { it.cycle.id == cycleId }
            if (found != null) {
                val context = LocalContext.current
                val modelRegistry = remember { ModelRegistry(context) }
                GalleryDetailScreen(
                    cycle = found.cycle,
                    completedCount = found.completedCount,
                    modelRegistry = modelRegistry
                )
            }
        }

        composable(Route.Preferences.path) {
            PreferencesScreen(
                viewModel = hiltViewModel()
            )
        }
    }
}
