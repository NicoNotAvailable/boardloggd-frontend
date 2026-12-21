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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import de.thm.mni.boardloggd_frontend.ui.components.CollectionCard
import de.thm.mni.boardloggd_frontend.ui.components.Input
import de.thm.mni.boardloggd_frontend.ui.components.SearchField

@Composable
fun TestGalleryScreen() {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 40.dp, end = 40.dp, top = 8.dp, bottom = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("GameCard", style = MaterialTheme.typography.labelSmall)
        }
        items(sampleGames, key = { "game_${it.bggId}" }) { game ->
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
        items(sampleGames, key = { "most_${it.bggId}" }) { game ->
            MostPlayedCard(game = game, onClick = { })
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("ListedGameCard", style = MaterialTheme.typography.labelSmall)
        }
        items(sampleGames, key = { "listed_${it.bggId}" }) { game ->
            ListedGameCard(game = game, onGameClick = { })
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("SearchField", style = MaterialTheme.typography.labelSmall)
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            SearchField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                onSearch = { },
            )
        }
        item {
            Input(
                value = firstName,
                placeholder = "First Name",
                onValueChange = { firstName = it },
            )
        }
        item {
            Input(
                value = lastName,
                placeholder = "Last Name",
                onValueChange = { lastName = it },
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("CollectionCard", style = MaterialTheme.typography.labelSmall)
        }
        item {
            CollectionCard(name = "Gauner Collection", onClick = { })
        }
        item {
            CollectionCard(name = "Favoriten", onClick = { })
        }
    }
}