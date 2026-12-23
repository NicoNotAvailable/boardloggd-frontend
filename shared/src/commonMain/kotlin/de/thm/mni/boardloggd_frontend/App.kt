package de.thm.mni.boardloggd_frontend

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import de.thm.mni.boardloggd_frontend.data.sampleActivities
import de.thm.mni.boardloggd_frontend.di.appModule
import de.thm.mni.boardloggd_frontend.ui.screens.FriendActivityScreen
import de.thm.mni.boardloggd_frontend.ui.screens.GameDetailScreen
import de.thm.mni.boardloggd_frontend.ui.screens.TestGalleryScreen
import de.thm.mni.boardloggd_frontend.ui.themes.BoardLoggdTheme
import org.koin.compose.KoinApplication
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Portrait
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Card
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import boardloggd_frontend.shared.generated.resources.Res
import boardloggd_frontend.shared.generated.resources.bg_board
import de.thm.mni.boardloggd_frontend.navigation.Routes
import de.thm.mni.boardloggd_frontend.ui.components.Footer
import de.thm.mni.boardloggd_frontend.ui.components.FrontPageItem
import de.thm.mni.boardloggd_frontend.ui.components.FrontPageNav
import kotlinx.coroutines.selects.select
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.KoinApplication
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import de.thm.mni.boardloggd_frontend.api.ApiContainer
import de.thm.mni.boardloggd_frontend.api.auth.AuthState
import de.thm.mni.boardloggd_frontend.api.collection.CollectionData
import de.thm.mni.boardloggd_frontend.api.game.GameSummary
import de.thm.mni.boardloggd_frontend.api.user.UserRepository
import de.thm.mni.boardloggd_frontend.domain.Game
import de.thm.mni.boardloggd_frontend.ui.screens.CollectionDetail
import de.thm.mni.boardloggd_frontend.ui.screens.CollectionOverview
import de.thm.mni.boardloggd_frontend.ui.screens.EditProfileScreen
import de.thm.mni.boardloggd_frontend.ui.screens.GameDetail
import de.thm.mni.boardloggd_frontend.ui.screens.GameSearch
import de.thm.mni.boardloggd_frontend.ui.screens.LoginScreen
import de.thm.mni.boardloggd_frontend.ui.screens.ProfileScreen
import de.thm.mni.boardloggd_frontend.ui.screens.RegisterScreen
import kotlin.collections.listOf

val frontPageItems = listOf(
    FrontPageItem(Routes.FEED, Icons.Outlined.Portrait, "Freunde-Aktivität"),
    FrontPageItem(Routes.GALLERY, Icons.Outlined.Inbox, "Some Games you might like"),
    FrontPageItem(Routes.GAMESEARCH, Icons.Outlined.Search, "Search"),
)

val  profileNavItems = listOf(
    FrontPageItem(Routes.EDITUSER, Icons.Outlined.ManageAccounts, "Edit Profile"),
)

private fun navItemsFor(route: String?): List<FrontPageItem> = when (route) {
    Routes.GALLERY, Routes.FEED, Routes.GAMESEARCH -> frontPageItems
    Routes.PROFILE -> profileNavItems
    else -> emptyList()
}

