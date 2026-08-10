package com.mikolai.parkartya.ui.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mikolai.parkartya.domain.model.Card
import com.mikolai.parkartya.domain.model.CardTheme
import com.mikolai.parkartya.domain.model.GameMode
import com.mikolai.parkartya.domain.persistence.AppRepository
import com.mikolai.parkartya.domain.persistence.CardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cardRepository: CardRepository,
    private val appRepository: AppRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())

    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val mode = appRepository.getGameMode()
            val hasSeenTutorial = appRepository.getHasSeenTutorial()
            Timber.i("GameViewModel initialized with mode: ${mode.name}")
            initGameModeAndTutorial(mode, hasSeenTutorial)
            loadCards(mode)
        }
    }

    fun initGameModeAndTutorial(mode: GameMode, hasSeenTutorial: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                currentGameMode = mode,
                hasSeenTutorial = hasSeenTutorial
            )
        }
    }

    fun loadCards(mode: GameMode) {
        viewModelScope.launch {
            Timber.i("Loading cards for mode: ${mode.name}")
            if (mode == GameMode.SINGLE_DECK) {
                val mixedCards = cardRepository.getAllCards().shuffled()

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        remainingMixedCards = mixedCards
                    )
                }
            } else {
                val selfKnowledge = cardRepository.getCardsByTheme(CardTheme.SELF_KNOWLEDGE.name).shuffled()
                val usKnowledge = cardRepository.getCardsByTheme(CardTheme.US_KNOWLEDGE.name).shuffled()
                val funny = cardRepository.getCardsByTheme(CardTheme.FUNNY.name).shuffled()
                val task = cardRepository.getCardsByTheme(CardTheme.TASK.name).shuffled()

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        remainingSelfKnowledgeCards = selfKnowledge,
                        remainingUsKnowledgeCards = usKnowledge,
                        remainingFunnyCards = funny,
                        remainingTaskCards = task
                    )
                }
            }
        }
    }

    fun onCardClicked(type: CardDeckType) {
        _uiState.update { currentState ->
            Timber.i("Card clicked in deck: ${type.name}")
            val targetList = when (type) {
                CardDeckType.MIXED -> currentState.remainingMixedCards
                CardDeckType.SELF_KNOWLEDGE -> currentState.remainingSelfKnowledgeCards
                CardDeckType.US_KNOWLEDGE -> currentState.remainingUsKnowledgeCards
                CardDeckType.FUNNY -> currentState.remainingFunnyCards
                CardDeckType.TASK -> currentState.remainingTaskCards
            }

            val topCard = targetList.firstOrNull() ?: return@update currentState
            val remainingList = targetList.drop(1)

            val stateWithDeckUpdated = when (type) {
                CardDeckType.MIXED -> currentState.copy(remainingMixedCards = remainingList)
                CardDeckType.SELF_KNOWLEDGE -> currentState.copy(remainingSelfKnowledgeCards = remainingList)
                CardDeckType.US_KNOWLEDGE -> currentState.copy(remainingUsKnowledgeCards = remainingList)
                CardDeckType.FUNNY -> currentState.copy(remainingFunnyCards = remainingList)
                CardDeckType.TASK -> currentState.copy(remainingTaskCards = remainingList)
            }

            stateWithDeckUpdated.copy(
                flippedCard = topCard,
                currentCardState = CardInteractionState.FLIPPED_FULLSCREEN
            )
        }
    }

    fun dismissTutorial() {
        Timber.i("Dismissing tutorial")
        viewModelScope.launch {
            appRepository.setHasSeenTutorial(true)
            _uiState.update { currentState ->
                currentState.copy(
                    hasSeenTutorial = true
                )
            }
        }
    }

    fun swipeOutCurrentCard() {
        _uiState.update { currentState ->
            Timber.i("Swiping out current card")
            currentState.copy(
                currentCardState = CardInteractionState.SWIPING_OUT
            )
        }
    }

    fun onCardDismissed() {
        _uiState.update { currentState ->
            Timber.i("Card dismissed")
            currentState.copy(
                flippedCard = null,
                currentCardState = CardInteractionState.IN_STACK
            )
        }
    }
}

enum class CardInteractionState {
    IN_STACK,
    FLIPPED_FULLSCREEN,
    SWIPING_OUT
}

data class GameUiState(
    val isLoading: Boolean = true,
    val remainingMixedCards: List<Card> = emptyList(),
    val remainingSelfKnowledgeCards: List<Card> = emptyList(),
    val remainingUsKnowledgeCards: List<Card> = emptyList(),
    val remainingFunnyCards: List<Card> = emptyList(),
    val remainingTaskCards: List<Card> = emptyList(),
    val currentCardState: CardInteractionState = CardInteractionState.IN_STACK,
    val currentGameMode: GameMode = GameMode.SINGLE_DECK,
    val flippedCard: Card ? = null,
    val hasSeenTutorial: Boolean = false
) {
    val isGameOver: Boolean
        get() = when (currentGameMode) {
            GameMode.SINGLE_DECK -> remainingMixedCards.isEmpty()
            GameMode.MULTI_DECK -> remainingSelfKnowledgeCards.isEmpty() &&
                    remainingUsKnowledgeCards.isEmpty() &&
                    remainingFunnyCards.isEmpty() &&
                    remainingTaskCards.isEmpty()
        }
}