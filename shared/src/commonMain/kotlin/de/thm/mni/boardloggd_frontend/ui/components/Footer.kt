package de.thm.mni.boardloggd_frontend.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface

@Composable
fun Footer(
    onIconClick: (screen: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.onBackground,
            thickness = 4.dp
            )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,

            ) {
            IconButton(onClick = { onIconClick("home") }) {
                Icon(
                    imageVector = Icons.Outlined.Home,
                    contentDescription = "Home",
                    Modifier.size(54.dp)
                )
            }
            IconButton(onClick = { onIconClick("activity") }) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = "Home",
                    Modifier.size(54.dp)
                )
            }
            IconButton(onClick = { onIconClick("add_session") }) {
                Icon(
                    imageVector = Icons.Outlined.BookmarkAdd,
                    contentDescription = "Home",
                    Modifier.size(54.dp)
                )
            }
            IconButton(onClick = { onIconClick("stats") }) {
                Icon(
                    imageVector = Icons.Outlined.Equalizer,
                    contentDescription = "Home",
                    Modifier.size(54.dp)
                )
            }
            IconButton(onClick = { onIconClick("profile") }) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = "Home",
                    Modifier.size(54.dp)
                )
            }

        }
    }
}