package de.thm.mni.boardloggd_frontend.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun GameDetailScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().safeContentPadding()) {
        Text("Spieldetail")
        Button(onClick = onBack) { Text("Zurück") }
    }
}