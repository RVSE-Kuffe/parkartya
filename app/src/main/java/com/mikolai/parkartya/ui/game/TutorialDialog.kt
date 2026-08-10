package com.mikolai.parkartya.ui.game

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun TutorialDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onDismiss },
        title = {
            Text(text = "Hogyan játssz?")
        },
        text = {
            Text(text = "Válassz egy paklit a húzáshoz. Ha a kártya megjelent, kattints rá a kérdés elolvasásához. Húzd el bármelyik irányba a kártyát, ha végeztél!")
        },
        confirmButton = {
            TextButton(onClick = { onConfirm }) {
                Text("Megértettem")
            }
        }
    )
}