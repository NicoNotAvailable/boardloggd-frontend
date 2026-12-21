package de.thm.mni.boardloggd_frontend.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import boardloggd_frontend.shared.generated.resources.Res
import boardloggd_frontend.shared.generated.resources.compose_multiplatform
import org.jetbrains.compose.resources.painterResource

@Composable
fun CollectionCardFull(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    name: String,
    numOfGames: String,
) {
    val shape = RoundedCornerShape(18.dp)
    val imageShape = RoundedCornerShape(
        topStart = 18.dp,
        bottomStart = 18.dp
    )

    val gold = Color(0xFFC49A63)
    val darkBrown = Color(0xFF211207)

    Row(
        modifier = modifier
            .height(180.dp)
            .clip(shape)
            .background(darkBrown)
            .border(2.dp, gold, shape)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Image(
            painter = painterResource(Res.drawable.compose_multiplatform),
            contentDescription = "Collection cover",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxHeight(0.3f)
                .fillMaxWidth(0.3f)
                .clip(imageShape)
                .border(2.dp, gold, shape)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(
                    horizontal = 20.dp,
                    vertical = 16.dp
                ),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {

            Text(
                text = name,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "$numOfGames Games",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
