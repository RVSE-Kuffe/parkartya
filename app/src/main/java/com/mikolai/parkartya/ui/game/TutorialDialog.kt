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
            Text(text = "Szia Petra! Most nemrég dobtam össze ezt a játékot, remélem tetszeni fog. " +
                    "Béta verzióban tart még, építő jellegű kritikűt szívesen elfogadok." +
                    "Válassz egy paklit a húzáshoz. Ha a kártya megjelent, tappolj rá a kérdés elolvasásához. " +
                    "Húzd el bármelyik irányba a kártyát, vagy tappolj rá ha végeztél!" +
                    "Játékmódot a bal felső sarokban lévő beállítások menüben tudsz választani.")
        },
        confirmButton = {
            TextButton(onClick = { onConfirm }) {
                Text("Megértettem")
            }
        }
    )
}