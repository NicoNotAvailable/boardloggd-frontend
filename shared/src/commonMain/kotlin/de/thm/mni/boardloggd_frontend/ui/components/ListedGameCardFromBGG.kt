package de.thm.mni.boardloggd_frontend.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.HotelClass
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.api.game.GameData
import de.thm.mni.boardloggd_frontend.api.game.GameSummary
import de.thm.mni.boardloggd_frontend.api.game.SearchGameDetails
import de.thm.mni.boardloggd_frontend.domain.Game
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.GameCard
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.GameCardFromBGG
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.StatItem

@Composable
fun ListedGameCardFromBGG(
    game: SearchGameDetails,
    onGameClick: ()-> Unit,
    modifier: Modifier = Modifier,
){
    GameCardFromBGG(game = game, onClick = onGameClick, modifier = Modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                game.name,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
            )
        }
        HorizontalDivider(
            color = MaterialTheme.colorScheme.primary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            StatItem("${game.rating?.toInt()}/10", Icons.Outlined.HotelClass)
            StatItem("Min. ${game.minPlayerCount}P.", Icons.Outlined.Person)
            StatItem("Max. ${game.maxPlayerCount}P.", Icons.Outlined.Group)
        }
    }
}

