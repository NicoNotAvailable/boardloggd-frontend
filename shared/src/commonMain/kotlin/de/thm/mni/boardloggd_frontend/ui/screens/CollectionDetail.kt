package de.thm.mni.boardloggd_frontend.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.api.auth.AuthState
import de.thm.mni.boardloggd_frontend.api.collection.CollectionData
import de.thm.mni.boardloggd_frontend.api.collection.CollectionRepository
import de.thm.mni.boardloggd_frontend.api.collection.isSystemCollection
import de.thm.mni.boardloggd_frontend.api.game.GameRepository
import de.thm.mni.boardloggd_frontend.api.game.SearchGameDetails
import de.thm.mni.boardloggd_frontend.api.game.SearchGameName
import de.thm.mni.boardloggd_frontend.api.toUserMessage
import de.thm.mni.boardloggd_frontend.helperScripts.AnimatedErrorText
import de.thm.mni.boardloggd_frontend.helperScripts.bounceClick
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.GameCard
import de.thm.mni.boardloggd_frontend.ui.components.PrimaryButton
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.SearchPickerDialog
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.TextInputDialog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.*

@Composable
fun CollectionDetail(
    auth: AuthState,
    collections: CollectionRepository,
    games: GameRepository,
    collection: CollectionData,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var current by remember(collection.id) { mutableStateOf(collection) }
    var isBusy by remember { mutableStateOf(false) }
    var actionError by remember { mutableStateOf<String?>(null) }
    var showAddGameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showDeletePopup by remember { mutableStateOf(false) }

    var gameDetails by remember { mutableStateOf<Map<String, SearchGameDetails>>(emptyMap()) }

    fun loadDetails(picked: SearchGameName) {
        scope.launch {
            try {
                val matches = games.searchGameDetails(picked.name)
                val match = matches.firstOrNull { it.bggId == picked.BGGId }
                    ?: matches.firstOrNull()
                    ?: return@launch
                gameDetails = gameDetails + (picked.BGGId to match)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                actionError = e.toUserMessage()
            }
        }
    }

    fun runAction(block: suspend () -> Unit) {
        scope.launch {
            isBusy = true
            actionError = null
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                actionError = e.toUserMessage()
            } finally {
                isBusy = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 36.dp)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "← Back",
            modifier = Modifier.bounceClick(pressedScale = 0.95f) { onBack() },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline
        )
        Text(
            text = current.name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "${current.games.size} games",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            PrimaryButton(
                onClick = { showAddGameDialog = true },
                label = "Add Game",
                enabled = !isBusy
            )
            if (!current.isSystemCollection) {
                TextButton(onClick = { showDeleteDialog = true }, enabled = !isBusy) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        AnimatedErrorText(actionError)

        Spacer(Modifier.height(24.dp))

        if (current.games.isEmpty()) {
            Text(
                text = "No games in this collection yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                gameDetails.entries.toList().chunked(3).forEach { rowGames ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowGames.forEach { (bggId, game) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .pointerInput(Unit){
                                        detectTapGestures(
                                            onLongPress = {
                                                showDeletePopup = true
                                            }
                                        )
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                GameCard(
                                    game = game,
                                    onClick = { println("game") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            DropdownMenu(
                                expanded = showDeletePopup,
                                onDismissRequest = {
                                    showDeletePopup = false
                                }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Remove",
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        showDeletePopup = false
                                        runAction {
                                            current = collections.removeGameFromCollection(
                                                current.id,
                                                bggId
                                            )
                                            gameDetails = gameDetails - bggId
                                        }
                                    },
                                    enabled = !isBusy
                                )
                            }
                        }
                        repeat(3 - rowGames.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }

    if (showAddGameDialog) {
        SearchPickerDialog<SearchGameName>(
            title = "Add Game",
            label = "Search by name",
            supportingText = "Stop typing for a second to search",
            search = { query -> games.searchGameByName(query) },
            itemTitle = { it.name },
            itemTrailing = { it.publishedAt },
            conflictMessage = "This game is already in the collection.",
            onDismiss = { showAddGameDialog = false },
            onSelect = { picked ->
                current = collections.addGameToCollection(current.id, picked.BGGId)
                showAddGameDialog = false
                loadDetails(picked)
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete collection?") },
            text = { Text("\"${current.name}\" will be deleted. This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        runAction {
                            collections.deleteCollection(current.id)
                            onBack()
                        }
                    }
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}