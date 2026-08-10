package com.mikolai.parkartya.ui.game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.mikolai.parkartya.domain.model.Card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mikolai.parkartya.domain.model.GameMode

@Composable
fun GameScreen(
    viewModel: GameViewModel = hiltViewModel(),
    onNavigateToSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator()
        } else if (uiState.isGameOver) {
            Text(
                text = "Vége a játéknak!",
                style = MaterialTheme.typography.headlineMedium
            )
        } else if (uiState.currentCardState == CardInteractionState.FLIPPED_FULLSCREEN
            || uiState.currentCardState == CardInteractionState.SWIPING_OUT) {
            FullscreenCardView(
                card = uiState.flippedCard!!,
                interactionState = uiState.currentCardState,
                onClick = { viewModel.swipeOutCurrentCard() },
                onDismissed = { viewModel.onCardDismissed() }
            )
        } else {
            when (uiState.currentGameMode) {
                GameMode.SINGLE_DECK -> SingleDeckScreen(
                    uiState = uiState,
                    onCardClick = { viewModel.onCardClicked(CardDeckType.MIXED) }
                )
                GameMode.MULTI_DECK -> MultiDeckScreen(
                    uiState = uiState,
                    onCardClick = { type -> viewModel.onCardClicked(type) }
                )
            }
        }
        IconButton(
            onClick = onNavigateToSettings,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.Settings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground
            )
        }

        if(!uiState.hasSeenTutorial) {
            TutorialDialog(
                onDismiss = { viewModel.dismissTutorial() },
                onConfirm = { viewModel.dismissTutorial() }
            )
        }
    }
}

@Composable
fun SingleDeckScreen(
    uiState: GameUiState,
    onCardClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
    ) {
        CardStack(
            cards = uiState.remainingMixedCards,
            deckColor = Color(0xFF673AB7),
            deckName = "Kevert Pakli",
            onCardClick = onCardClick
        )
    }
}

@Composable
fun MultiDeckScreen(
    uiState: GameUiState,
    onCardClick: (CardDeckType) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(8.dp)
            ) {
                CardStack(
                    cards = uiState.remainingSelfKnowledgeCards,
                    deckColor = Color(0xFF2196F3),
                    deckName = "Önismeret",
                    onCardClick = { onCardClick(CardDeckType.SELF_KNOWLEDGE) }
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(8.dp)
            ) {
                CardStack(
                    cards = uiState.remainingUsKnowledgeCards,
                    deckColor = Color(0xFFE91E63),
                    deckName = "Mi-ismeret",
                    onCardClick = { onCardClick(CardDeckType.US_KNOWLEDGE) }
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(8.dp)
            ) {
                CardStack(
                    cards = uiState.remainingFunnyCards,
                    deckColor = Color(0xFFFFC107),
                    deckName = "Vicces",
                    onCardClick = { onCardClick(CardDeckType.FUNNY) }
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(8.dp)
            ) {
                CardStack(
                    cards = uiState.remainingTaskCards,
                    deckColor = Color(0xFF4CAF50),
                    deckName = "Feladat",
                    onCardClick = { onCardClick(CardDeckType.TASK) }
                )
            }
        }
    }
}

@Composable
fun CardStack(
    cards: List<Card>,
    deckColor: Color,
    deckName: String,
    onCardClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (cards.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.dp, Color.LightGray, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Elfogyott",
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onCardClick() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = deckColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = deckName,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }
    }
}