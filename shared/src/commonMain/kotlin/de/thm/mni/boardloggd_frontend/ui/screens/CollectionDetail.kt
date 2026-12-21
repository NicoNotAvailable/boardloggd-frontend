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
import de.thm.mni.boardloggd_frontend.api.toUserMessage
import de.thm.mni.boardloggd_frontend.helperScripts.AnimatedErrorText
import de.thm.mni.boardloggd_frontend.helperScripts.bounceClick
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.GameCard
import de.thm.mni.boardloggd_frontend.ui.components.PrimaryButton
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.TextInputDialog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun CollectionDetail(
    auth: AuthState,
    collections: CollectionRepository,
    collection: CollectionData,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var current by remember(collection.id) { mutableStateOf(collection) }
    var isBusy by remember { mutableStateOf(false) }
    var actionError by remember { mutableStateOf<String?>(null) }
    var showAddGameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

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
                current.games.chunked(3).forEach { rowGames ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowGames.forEach { game ->
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                GameCard(
                                    game = game,
                                    onClick = { println("game") }, // todo: navigate to game detail
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "Remove",
                                    modifier = Modifier.bounceClick(
                                        enabled = !isBusy,
                                        pressedScale = 0.95f
                                    ) {
                                        runAction {
                                            current = collections.removeGameFromCollection(current.id, game.id)
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                    textDecoration = TextDecoration.Underline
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
        // todo: name picker once this exists
        TextInputDialog(
            title = "Add Game",
            label = "Game ID",
            confirmLabel = "Add",
            emptyError = "Enter a game ID.",
            supportingText = "Prototype: paste a game UUID",
            conflictMessage = "This game is already in the collection.",
            onDismiss = { showAddGameDialog = false },
            onConfirm = { gameId ->
                current = collections.addGameToCollection(current.id, gameId)
                showAddGameDialog = false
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