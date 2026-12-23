package de.thm.mni.boardloggd_frontend.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.api.auth.AuthState
import de.thm.mni.boardloggd_frontend.api.collection.CollectionRepository
import de.thm.mni.boardloggd_frontend.api.game.GameRepository
import de.thm.mni.boardloggd_frontend.api.game.GameSummary
import de.thm.mni.boardloggd_frontend.api.game.GenreData
import de.thm.mni.boardloggd_frontend.api.game.SearchGameDetails
import de.thm.mni.boardloggd_frontend.api.game.TagData
import de.thm.mni.boardloggd_frontend.api.toUserMessage
import de.thm.mni.boardloggd_frontend.api.user.UserRepository
import de.thm.mni.boardloggd_frontend.helperScripts.AnimatedErrorText
import de.thm.mni.boardloggd_frontend.helperScripts.bounceClick
import de.thm.mni.boardloggd_frontend.helperScripts.staggeredEntrance
import de.thm.mni.boardloggd_frontend.ui.components.ListedGameCard
import de.thm.mni.boardloggd_frontend.ui.components.ListedGameCardFromBGG
import de.thm.mni.boardloggd_frontend.ui.components.SearchField
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val SEARCH_DEBOUNCE_MS = 1000L
private const val MIN_QUERY_LENGTH = 2

private data class GameFilters(
    val genres: Set<String> = emptySet(),
    val tags: Set<String> = emptySet(),
    val players: Int = 0,
) {
    val isEmpty: Boolean get() = genres.isEmpty() && tags.isEmpty() && players == 0
}

private sealed interface GameRequest {
    object None : GameRequest
    data class Search(val query: String) : GameRequest
    data class Filter(val filters: GameFilters) : GameRequest
}

private sealed interface GameListItem {
    val key: String

    class FromBgg(val game: SearchGameDetails) : GameListItem {
        override val key: String = game.bggId
    }

    class Internal(val game: GameSummary) : GameListItem {
        override val key: String = game.id
    }
}

