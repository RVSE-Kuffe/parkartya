package com.mikolai.parkartya.ui.game

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(NavigationRoute.Game.route) {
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
                onModeChanged = {
                    navController.navigate(NavigationRoute.Game.route) {
                        popUpTo(NavigationRoute.Game.route) { inclusive = true }
                    }
                }
            )
        }
    }
}