package com.mikolai.parkartya.ui.game

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun ModeSelectionScreen(onModeSelected: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = { onModeSelected(GAMEMODE_MIXED) }) {
            Text("Összes kártya")
        }
        Button(onClick = { onModeSelected(GAMEMODE_CATEGORIES) }) {
            Text("Kategóriák")
        }
    }
}