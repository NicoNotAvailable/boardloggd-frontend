package de.thm.mni.boardloggd_frontend.ui.components.subcomponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.api.toUserMessage
import de.thm.mni.boardloggd_frontend.helperScripts.AnimatedErrorText
import de.thm.mni.boardloggd_frontend.helperScripts.shake
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun TextInputDialog(
    title: String,
    label: String,
    confirmLabel: String,
    emptyError: String,
    onDismiss: () -> Unit,
    onConfirm: suspend (String) -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    conflictMessage: String = "This already exists.",
) {
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var isWorking by remember { mutableStateOf(false) }
    var shakeTrigger by remember { mutableIntStateOf(0) }

    fun submit() {
        val value = text.trim()
        if (value.isEmpty()) {
            error = emptyError
            shakeTrigger++
            return
        }
        scope.launch {
            isWorking = true
            error = null
            try {
                onConfirm(value)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = conflictMessage
                shakeTrigger++
            } finally {
                isWorking = false
            }
        }
    }

    AlertDialog(
        modifier = modifier,
        onDismissRequest = { if (!isWorking) onDismiss() },
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.shake(shakeTrigger),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = {
                        text = it
                        error = null
                    },
                    label = { Text(label) },
                    singleLine = true,
                    enabled = !isWorking,
                    supportingText = if (supportingText != null) {
                        { Text(supportingText) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
                AnimatedErrorText(error)
            }
        },
        confirmButton = {
            TextButton(onClick = { submit() }, enabled = !isWorking) {
                if (isWorking) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                else Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isWorking) { Text("Cancel") }
        }
    )
}