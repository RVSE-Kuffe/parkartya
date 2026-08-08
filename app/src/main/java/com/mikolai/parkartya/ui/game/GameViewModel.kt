package com.mikolai.parkartya.ui.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mikolai.parkartya.domain.model.Card
import com.mikolai.parkartya.domain.model.CardTheme
import com.mikolai.parkartya.domain.persistence.CardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: CardRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())

    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        val modeId: String = savedStateHandle["modeId"] ?: GAMEMODE_MIXED
        loadCards(modeId)
    }

    fun loadCards(mode: String) {
        viewModelScope.launch {
            if (mode == GAMEMODE_MIXED) {
                val mixedCards = repository.getAllCards().shuffled()

                _uiState.update { currentState ->
                    currentState.copy(
                        remainingMixedCards = mixedCards
                    )
                }
            } else {
                val selfKnowledge = repository.getCardsByTheme(CardTheme.SELF_KNOWLEDGE.name).shuffled()
                val usKnowledge = repository.getCardsByTheme(CardTheme.US_KNOWLEDGE.name).shuffled()
                val funny = repository.getCardsByTheme(CardTheme.FUNNY.name).shuffled()
                val task = repository.getCardsByTheme(CardTheme.TASK.name).shuffled()

                _uiState.update { currentState ->
                    currentState.copy(
                        remainingSelfKnowledgeCards = selfKnowledge,
                        remainingUsKnowledgeCards = usKnowledge,
                        remainingFunnyCards = funny,
                        remainingTaskCards = task
                    )
                }
            }
        }
    }

    fun onCardClicked() {

    }

    fun onCardSwipedOut() {

    }
}

enum class CardInteractionState {
    IN_STACK,
    FLIPPED_FULLSCREEN,
    SWIPING_OUT
}

data class GameUiState(
    val remainingMixedCards: List<Card> = emptyList(),
    val remainingSelfKnowledgeCards: List<Card> = emptyList(),
    val remainingUsKnowledgeCards: List<Card> = emptyList(),
    val remainingFunnyCards: List<Card> = emptyList(),
    val remainingTaskCards: List<Card> = emptyList(),
    val currentCardState: CardInteractionState = CardInteractionState.IN_STACK
) {
    fun copy(remainingMixedCards: List<Card>): GameUiState {
        return     GameUiState(
            remainingMixedCards = remainingMixedCards,
            remainingSelfKnowledgeCards = this.remainingSelfKnowledgeCards,
            remainingUsKnowledgeCards = this.remainingUsKnowledgeCards,
            remainingFunnyCards = this.remainingFunnyCards,
            remainingTaskCards = this.remainingTaskCards,
            currentCardState = this.currentCardState
        )
    }

    fun copy (
        remainingSelfKnowledgeCards: List<Card> = this.remainingSelfKnowledgeCards,
        remainingUsKnowledgeCards: List<Card> = this.remainingUsKnowledgeCards,
        remainingFunnyCards: List<Card> = this.remainingFunnyCards,
        remainingTaskCards: List<Card> = this.remainingTaskCards,
    ): GameUiState {
        return GameUiState(
            remainingMixedCards = this.remainingMixedCards,
            remainingSelfKnowledgeCards = remainingSelfKnowledgeCards,
            remainingUsKnowledgeCards = remainingUsKnowledgeCards,
            remainingFunnyCards = remainingFunnyCards,
            remainingTaskCards = remainingTaskCards,
            currentCardState = this.currentCardState
        )
    }
}