package de.thm.mni.boardloggd_frontend.ui.components.subcomponents

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GenreBubble(
    text: String,
    modifier: Modifier = Modifier,
    viewOnly: Boolean = true,
    selected: Boolean = false,
    onClick: () -> Unit = {},
) {
    val shape = RoundedCornerShape(25.dp)

    val backgroundColor =
        if (selected) MaterialTheme.colorScheme.onSurface
        else MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)

    val textColor =
        if (selected) MaterialTheme.colorScheme.surface
        else MaterialTheme.colorScheme.onSurface

    val borderColor =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurface


    Column(
        modifier = modifier
            .padding(4.dp)
            .background(backgroundColor, shape)
            .border(2.dp, borderColor, shape)
            .toggleable(
                value = selected,
                role = Role.Checkbox,
                onValueChange = { onClick() }
            )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 10.dp
            ),
            style = MaterialTheme.typography.labelMedium,
            color = textColor
        )
    }
}