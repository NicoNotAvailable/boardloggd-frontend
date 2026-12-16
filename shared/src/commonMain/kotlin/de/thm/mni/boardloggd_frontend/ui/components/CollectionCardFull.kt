package de.thm.mni.boardloggd_frontend.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import boardloggd_frontend.shared.generated.resources.Res
import boardloggd_frontend.shared.generated.resources.compose_multiplatform
import org.jetbrains.compose.resources.painterResource


@Composable
fun CollectionCardFull(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    name: String,
    numOfGames: String,
    numOfPlayed: String,
) {
    val shape = RoundedCornerShape(5.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .border(2.dp, MaterialTheme.colorScheme.onSurface, shape)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Start,
    ){
        Column(
            modifier = modifier
                .fillMaxSize()
                .border(2.dp, MaterialTheme.colorScheme.onSurface, shape),
            horizontalAlignment = Alignment.Start,
        ){
            Image(
                painter = painterResource(Res.drawable.compose_multiplatform),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(12.dp)
                .border(2.dp, MaterialTheme.colorScheme.onSurface, shape),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ){
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "${numOfGames} Games",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
            )
            Text(
                text = "${numOfPlayed} / ${numOfGames} Played",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
            )
        }

    }
}