package de.thm.mni.boardloggd_frontend

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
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

@Composable
@Preview
fun App() {
    KoinApplication(application = {modules(appModule)}) {
        BoardLoggdTheme {
            Surface(Modifier.fillMaxSize()) {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "gallery") {
                    composable("gallery") { TestGalleryScreen() }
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