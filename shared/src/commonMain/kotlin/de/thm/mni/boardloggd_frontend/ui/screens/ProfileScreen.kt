package de.thm.mni.boardloggd_frontend.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.api.AuthState
import de.thm.mni.boardloggd_frontend.api.UserGetData
import de.thm.mni.boardloggd_frontend.domain.Game
import de.thm.mni.boardloggd_frontend.helperScripts.GenerateProfileText
import de.thm.mni.boardloggd_frontend.ui.components.CollectionCard
import de.thm.mni.boardloggd_frontend.ui.components.ListedGameCard
import de.thm.mni.boardloggd_frontend.ui.components.ProfilePicture
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.GameCard
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.GenreBubble
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.TextDivider

@Composable
fun ProfileScreen(auth: AuthState, onLoggedOut: () -> Unit) {
    val scope = rememberCoroutineScope()

    var user by remember { mutableStateOf<UserGetData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var favGames: List<Game> = emptyList();
    val profilePic: String? =
        if (user?.profilePicture != null) user?.profilePicture else "default.png"

    LaunchedEffect(Unit) {
        isLoading = true
        errorMessage = null
        try {
            user = auth.fetchOwnProfile()
            favGames = auth.fetchFavGames()
        } catch (e: Exception) {
            errorMessage = (e.message ?: "Profile could not be loaded") as String?
        } finally {
            isLoading = false
        }
    }

    when {
        isLoading -> {
            CircularProgressIndicator()
        }

        errorMessage != null -> {
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineMedium
            )
        }

        user != null -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalAlignment = Alignment.Start
            )
            {
                Row(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                    ) {
                        ProfilePicture(
                            profilePicture = profilePic,
                            modifier = Modifier,
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                    ) {
                        Text(
                            text = user!!.firstName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "@${user!!.username}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(
                            modifier = Modifier,
                            thickness = 4.dp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))

                        if (!user!!.profileText.isNullOrBlank()) {
                            Text(
                                text = user!!.profileText!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        } else {
                            Text(
                                text = GenerateProfileText(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                        ) {
                            Text(
                                text = "Since 1972", //todo: needs actual date
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "67 Friends", //todo: needs actual friends count
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share",
                                Modifier.size(54.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(
                    modifier = Modifier,
                    thickness = 8.dp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "67", //todo: needs actual games played count
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Games Played",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "123", //todo: needs actual sessions played count
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Sessions Played",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "Eternal Gooner Award    ", //todo: needs an actual "award"
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))

                TextDivider(
                    text = "Interests",
                    modifier = Modifier.padding(vertical = 16.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ){
                    GenreBubble(
                        text = "Waifu",
                    )
                    GenreBubble(
                        text = "Waifu",
                    )
                    GenreBubble(
                        text = "Waifu",
                    )
                    // todo: this needs to be dynamic
                }
                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalArrangement = Arrangement.Start
                ){
                    Text("Favorite Games",
                        modifier = Modifier.clickable(
                            enabled = true,
                            onClick = { println("to collection") }
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textDecoration = TextDecoration.Underline
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                   GameCard(
                       game = favGames[0],
                       onClick = {println("game")},

                   )
                    //todo: needs to be done dynamically
                }

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalArrangement = Arrangement.Start
                ){
                    Text("Collections",
                        modifier = Modifier.clickable(
                            enabled = true,
                            onClick = { println("to collection") }
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textDecoration = TextDecoration.Underline
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CollectionCard(
                        modifier = Modifier.fillMaxSize(),
                        onClick = { println("to collection") },
                        name = "Owned Games"
                    )
                    CollectionCard(
                        modifier = Modifier.fillMaxSize(),
                        onClick = { println("to collection") },
                        name = "Owned Games"
                    )
                    CollectionCard(
                        modifier = Modifier.fillMaxSize(),
                        onClick = { println("to collection") },
                        name = "Owned Games"
                    )
                    //todo: needs to be done dynamically
                }
            }
        }
    }

}