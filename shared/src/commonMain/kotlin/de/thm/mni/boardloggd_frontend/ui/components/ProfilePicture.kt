package de.thm.mni.boardloggd_frontend.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import boardloggd_frontend.shared.generated.resources.Res
import boardloggd_frontend.shared.generated.resources.default
import de.thm.mni.boardloggd_frontend.api.AuthState
import de.thm.mni.boardloggd_frontend.api.UserGetData
import kotlinx.coroutines.launch
import coil3.compose.AsyncImage
import de.thm.mni.boardloggd_frontend.api.Config
import org.jetbrains.compose.resources.painterResource

@Composable
fun ProfilePicture(profilePicture: String?, modifier: Modifier = Modifier, size: Dp = 86.dp) {
    val fallback = painterResource(Res.drawable.default)
    val url = profilePicture?.let { "${Config.BASE_URL}/user/profilePicture/$it" }

    AsyncImage(
        model = url,
        contentDescription = "Profile picture",
        placeholder = fallback,
        error = fallback,
        fallback = fallback,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(4.dp, MaterialTheme.colorScheme.onSurface, CircleShape),
    )
}