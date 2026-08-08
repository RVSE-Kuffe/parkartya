package com.mikolai.parkartya.ui.game

sealed class NavigationRoute(val route: String) {
    object ModeSelection : NavigationRoute("mode_selection")
    object Game : NavigationRoute("game/{modeId}") {
        fun createRoute(modeId: String) = "game/$modeId"
    }
}