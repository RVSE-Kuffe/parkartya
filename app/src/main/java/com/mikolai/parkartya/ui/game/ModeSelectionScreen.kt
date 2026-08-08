package com.mikolai.parkartya.ui.game

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import com.mikolai.parkartya.domain.model.GameMode

@Composable
fun ModeSelectionScreen(
    onModeSelected: (String) -> Unit,
    viewModel: ModeSelectionViewModel = hiltViewModel()
) {

    Button(onClick = {
        viewModel.selectMode(GameMode.MULTI_DECK) { modeId ->
            onModeSelected(modeId)
        }
    }) {
        Text("Több paklis mód")
    }
}