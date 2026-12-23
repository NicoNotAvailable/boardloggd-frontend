package de.thm.mni.boardloggd_frontend.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.api.game.GameData
import de.thm.mni.boardloggd_frontend.api.game.GameSummary
import de.thm.mni.boardloggd_frontend.api.game.SearchGameDetails
import de.thm.mni.boardloggd_frontend.domain.Game
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.GameCard

@Composable
fun MostPlayedCard(
    game: GameSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Most played Game",
) {
    val bottomShape = RoundedCornerShape(
        bottomStart = 48.dp, bottomEnd = 48.dp,
    )
    
    GameCard(
        game = game,
        onClick = onClick,
        coverShape = RoundedCornerShape(topStart = 60.dp, topEnd = 60.dp),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-1).dp)
                .clip(bottomShape)
                .background(MaterialTheme.colorScheme.background)
                .border(1.dp, MaterialTheme.colorScheme.primary, bottomShape)
                .padding(top = 10.dp, bottom = 16.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}