@Composable
fun GameSearch(
    auth: AuthState,
    collections: CollectionRepository,
    games: GameRepository,
    users: UserRepository,
    onOwnGameClick: (GameSummary) -> Unit = {},
) {
    var query by remember { mutableStateOf("") }
    var submittedQuery by remember { mutableStateOf("") }

    var draft by remember { mutableStateOf(GameFilters()) }
    var filters by remember { mutableStateOf(GameFilters()) }
    var genres by remember { mutableStateOf<List<GenreData>>(emptyList()) }
    var tags by remember { mutableStateOf<List<TagData>>(emptyList()) }
    var genreExpanded by remember { mutableStateOf(false) }
    var tagExpanded by remember { mutableStateOf(false) }
    var playerExpanded by remember { mutableStateOf(false) }

    var listItems by remember { mutableStateOf<List<GameListItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var optionsError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val request = when {
        !filters.isEmpty -> GameRequest.Filter(filters)
        submittedQuery.length >= MIN_QUERY_LENGTH -> GameRequest.Search(submittedQuery)
        else -> GameRequest.None
    }

    fun applyFilters() {
        filters = draft
        if (!draft.isEmpty) {
            query = ""
            submittedQuery = ""
        }
    }

    LaunchedEffect(query) {
        delay(SEARCH_DEBOUNCE_MS)
        submittedQuery = query.trim()
    }

    LaunchedEffect(Unit) {
        try {
            genres = games.getAllGenres()
            tags = games.getAllTags()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            optionsError = e.toUserMessage()
        }
    }

    LaunchedEffect(request) {
        error = null
        listItems = emptyList()
        if (request == GameRequest.None) {
            isLoading = false
            return@LaunchedEffect
        }
        isLoading = true
        try {
            listItems = when (request) {
                is GameRequest.Search ->
                    games.searchGameDetails(request.query).map { GameListItem.FromBgg(it) }
                is GameRequest.Filter ->
                    loadFilteredGames(games, request.filters).map { GameListItem.Internal(it) }
                GameRequest.None -> emptyList()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            listItems = emptyList()
            error = e.toUserMessage()
        } finally {
            isLoading = false
        }
    }

    fun handleBGGGameClick(game: SearchGameDetails) {
        scope.launch {
            val fetchedGame: GameSummary = games.findGameByBggId(game.bggId)
            onOwnGameClick(fetchedGame)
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
                onValueChange = {
                    query = it
                    if (it.isNotBlank() && !filters.isEmpty) {
                        filters = GameFilters()
                        draft = GameFilters()
                    }
                },
                onSearch = { submittedQuery = query.trim() },
                modifier = Modifier.staggeredEntrance(0),
            )

            Row(
                modifier = Modifier.fillMaxWidth().staggeredEntrance(1),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterBubble(
                    label = bubbleLabel("Genres", filters.genres.size),
                    expanded = genreExpanded,
                    onExpandedChange = { genreExpanded = it },
                    onDismiss = { applyFilters() }
                ) {
                    genres.forEach { genre ->
                        CheckableMenuItem(
                            label = genre.name,
                            checked = genre.name in draft.genres,
                            onToggle = { draft = draft.copy(genres = draft.genres.toggle(genre.name)) }
                        )
                    }
                }

                FilterBubble(
                    label = bubbleLabel("Tags", filters.tags.size),
                    expanded = tagExpanded,
                    onExpandedChange = { tagExpanded = it },
                    onDismiss = { applyFilters() }
                ) {
                    tags.forEach { tag ->
                        CheckableMenuItem(
                            label = tag.name,
                            checked = tag.name in draft.tags,
                            onToggle = { draft = draft.copy(tags = draft.tags.toggle(tag.name)) }
                        )
                    }
                }

                FilterBubble(
                    label = if (filters.players == 0) "Players" else "Players (${filters.players})",
                    expanded = playerExpanded,
                    onExpandedChange = { playerExpanded = it },
                    onDismiss = { applyFilters() }
                ) {
                    Column(
                        modifier = Modifier.width(220.dp).padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(if (draft.players == 0) "Players: any" else "Players: ${draft.players}")
                        Slider(
                            value = draft.players.toFloat(),
                            onValueChange = { draft = draft.copy(players = it.roundToInt()) },
                            valueRange = 0f..10f,
                            steps = 9
                        )
                    }
                }
            }

            if (!filters.isEmpty) {
                Text(
                    text = "Clear filters",
                    modifier = Modifier.bounceClick(pressedScale = 0.95f) {
                        filters = GameFilters()
                        draft = GameFilters()
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline
                )
            }

            val header = when (request) {
                is GameRequest.Search -> "Results for \"${request.query}\""
                is GameRequest.Filter -> "Games matching your filters"
                GameRequest.None -> null
            }
            if (header != null) {
                Text(
                    modifier = Modifier.staggeredEntrance(2),
                    text = header,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            AnimatedErrorText(error ?: optionsError)

            if (isLoading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            if (listItems.isEmpty() && !isLoading && error == null) {
                Text(
                    modifier = Modifier.staggeredEntrance(3),
                    text = when (request) {
                        is GameRequest.Search -> "No games found for \"${request.query}\"."
                        is GameRequest.Filter -> "No games match these filters."
                        GameRequest.None -> "Try Searching for a name! Or use the filters instead uwu"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                listItems.chunked(2).forEachIndexed { rowIndex, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            key(item.key) {
                                Box(modifier = Modifier.weight(1f)) {
                                    val cardModifier = Modifier
                                        .fillMaxWidth()
                                        .staggeredEntrance(minOf(4 + rowIndex, 10))
                                    when (item) {
                                        is GameListItem.FromBgg -> ListedGameCardFromBGG(
                                            game = item.game,
                                            onGameClick = {
                                                handleBGGGameClick(item.game)
                                            },
                                            modifier = cardModifier
                                        )
                                        is GameListItem.Internal -> ListedGameCard(
                                            game = item.game,
                                            onGameClick = { onOwnGameClick(item.game) },
                                            modifier = cardModifier
                                        )
                                    }
                                }
                            }
                        }
                        repeat(2 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}


private suspend fun loadFilteredGames(games: GameRepository, f: GameFilters): List<GameSummary> {
    val groups = buildList<List<GameSummary>> {
        if (f.genres.isNotEmpty()) add(f.genres.flatMap { games.getGamesByGenre(it) })
        if (f.tags.isNotEmpty()) add(f.tags.flatMap { games.getGamesByTags(it) })
        if (f.players > 0) add(games.getGamesByPlayerCount(f.players))
    }
    if (groups.isEmpty()) return emptyList()

    val commonIds = groups
        .map { group -> group.map { it.id }.toSet() }
        .reduce { a, b -> a intersect b }

    return groups.first().distinctBy { it.id }.filter { it.id in commonIds }
}


private fun bubbleLabel(name: String, count: Int) = if (count == 0) name else "$name ($count)"

private fun Set<String>.toggle(value: String): Set<String> =
    if (value in this) this - value else this + value

@Composable
private fun CheckableMenuItem(label: String, checked: Boolean, onToggle: () -> Unit) {
    DropdownMenuItem(
        text = { Text(label) },
        leadingIcon = { Checkbox(checked = checked, onCheckedChange = null) },
        onClick = onToggle
    )
}

@Composable
fun FilterBubble(
    label: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Box {
        Surface(
            modifier = Modifier.clickable { onExpandedChange(!expanded) },
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = label, style = MaterialTheme.typography.labelLarge)
                Text(text = if (expanded) "▲" else "▼", style = MaterialTheme.typography.labelSmall)
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                onDismiss()
                onExpandedChange(false)
            },
            content = content
        )
    }
}