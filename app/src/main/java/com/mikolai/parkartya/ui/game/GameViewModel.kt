package com.mikolai.parkartya.ui.game

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())

    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun loadCards(modeId: String) {
        if(modeId == GAMEMODE_MIXED) {

        }
    }

    fun onCardClicked() {

    }

    fun onCardSwipedOut() {

    }
}