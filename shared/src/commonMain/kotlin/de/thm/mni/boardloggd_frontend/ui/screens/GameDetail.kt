package de.thm.mni.boardloggd_frontend.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.domain.Game
import de.thm.mni.boardloggd_frontend.ui.components.Input
import de.thm.mni.boardloggd_frontend.ui.components.ProfilePicture
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.InterestsSelector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import de.thm.mni.boardloggd_frontend.helperScripts.GenerateProfileText
import de.thm.mni.boardloggd_frontend.ui.components.FrontPageItem
import de.thm.mni.boardloggd_frontend.ui.components.FrontPageNav
import kotlinx.coroutines.launch
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import de.thm.mni.boardloggd_frontend.api.auth.AuthState
import de.thm.mni.boardloggd_frontend.api.collection.CollectionRepository
import de.thm.mni.boardloggd_frontend.api.game.FullGameDetail
import de.thm.mni.boardloggd_frontend.api.game.GameRepository
import de.thm.mni.boardloggd_frontend.api.game.GameSummary
import de.thm.mni.boardloggd_frontend.api.toUserMessage
import de.thm.mni.boardloggd_frontend.api.user.ChangePasswordRequest
import de.thm.mni.boardloggd_frontend.api.user.EditUserData
import de.thm.mni.boardloggd_frontend.api.user.UserEditData
import de.thm.mni.boardloggd_frontend.api.user.UserRepository
import de.thm.mni.boardloggd_frontend.helperScripts.AnimatedErrorText
import de.thm.mni.boardloggd_frontend.helperScripts.EditableAvatar
import de.thm.mni.boardloggd_frontend.helperScripts.bounceClick
import de.thm.mni.boardloggd_frontend.helperScripts.shake
import de.thm.mni.boardloggd_frontend.helperScripts.staggeredEntrance
import de.thm.mni.boardloggd_frontend.ui.components.ListedGameCard
import de.thm.mni.boardloggd_frontend.ui.components.PrimaryButton
import io.ktor.utils.io.CancellationException


@Composable
fun GameDetail(
    auth: AuthState,
    users: UserRepository,
    games: GameRepository,
    collections: CollectionRepository,
    gameInternalId: String,
) {
    val scope = rememberCoroutineScope()
    var game by remember { mutableStateOf<FullGameDetail?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }


    LaunchedEffect(Unit) {
        isLoading = true
        errorMessage = null
        try {
            game = games.getFullGameDetail(gameInternalId)
        } catch (e: Exception) {
            println("GAME FAILED: $e")
            errorMessage = e.message ?: "Game could not be loaded"
        } finally {
            isLoading = false
        }
    }

    val state = when {
        isLoading -> 0
        errorMessage != null -> 1
        else -> 2
    }

    AnimatedContent(
        targetState = state,
        transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) },
        label = "profileState"
    )
    { s ->
        when (s) {
            0 -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            1 -> {
                Box(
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
            }

            else ->  {
                Box(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 36.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(2f)
                        ) {
                            AsyncImage(
                                model = game?.imageUrl,
                                contentDescription = game?.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().staggeredEntrance(0).border(2.dp, MaterialTheme.colorScheme.onSurface)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 8.dp
                                ).staggeredEntrance(1),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = game!!.name,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.headlineLarge,
                                textAlign = TextAlign.Center
                            )

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth().staggeredEntrance(2),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Text(
                                    text = "Min. ${game!!.minPlayerCount.toString()} Players",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Text(
                                    text = "Max ${game!!.maxPlayerCount.toString()} Players",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelLarge,
                                )

                            }

                            Spacer(Modifier.height(24.dp))

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.onSurface,
                                thickness = 2.dp
                            )

                            Spacer(Modifier.height(24.dp))

                            Row(
                                modifier = Modifier.staggeredEntrance(3),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                game!!.genres.forEach { genre ->
                                    Surface(
                                        shape = MaterialTheme.shapes.large,
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(text = genre.name, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.staggeredEntrance(4),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                game!!.tags.forEach { tag ->
                                    Surface(
                                        shape = MaterialTheme.shapes.large,
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(text = tag.name, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(24.dp))

                            Row(
                                modifier = Modifier.staggeredEntrance(5),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PrimaryButton(
                                    onClick = {println("add to collection, needs selection screen")}, //todo
                                    label = "Add To Collection",
                                    enabled = true
                                )
                                PrimaryButton(
                                    onClick = {println("add to logs, needs sessions")}, //todo
                                    label = "I played this!",
                                    enabled = true
                                )
                            }
                            Spacer(Modifier.height(32.dp))

                            //todo this shit is too much for today
                        }
                    }

                }
            }
        }

    }

}


