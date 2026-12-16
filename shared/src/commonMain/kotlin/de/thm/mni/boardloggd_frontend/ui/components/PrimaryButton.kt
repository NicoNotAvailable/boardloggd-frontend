package de.thm.mni.boardloggd_frontend.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun PrimaryButton (
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String,
    enabled: Boolean
    ) {
    Button(
        enabled = enabled,
        onClick = onClick,
        shape = RoundedCornerShape(40.dp),
        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 16.dp),
        border = BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface),
        modifier = modifier.widthIn(min = 140.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.onBackground,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Text(text = label, textAlign = TextAlign.Center)
    }
}