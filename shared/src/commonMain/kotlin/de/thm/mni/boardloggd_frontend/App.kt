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
import de.thm.mni.boardloggd_frontend.ui.themes.BoardLoggdTheme
import de.thm.mni.boardloggd_frontend.ui.screens.CardGalleryScreen
import org.koin.compose.KoinApplication
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import boardloggd_frontend.shared.generated.resources.Res
import boardloggd_frontend.shared.generated.resources.bg_board
import de.thm.mni.boardloggd_frontend.ui.components.Footer
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.KoinApplication

@Composable
@Preview
fun App() {
    KoinApplication(application = {modules(appModule)}) {
        BoardLoggdTheme {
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
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "gallery") {
                    composable("gallery") { CardGalleryScreen() }
                    composable ("feed") {
                        FriendActivityScreen(
                            activities = sampleActivities,
                            onGameClick = {navController.navigate("detail")},
                            onProfileClick = {},
                        )
                    }
                    composable("detail") {
                        GameDetailScreen(onBack = {navController.popBackStack()})
                Scaffold (
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    bottomBar = {
                        Footer(
                            onIconClick = { handleNavigation(it) },
                        )
                    }
                ) {
                    innerPadding ->
                    NavHost(navController = navController, startDestination = "gallery") {
                        composable("gallery") { CardGalleryScreen() }
                        composable ("feed") {
                            FriendActivityScreen(
                                activities = sampleActivities,
                                onGameClick = {navController.navigate("detail")},
                                onProfileClick = {},
                            )
                        }
                        composable("detail") {
                            GameDetailScreen(onBack = {navController.popBackStack()})
                        }
                    }
                }
            }
        }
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