@Composable
@Preview
fun App() {
    val api = remember { ApiContainer() }
    var selectedCollection by remember { mutableStateOf<CollectionData?>(null) }
    var selectedGame by remember { mutableStateOf<GameSummary?>(null) }

    LaunchedEffect(Unit) { api.authState.restoreSession() }

    KoinApplication(application = { modules(appModule) }) {
        BoardLoggdTheme {
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route
            val loggedIn = api.authState.isLoggedIn
            LaunchedEffect(loggedIn) {
                if (!loggedIn && !api.authState.isRestoring) {
                    navController.navigate(Routes.LOGIN) { popUpTo(Routes.PROFILE) { inclusive = true } }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Image(
                    painter = painterResource(Res.drawable.bg_board),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )

                Scaffold(
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    bottomBar = {
                        Footer(
                            onIconClick = { route ->
                                val target = when {
                                    route == "home" -> Routes.GALLERY
                                    route == Routes.PROFILE && !api.authState.isLoggedIn -> Routes.LOGIN
                                    else -> route
                                }

                                navController.navigate(target) {
                                    popUpTo(Routes.GALLERY) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    Box(Modifier.fillMaxSize().padding(innerPadding)) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.GALLERY,
                        ) {
                            composable(Routes.GALLERY) {
                                TestGalleryScreen()
                            }
                            composable(Routes.FEED) {
                                FriendActivityScreen(
                                    activities = sampleActivities,
                                    onGameClick = { navController.navigate(Routes.DETAIL) },
                                    onProfileClick = {},
                                )
                            }
                            composable(Routes.DETAIL) {
                                GameDetailScreen(onBack = { navController.popBackStack() })
                            }
                            composable(Routes.GAMEDETAIL) {
                                GameDetail(
                                    auth = api.authState,
                                    users = api.userRepository,
                                    games = api.gameRepository,
                                    collections = api.collectionRepository,
                                    gameInternalId = selectedGame!!.id
                                )
                            }
                            composable(Routes.NEW_GAMES) { PlaceholderScreen("Neue Spiele") }
                            composable(Routes.GAMESEARCH) {
                                GameSearch(
                                    auth = api.authState,
                                    games = api.gameRepository,
                                    users = api.userRepository,
                                    collections = api.collectionRepository,
                                    onOwnGameClick = { gameSummary ->
                                        selectedGame = gameSummary
                                        navController.navigate(Routes.GAMEDETAIL)
                                    },
                                )
                            }
                            composable(Routes.LOGIN) {
                                LoginScreen(
                                    api.authState,
                                    onLoggedIn = {
                                        navController.navigate(Routes.PROFILE) { popUpTo(Routes.LOGIN) { inclusive = true } }
                                    },
                                    onGoToRegister = { navController.navigate(Routes.REGISTER) },
                                )
                            }
                            composable(Routes.REGISTER) {
                                RegisterScreen(
                                    api.authState,
                                    onRegistered = {
                                        navController.navigate(Routes.PROFILE) { popUpTo(Routes.LOGIN) { inclusive = true } }
                                    },
                                    onGoToLogin = { navController.popBackStack() },
                                )
                            }
                            composable(Routes.PROFILE) {
                                ProfileScreen(
                                    api.authState,
                                    api.userRepository,
                                    api.collectionRepository,
                                    onCollectionClick = {
                                        navController.navigate(Routes.COLLECTIONSOVERVIEW) {
                                            popUpTo(Routes.PROFILE) { inclusive = true }
                                        }
                                    },
                                    onSingleCollectionClick = { collection ->
                                        selectedCollection = collection
                                        navController.navigate(Routes.COLLECTIONDETAIL)
                                    }
                                )
                            }
                            composable(Routes.COLLECTIONSOVERVIEW) {
                                CollectionOverview(
                                    api.authState,
                                    api.userRepository,
                                    api.collectionRepository,
                                    onCreatedNew = { created ->
                                        selectedCollection = created
                                        navController.navigate(Routes.COLLECTIONDETAIL)
                                    },
                                    onCollectionClick = { collection ->
                                        selectedCollection = collection
                                        navController.navigate(Routes.COLLECTIONDETAIL)
                                    }
                                )
                            }
                            composable(Routes.COLLECTIONDETAIL) {
                                val collection = selectedCollection

                                if (collection != null) {
                                    CollectionDetail(
                                        collection = collection,
                                        auth = api.authState,
                                        collections = api.collectionRepository,
                                        games = api.gameRepository,
                                        onBack = {
                                            navController.popBackStack()
                                        }
                                    )
                                } else {
                                    Text("No collection selected")
                                }
                            }
                            composable(Routes.EDITUSER) {
                                EditProfileScreen(
                                    api.authState,
                                    api.userRepository,
                                    onLoggedOut = {
                                        navController.navigate(Routes.LOGIN) { popUpTo(Routes.PROFILE) { inclusive = true } }
                                    },
                                    onSaveChanges = {
                                        navController.popBackStack()
                                    },
                                    onDiscard =  {
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }
                        val navItems = navItemsFor(currentRoute)

                        if (navItems.isNotEmpty()) {
                            FrontPageNav(
                                items = navItems,
                                selectedRoute = currentRoute,
                                onSelect = { route ->
                                    if (route == Routes.EDITUSER) {
                                        navController.navigate(route)
                                    } else {
                                        navController.navigate(route) {
                                            popUpTo(Routes.GALLERY) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 10.dp, bottom = 96.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(title)
    }
}


fun handleNavigation(tab: String) {
    println("navigated to: ${tab}")
    // navController.navigate(tab) {
    //     popUpTo(navController.graph.startDestinationId) { saveState = true }
    //     launchSingleTop = true
    //     restoreState = true
    // }
}