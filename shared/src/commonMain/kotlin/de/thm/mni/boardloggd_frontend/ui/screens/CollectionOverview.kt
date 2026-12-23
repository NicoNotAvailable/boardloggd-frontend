package de.thm.mni.boardloggd_frontend.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.api.auth.AuthState
import de.thm.mni.boardloggd_frontend.api.collection.CollectionData
import de.thm.mni.boardloggd_frontend.api.collection.CollectionRepository
import de.thm.mni.boardloggd_frontend.api.collection.split
import de.thm.mni.boardloggd_frontend.api.toUserMessage
import de.thm.mni.boardloggd_frontend.api.user.UserRepository
import de.thm.mni.boardloggd_frontend.helperScripts.bounceClick
import de.thm.mni.boardloggd_frontend.helperScripts.staggeredEntrance
import de.thm.mni.boardloggd_frontend.ui.components.CollectionCardFull
import de.thm.mni.boardloggd_frontend.ui.components.PrimaryButton
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.TextInputDialog
import kotlinx.coroutines.CancellationException

@Composable
fun CollectionOverview(
    auth: AuthState,
    users: UserRepository,
    collections: CollectionRepository,
    onCreatedNew: (CollectionData) -> Unit,
    onCollectionClick: (CollectionData) -> Unit,
) {
    var all by remember { mutableStateOf<List<CollectionData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        errorMessage = null
        try {
            all = collections.getOwnCollections()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorMessage = e.toUserMessage()
        } finally {
            isLoading = false
        }
    }

    val split = remember(all) { all.split() }

    val state = when {
        isLoading -> 0
        errorMessage != null -> 1
        else -> 2
    }

    AnimatedContent(
        targetState = state,
        transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) },
        label = "collectionOverviewState"
    ) { s ->
        when (s) {
            0 -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            1 -> Box(
                Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            }

            else -> Box(Modifier.fillMaxSize().padding(horizontal = 36.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        "Collections",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Browse and manage your individual game \n" +
                                "collections! Display them or keep them a\n" +
                                "secret.",
                        Modifier.padding(horizontal = 12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth().staggeredEntrance(0),
                        horizontalAlignment = Alignment.End,
                    ) {
                        PrimaryButton(
                            onClick = { showCreateDialog = true },
                            label = "Create New!",
                            enabled = true
                        )
                    }

                    if (split.owned?.games?.isEmpty() == true) {
                        CollectionEntry(
                            collection = split.owned,
                            emptyHint = "No owned games yet. Tap to add some!",
                            onClick = { onCollectionClick(split.owned) }
                        )
                    } else {
                        split.owned?.let {
                            CollectionCardFull(
                                name = it.name,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { onCollectionClick(it) },
                                numOfGames = it.games.size.toString(),
                                imageUrl = if (it.games.isEmpty()) null else it.games[0].imageUrl
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))

                    if (split.favorites?.games?.isEmpty() == true) {
                        CollectionEntry(
                            collection = split.favorites,
                            emptyHint = "No favorited games yet. Tap to add some!",
                            onClick = { onCollectionClick(split.favorites) }
                        )
                    } else {
                        split.favorites?.let {
                            CollectionCardFull(
                                name = it.name,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { onCollectionClick(it) },
                                numOfGames = it.games.size.toString(),
                                imageUrl = if (it.games.isEmpty()) null else it.games[0].imageUrl
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    Text(
                        text = "Your own individually created collections!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (split.custom.isEmpty()) {
                        Text(
                            text = "You did not create any game collections yet! Go ahead!",
                            modifier = Modifier.bounceClick(pressedScale = 0.95f) {
                                showCreateDialog = true
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary,
                            textDecoration = TextDecoration.Underline,
                            textAlign = TextAlign.Start
                        )
                    } else {
                        split.custom.forEach { collection ->
                            if (collection.games.isEmpty()) {
                                CollectionEntry(
                                    collection = collection,
                                    emptyHint = "Collection ${collection.name} is empty for now. Tap to add games!",
                                    onClick = { onCollectionClick(collection) }
                                )
                            } else {
                                CollectionCardFull(
                                    name = collection.name,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { onCollectionClick(collection) },
                                    numOfGames = collection.games.size.toString(),
                                    imageUrl = if (collection.games.isEmpty()) null else collection.games[0].imageUrl
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        TextInputDialog(
            title = "New Collection",
            label = "Name",
            confirmLabel = "Create",
            emptyError = "Give your collection a name.",
            conflictMessage = "You already have a collection with this name.",
            onDismiss = { showCreateDialog = false },
            onConfirm = { name ->
                val created = collections.createCollection(name)
                showCreateDialog = false
                onCreatedNew(created)
            }
        )
    }
}

@Composable
private fun CollectionEntry(
    collection: CollectionData,
    emptyHint: String,
    onClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        CollectionCardFull(
            name = collection.name,
            modifier = Modifier.weight(4f),
            onClick = onClick,
            numOfGames = collection.games.size.toString(),
            imageUrl = if (collection.games.isEmpty()) null else collection.games[0].imageUrl
        )
        if (collection.games.isEmpty()) {
            Text(
                text = emptyHint,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.padding(horizontal = 12.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}