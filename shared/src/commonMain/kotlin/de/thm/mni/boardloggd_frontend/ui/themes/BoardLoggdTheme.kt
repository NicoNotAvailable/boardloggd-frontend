package de.thm.mni.boardloggd_frontend.ui.themes

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import boardloggd_frontend.shared.generated.resources.Res
import boardloggd_frontend.shared.generated.resources.bonanova_bold
import boardloggd_frontend.shared.generated.resources.bonanova_italic
import boardloggd_frontend.shared.generated.resources.bonanova_regular
import boardloggd_frontend.shared.generated.resources.inria_bold
import boardloggd_frontend.shared.generated.resources.inria_italic
import boardloggd_frontend.shared.generated.resources.inria_regular
import org.jetbrains.compose.resources.Font

private val BoardLoggdColors = darkColorScheme(
    surface = Color(0xff140d0b),
    surfaceVariant = Color(0xff301713),
    primary = Color(0xffc89a5e),
    onBackground = Color(0xff7b4823),
    onSurface = Color(0xffe4cfab),
)

@Composable
fun rememberBoardLoggdTypography(): Typography {
    val highlightFont = FontFamily(
        Font(Res.font.bonanova_regular, FontWeight.Normal, FontStyle.Normal),
        Font(Res.font.bonanova_italic, FontWeight.Normal, FontStyle.Italic),
        Font(Res.font.bonanova_bold, FontWeight.Bold, FontStyle.Normal)
    )

    val textFont = FontFamily(
        Font(Res.font.inria_regular, FontWeight.Normal, FontStyle.Normal),
        Font(Res.font.inria_italic, FontWeight.Normal, FontStyle.Italic),
        Font(Res.font.inria_bold, FontWeight.Bold, FontStyle.Normal)
    )

    val defaultTypography = Typography()
    return Typography(
        displayLarge = defaultTypography.displayLarge.copy(fontFamily = highlightFont),
        displayMedium = defaultTypography.displayMedium.copy(fontFamily = highlightFont),
        displaySmall = defaultTypography.displaySmall.copy(fontFamily = highlightFont),
        headlineLarge = defaultTypography.headlineLarge.copy(fontFamily = highlightFont),
        headlineMedium = defaultTypography.headlineMedium.copy(fontFamily = highlightFont),
        headlineSmall = defaultTypography.headlineSmall.copy(fontFamily = highlightFont),
        titleLarge = defaultTypography.titleLarge.copy(fontFamily = highlightFont),
        titleMedium = defaultTypography.titleMedium.copy(fontFamily = highlightFont),
        titleSmall = defaultTypography.titleSmall.copy(fontFamily = highlightFont),
        bodyLarge = defaultTypography.bodyLarge.copy(fontFamily = textFont),
        bodyMedium = defaultTypography.bodyMedium.copy(fontFamily = textFont),
        bodySmall = defaultTypography.bodySmall.copy(fontFamily = textFont),
        labelLarge = defaultTypography.labelLarge.copy(
            fontFamily = highlightFont,
            fontWeight = FontWeight.Normal,
        ),
        labelMedium = defaultTypography.labelMedium.copy(fontFamily = textFont),
        labelSmall = defaultTypography.labelSmall.copy(fontFamily = textFont),
    )
}

@Composable
fun BoardLoggdTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BoardLoggdColors,
        typography = rememberBoardLoggdTypography(),
        content = content
    )
}
