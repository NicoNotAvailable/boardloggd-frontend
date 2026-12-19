package de.thm.mni.boardloggd_frontend.ui.components.subcomponents

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.GenreBubble

@Composable
fun InterestsSelector(
    interests: List<String>,
    modifier: Modifier = Modifier,
    onSelectionChanged: (List<String>) -> Unit = {}
) {
    val selectedInterests = remember {
        mutableStateListOf<String>()
    }

    val shape = RoundedCornerShape(50.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)
            )
            .border(
                BorderStroke(
                    2.dp,
                    MaterialTheme.colorScheme.onSurface
                ),
                shape
            )
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        interests.forEach { interest ->

            GenreBubble(
                text = interest,
                selected = interest in selectedInterests,
                onClick = {
                    if (interest in selectedInterests) {
                        selectedInterests.remove(interest)
                    } else {
                        selectedInterests.add(interest)
                    }

                    onSelectionChanged(selectedInterests.toList())
                }
            )
        }
    }
}
