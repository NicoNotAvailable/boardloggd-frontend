package de.thm.mni.boardloggd_frontend.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import de.thm.mni.boardloggd_frontend.api.collection.split
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import de.thm.mni.boardloggd_frontend.api.user.UserGetData
import de.thm.mni.boardloggd_frontend.api.user.UserRepository
import de.thm.mni.boardloggd_frontend.helperScripts.GenerateProfileText
import de.thm.mni.boardloggd_frontend.ui.components.CollectionCard
import de.thm.mni.boardloggd_frontend.ui.components.CollectionCardFull
import de.thm.mni.boardloggd_frontend.ui.components.ProfilePicture
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.GameCard
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.GenreBubble
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.TextDivider
import kotlin.collections.emptyList

@Composable
fun ProfileScreen(
    auth: AuthState,
    users: UserRepository,
    collections: CollectionRepository,
    onCollectionClick: () -> Unit,
    onSingleCollectionClick: (CollectionData) -> Unit,
) {
    var user by remember { mutableStateOf<UserGetData?>(null) }
    var fullCollectionList by remember { mutableStateOf<List<CollectionData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        errorMessage = null
        try {
            user = users.fetchOwnProfile()
            fullCollectionList = collections.getOwnCollections()
        } catch (e: Exception) {
            println("PROFILE FAILED: $e")
            errorMessage = e.message ?: "Profile could not be loaded"
        } finally {
            isLoading = false
        }
    }

    val profile = user
    val split = remember(fullCollectionList) { fullCollectionList.split() }


    when {
        isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        errorMessage != null -> Box(
            Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = errorMessage!!,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        }

        profile != null -> ProfileContent(
            profile, split.favorites, split.owned, split.custom,
            onCollectionClick = { onCollectionClick() },
            onSingleCollectionClick2 = { collection -> onSingleCollectionClick(collection) }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileContent(
    user: UserGetData,
    favGames: CollectionData?,
    ownedGames: CollectionData?,
    collections: List<CollectionData>,
    onCollectionClick: () -> Unit,
    onSingleCollectionClick2: (CollectionData) -> Unit,
) {
    val interests = listOf("Farming", "Farming", "Farming") // todo: this needs to be dynamic
    val shownCollections = collections.take(4)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfilePicture(
                    profilePicture = user.profilePicture,
                    modifier = Modifier.size(128.dp),
                )
                Text(
                    "Since 1972", // todo: needs actual date
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "67 Friends", // todo: needs actual friends count
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Column(modifier = Modifier.weight(1f).padding(top = 8.dp)) {
                Text(
                    text = user.firstName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "@${user.username}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = user.profileText?.takeIf { it.isNotBlank() } ?: GenerateProfileText(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Bottom,
            ) {
                Icon(
                    Icons.Outlined.Share,
                    contentDescription = "Share",
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.onSurface)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatItem(
                "67",
                "Games played",
                Modifier.weight(1f)
            )        // todo: needs actual games played count
            StatItem(
                "123",
                "Sessions played",
                Modifier.weight(1f)
            )    // todo: needs actual sessions played count
            Text(
                text = "Eternal 2nd Place Award",                       // todo: needs an actual "award"
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }

        TextDivider(text = "Interests", modifier = Modifier.fillMaxWidth())
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            interests.forEach { GenreBubble(text = it) }
        }

        Spacer(Modifier.height(12.dp))
        val favoriteGames = favGames?.games.orEmpty()
        SectionLabel("Favorite Games") {
            if (favGames != null) {
                onSingleCollectionClick2(favGames)
            }
        }
        if (favoriteGames.isEmpty()) {
            Text(
                text = "You have not picked any favorites yet",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                favoriteGames.take(6).chunked(3).forEach { rowGames ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowGames.forEach { game ->
                            GameCard(
                                game = game,
                                onClick = { println("game") }, // todo: navigate to game detail
                                modifier = Modifier.weight(1f),
                                footer = {
                                    Text(
                                        text = game.name,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            )
                        }
                        repeat(3 - rowGames.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionLabel("Collections") { onCollectionClick() }
        val owned = ownedGames?.takeIf { it.games.isNotEmpty() }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (owned == null && collections.isEmpty()) {
                Text(
                    text = "You have not created any Collections yet",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            } else {
                owned?.let {
                    CollectionCardFull(
                        name = it.name,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onSingleCollectionClick2(it) },
                        numOfGames = it.games.size.toString(),
                        imageUrl = if (it.games.isEmpty()) null else it.games[0].imageUrl
                    )
                }
                Spacer(Modifier.height(12.dp))

                if (collections.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        shownCollections.forEach { collection ->
                            CollectionCard(
                                modifier = Modifier.weight(9f),
                                onClick = { onSingleCollectionClick2(collection) },
                                name = collection.name,
                                imageUrl = if (collection.games.isEmpty()) null else collection.games[0].imageUrl
                            )
                        }
                        repeat(4 - shownCollections.size) { Spacer(Modifier.weight(1.5f)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatItem(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SectionLabel(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        modifier = Modifier.clickable(onClick = onClick),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
        textDecoration = TextDecoration.Underline,
    )
}