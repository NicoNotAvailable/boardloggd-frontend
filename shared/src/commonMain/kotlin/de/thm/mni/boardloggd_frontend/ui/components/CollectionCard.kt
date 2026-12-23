package de.thm.mni.boardloggd_frontend.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.painterResource

@Composable
fun CollectionCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    name: String,
    imageUrl : String?,
) {
    val shape = RoundedCornerShape(5.dp)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .border(2.dp, MaterialTheme.colorScheme.primary, shape)
            .clickable(onClick = onClick)
    ){
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.5f to Color.Black.copy(alpha = 0.7f),
                    1f to Color.Black.copy(alpha = 0.95f),
                )
            )
        )
        Text(
            text = name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
        )
    }
}