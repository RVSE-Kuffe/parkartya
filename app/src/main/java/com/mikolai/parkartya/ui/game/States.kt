package com.mikolai.parkartya.ui.game

data class Card(
    val theme: String,
    val content: String,
    val rarity: String
)

enum class CardInteractionState {
    IN_STACK,
    FLIPPED_FULLSCREEN,
    SWIPING_OUT
}

data class GameUiState(
    val remainingCards: List<Card> = emptyList(),
    val currentCardState: CardInteractionState = CardInteractionState.IN_STACK
)

sealed class NavigationRoute(val route: String) {
    object ModeSelection : NavigationRoute("mode_selection")
    object Game : NavigationRoute("game/{modeId}") {
        fun createRoute(modeId: String) = "game/$modeId"
    }
}