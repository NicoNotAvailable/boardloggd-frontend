package de.thm.mni.boardloggd_frontend.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.domain.FriendActivity
import de.thm.mni.boardloggd_frontend.ui.components.FriendActivityCard

@Composable
fun FriendActivityScreen (
    activities: List<FriendActivity>,
    onGameClick: (gameId: String) -> Unit,
    onProfileClick: (friendId: Int) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 40.dp, end = 40.dp, top = 8.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(maxLineSpan)}){
            Column {
                Text("Friend Activity", style = MaterialTheme.typography.headlineSmall)
                Text("See what your Friends have been up to!", style = MaterialTheme.typography.titleSmall)
            }
        }
        items(activities, key = {it.id}) {
            activity ->
            FriendActivityCard(
                activity = activity,
                onGameClick = {onGameClick(activity.game.bggId)},
                onProfileClick = {onProfileClick(activity.friend.id)}
            )
        }
    }
}