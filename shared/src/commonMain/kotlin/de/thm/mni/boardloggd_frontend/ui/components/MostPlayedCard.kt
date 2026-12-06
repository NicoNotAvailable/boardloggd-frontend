package de.thm.mni.boardloggd_frontend.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.domain.Game
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.GameCover

@Composable
fun MostPlayedCard(
    game: Game,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Most played Game",
) {
    GameCover(
        game = game,
        onClick = onClick,
        shape = RoundedCornerShape(
            topStart = 60.dp, topEnd = 60.dp,
            bottomStart = 48.dp, bottomEnd = 48.dp,
        ),
        modifier = modifier
            .aspectRatio(3f / 4.5f)
    ) {
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.85f))
                .padding(bottom = 4.dp)
        ) {
            HorizontalDivider(color = MaterialTheme.colorScheme.primary)
            Text(
                text = label,
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}