    package de.thm.mni.boardloggd_frontend.ui.components

    import androidx.compose.foundation.BorderStroke
    import androidx.compose.foundation.background
    import androidx.compose.foundation.border
    import androidx.compose.foundation.layout.Arrangement
    import androidx.compose.foundation.layout.Column
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.layout.size
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.material3.Icon
    import androidx.compose.material3.IconButton
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.runtime.Composable
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.draw.clip
    import androidx.compose.ui.graphics.vector.ImageVector
    import androidx.compose.ui.unit.dp
    import de.thm.mni.boardloggd_frontend.helperScripts.pulse

    data class FrontPageItem(
        val route: String,
        val icon: ImageVector,
        val description: String,
    )

    @Composable
    fun FrontPageNav(
        items: List<FrontPageItem>,
        selectedRoute: String?,
        onSelect: (String) -> Unit,
        modifier: Modifier = Modifier,
    ){
        val shape = RoundedCornerShape(40.dp)

        Column(
            modifier = modifier
                .clip(shape)
                .background(MaterialTheme.colorScheme.surface.copy(0.7f))
                .border(1.dp,MaterialTheme.colorScheme.onBackground, shape)
                .padding(4.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ){
            items.forEach {item -> val selected = item.route == selectedRoute
                IconButton(onClick = { onSelect(item.route) }) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.description,
                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                        modifier = if(item.route=="save") Modifier.size(40.dp).pulse() else Modifier.size(40.dp)
                    )
                }
            }
        }
    }