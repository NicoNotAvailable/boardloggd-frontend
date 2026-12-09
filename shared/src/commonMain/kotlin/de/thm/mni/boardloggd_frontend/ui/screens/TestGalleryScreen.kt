package de.thm.mni.boardloggd_frontend.ui.screens


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.data.sampleActivities
import de.thm.mni.boardloggd_frontend.data.sampleGames
import de.thm.mni.boardloggd_frontend.ui.components.FriendActivityCard
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.GameCard
import de.thm.mni.boardloggd_frontend.ui.components.ListedGameCard
import de.thm.mni.boardloggd_frontend.ui.components.MostPlayedCard
import androidx.compose.foundation.lazy.grid.items
import de.thm.mni.boardloggd_frontend.ui.components.PrimaryButton
import de.thm.mni.boardloggd_frontend.ui.components.SecondaryButton

@Composable
fun TestGalleryScreen() {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.fillMaxSize().safeContentPadding(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("GameCard", style = MaterialTheme.typography.labelSmall)
        }
        items(sampleGames, key = { "game_${it.id}" }) { game ->
            GameCard(game = game, onClick = { }) {
                Text(
                    text = game.name,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("FriendActivityCard", style = MaterialTheme.typography.labelSmall)
        }
        items(sampleActivities, key = { "activity_${it.id}" }) { activity ->
            FriendActivityCard(
                activity = activity,
                onGameClick = { },
                onProfileClick = { },
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("MostPlayedCard", style = MaterialTheme.typography.labelSmall)
        }
        items(sampleGames, key = { "most_${it.id}" }) { game ->
            MostPlayedCard(game = game, onClick = { })
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("ListedGameCard", style = MaterialTheme.typography.labelSmall)
        }
        items(sampleGames, key = { "listed_${it.id}" }) { game ->
            ListedGameCard(game = game, onGameClick = { })
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(label = "OK", onClick = { })
                PrimaryButton(label = "Speichern", onClick = { })
                PrimaryButton(label = "Ein langer Beschriftungstext", onClick = { })
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryButton(label = "OK", onClick = { })
                SecondaryButton(label = "Speichern", onClick = { })
                SecondaryButton(label = "Ein langer Beschriftungstext", onClick = { })
            }
        }


    }
}