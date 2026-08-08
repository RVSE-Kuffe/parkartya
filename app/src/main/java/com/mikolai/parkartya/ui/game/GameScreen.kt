package com.mikolai.parkartya.ui.game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mikolai.parkartya.domain.model.Card

@Composable
fun GameScreen(
    modeId: String,
    viewModel: GameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        CardStack(
            cards = uiState.remainingMixedCards,
            interactionState = uiState.currentCardState,
            onCardClick = { viewModel.onCardClicked() }
        )
    }
}

@Composable
fun CardStack(
    cards: List<Card>,
    interactionState: CardInteractionState,
    onCardClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {

    }
}