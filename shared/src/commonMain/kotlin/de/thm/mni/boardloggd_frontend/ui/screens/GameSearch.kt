package de.thm.mni.boardloggd_frontend.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.api.auth.AuthState
import de.thm.mni.boardloggd_frontend.api.collection.CollectionRepository
import de.thm.mni.boardloggd_frontend.api.game.GameRepository
import de.thm.mni.boardloggd_frontend.api.game.SearchGameDetails
import de.thm.mni.boardloggd_frontend.api.toUserMessage
import de.thm.mni.boardloggd_frontend.api.user.UserRepository
import de.thm.mni.boardloggd_frontend.helperScripts.AnimatedErrorText
import de.thm.mni.boardloggd_frontend.helperScripts.staggeredEntrance
import de.thm.mni.boardloggd_frontend.ui.components.ListedGameCardFromBGG
import de.thm.mni.boardloggd_frontend.ui.components.SearchField
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

private const val SEARCH_DEBOUNCE_MS = 1000L
private const val MIN_QUERY_LENGTH = 2

@Composable
fun GameSearch(
    auth: AuthState,
    collections: CollectionRepository,
    games: GameRepository,
    users: UserRepository,
    onGameClick: (SearchGameDetails) -> Unit = {},
) {
    var query by remember { mutableStateOf("") }
    var submittedQuery by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<SearchGameDetails>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(query) {
        delay(SEARCH_DEBOUNCE_MS)
        submittedQuery = query.trim()
    }

    LaunchedEffect(submittedQuery) {
        if (submittedQuery.length < MIN_QUERY_LENGTH) {
            results = emptyList()
            searchError = null
            isSearching = false
            return@LaunchedEffect
        }
        isSearching = true
        searchError = null
        try {
            results = games.searchGameDetails(submittedQuery)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            results = emptyList()
            searchError = e.toUserMessage()
        } finally {
            isSearching = false
        }
    }

    Box(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SearchField(
                value = query,
                onValueChange = { query = it },
                onSearch = { submittedQuery = query.trim() },
                modifier = Modifier.staggeredEntrance(0),
            )
            Row(
                modifier = Modifier.fillMaxWidth().staggeredEntrance(1),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FilterBubble("Genres")
            }

            if (submittedQuery.isNotEmpty()) {
                Text(
                    modifier = Modifier.staggeredEntrance(2),
                    text = "Results for $submittedQuery",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            AnimatedErrorText(searchError)

            if (isSearching) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            if (results.isEmpty() && !isSearching && searchError == null) {
                Text(
                    modifier = Modifier.staggeredEntrance(3),
                    text = if (submittedQuery.length >= MIN_QUERY_LENGTH)
                        "No games found for \"$submittedQuery\"."
                    else
                        "Try Searching for a name! Or use the filters instead uwu",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                results.chunked(2).forEachIndexed { rowIndex, rowGames ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowGames.forEach { game ->
                            key(game.bggId) {
                                Box(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    ListedGameCardFromBGG(
                                        game = game,
                                        onGameClick = { onGameClick(game) },
                                        modifier = Modifier.fillMaxWidth()
                                            .staggeredEntrance(minOf(4 + rowIndex, 10))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterBubble(
    label: String,
) {

}