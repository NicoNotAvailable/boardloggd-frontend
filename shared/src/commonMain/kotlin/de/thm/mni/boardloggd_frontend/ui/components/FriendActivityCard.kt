package de.thm.mni.boardloggd_frontend.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.domain.FriendActivity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon

@Composable
fun FriendActivityCard(
    activity: FriendActivity,
    onGameClick: ()-> Unit,
    onProfileClick: ()-> Unit,
    modifier: Modifier = Modifier,
){
    GameCard(game = activity.game, onClick = onGameClick, modifier = Modifier) {
        Row(
           modifier = Modifier
               .fillMaxWidth()
               .clickable(onClick = onProfileClick)
               .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )

            Text(
                activity.friend.name,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        HorizontalDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            StatItem("${activity.playerCount}P")
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = "Favorite"
            )
            StatItem(formatDuration(activity.durationMinutes))
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = "Favorite"
            )
            StatItem(activity.placement.ordinal())
        }
    }
}

@Composable
fun StatItem(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium)
}

private fun formatDuration(minutes: Int) =
    if (minutes >= 60) "${minutes / 60}H" else "${minutes}M"

private fun Int.ordinal() = when {
    this % 100 in 11..13 -> "${this}th"
    this % 10 == 1 -> "${this}st"
    this % 10 == 2 -> "${this}nd"
    this % 10 == 3 -> "${this}rd"
    else -> "${this}th"
}