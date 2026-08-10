package com.mikolai.parkartya.ui.game

sealed class NavigationRoute(val route: String) {
    object Game : NavigationRoute("game")
    object Settings : NavigationRoute("settings")
}

enum class CardDeckType {
    SELF_KNOWLEDGE,
    US_KNOWLEDGE,
    FUNNY,
    TASK,
    MIXED
}