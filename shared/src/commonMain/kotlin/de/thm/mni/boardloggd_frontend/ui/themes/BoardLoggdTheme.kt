package de.thm.mni.boardloggd_frontend.ui.themes

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BoardLoggdColors = darkColorScheme(
    surface = Color(0xFF2A1C10),
    surfaceVariant = Color(0xFF3A2614),
    primary = Color(0xFFC9923F),
    onBackground = Color(0xFFC9923F),
    onSurface = Color(0xFFC9923F),
)

@Composable
fun BoardLoggdTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = BoardLoggdColors, content = content)
}