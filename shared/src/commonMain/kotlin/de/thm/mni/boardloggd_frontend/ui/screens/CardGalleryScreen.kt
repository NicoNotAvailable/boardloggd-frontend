package de.thm.mni.boardloggd_frontend.ui.screens


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.data.sampleActivities
import de.thm.mni.boardloggd_frontend.domain.Game
import de.thm.mni.boardloggd_frontend.ui.components.FriendActivityCard
import de.thm.mni.boardloggd_frontend.ui.components.GameCard
import de.thm.mni.boardloggd_frontend.ui.components.MostPlayedCard

@Composable
fun CardGalleryScreen() {
    val game = Game(id = "catan", name = "Catan", coverUrl = null)
    val activity = sampleActivities.first()

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.fillMaxSize().safeContentPadding(),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("GameCard", style = MaterialTheme.typography.labelSmall)
                GameCard(game = game, onClick = { }) {
                    Text(
                        text = game.name,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("FriendActivityCard", style = MaterialTheme.typography.labelSmall)
                FriendActivityCard(
                    activity = activity,
                    onGameClick = { },
                    onProfileClick = { },
                )
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("MostPlayedCard", style = MaterialTheme.typography.labelSmall)
                MostPlayedCard(game = game, onClick = { })
            }
        }
    }
}