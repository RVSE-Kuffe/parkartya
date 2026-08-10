package com.mikolai.parkartya.ui.game

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(NavigationRoute.ModeSelection.route) {
            ModeSelectionScreen(
                onModeSelected = { modeId ->
                    navController.navigate(NavigationRoute.Game.createRoute(modeId)) {
                        popUpTo(NavigationRoute.ModeSelection.route) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = NavigationRoute.Game.route,
            arguments = listOf(
                navArgument("modeId") {
                    type = NavType.StringType
                }
            )
        ) {
            GameScreen(
                onNavigateToSettings = {
                    navController.navigate(NavigationRoute.Settings.route)
                }
            )
        }
        composable(NavigationRoute.Settings.route) {
            SettingsScreen(
                onBack = {
                    navController.popBackStack()
                },
                onModeChanged = { newModeId ->
                    navController.navigate(NavigationRoute.Game.createRoute(newModeId)) {
                        popUpTo(NavigationRoute.Game.route) { inclusive = true }
                    }
                }
            )
        }
    }
}