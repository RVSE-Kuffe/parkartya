package com.mikolai.parkartya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mikolai.parkartya.ui.game.GameScreen
import com.mikolai.parkartya.ui.game.ModeSelectionScreen
import com.mikolai.parkartya.ui.game.NavigationRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                AppNavigation(navController = navController)
            }
        }
    }
}

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = NavigationRoute.ModeSelection.route
    ) {
        composable(NavigationRoute.ModeSelection.route) {
            ModeSelectionScreen(
                onModeSelected = { modeId ->
                    navController.navigate(NavigationRoute.Game.createRoute(modeId))
                }
            )
        }
        composable(NavigationRoute.Game.route) { backStackEntry ->
            val modeId = backStackEntry.arguments?.getString("modeId") ?: ""
            GameScreen(modeId = modeId)
        }
    }
}