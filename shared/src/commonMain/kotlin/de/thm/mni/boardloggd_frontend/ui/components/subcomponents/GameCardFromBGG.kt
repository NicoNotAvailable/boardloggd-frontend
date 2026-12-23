package de.thm.mni.boardloggd_frontend.ui.components.subcomponents

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.api.game.GameData
import de.thm.mni.boardloggd_frontend.api.game.SearchGameDetails
import de.thm.mni.boardloggd_frontend.domain.Game
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import de.thm.mni.boardloggd_frontend.api.game.GameSummary

private val ArchShape = RoundedCornerShape(topStart = 60.dp, topEnd = 60.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
@Composable
fun GameCardFromBGG(
    game: SearchGameDetails,
    onClick: ()-> Unit,
    modifier: Modifier = Modifier,
    coverShape: Shape = ArchShape,
    footer: @Composable ColumnScope.()-> Unit = {}
) {
    Column(modifier) {
        GameCover(
            game = game,
            onClick = onClick,
            shape = coverShape,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f/4f)
        )
        footer()
    }
}

@Composable
fun GameCover(
    game: SearchGameDetails,
    modifier: Modifier = Modifier,
    shape: Shape = ArchShape,
    onClick: (() -> Unit)? = null,
    overlay: @Composable BoxScope.() -> Unit = {},
    ){
    var imageFailed by remember(game.imageUrl) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.onBackground, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (!game.imageUrl.isNullOrBlank() && !imageFailed) {
            AsyncImage(
                model = game.imageUrl,
                contentDescription = game.name,
                contentScale = ContentScale.Crop,
                onError = { imageFailed = true },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(game.name, style = MaterialTheme.typography.titleMedium)
        }
        overlay()
    }
}