package de.thm.mni.boardloggd_frontend.ui.components.subcomponents

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.api.toUserMessage
import de.thm.mni.boardloggd_frontend.helperScripts.AnimatedErrorText
import de.thm.mni.boardloggd_frontend.helperScripts.shake
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@Composable
fun <T> SearchPickerDialog(
    title: String,
    label: String,
    search: suspend (query: String) -> List<T>,
    itemTitle: (T) -> String,
    onSelect: suspend (T) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    itemTrailing: (T) -> String? = { null },
    supportingText: String? = null,
    conflictMessage: String = "This already exists.",
    debounceMs: Long = 1000,
    minQueryLength: Int = 2,
) {
    val scope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<T>>(emptyList()) }
    var searchedQuery by remember { mutableStateOf<String?>(null) }
    var isSearching by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    var isSelecting by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var shakeTrigger by remember { mutableIntStateOf(0) }


    LaunchedEffect(query) {
        val q = query.trim()
        if (q.length < minQueryLength) {
            results = emptyList()
            searchedQuery = null
            isSearching = false
            return@LaunchedEffect
        }
        delay(debounceMs)
        isSearching = true
        error = null
        try {
            results = search(q)
            searchedQuery = q
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            results = emptyList()
            searchedQuery = null
            error = e.toUserMessage(e.message.toString())
        } finally {
            isSearching = false
        }
    }

    fun select(index: Int, item: T) {
        if (isSelecting) return
        scope.launch {
            isSelecting = true
            selectedIndex = index
            error = null
            try {
                onSelect(item)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = conflictMessage
                shakeTrigger++
            } finally {
                isSelecting = false
                selectedIndex = -1
            }
        }
    }

    AlertDialog(
        modifier = modifier,
        onDismissRequest = { if (!isSelecting) onDismiss() },
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.shake(shakeTrigger),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        error = null
                    },
                    label = { Text(label) },
                    singleLine = true,
                    enabled = !isSelecting,
                    supportingText = if (supportingText != null) {
                        { Text(supportingText) }
                    } else null,
                    trailingIcon = {
                        if (isSearching) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                AnimatedErrorText(error)

                val trimmed = query.trim()
                if (results.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        results.forEachIndexed { index, item ->
                            PickerRow(
                                title = itemTitle(item),
                                trailing = itemTrailing(item),
                                isLoading = isSelecting && selectedIndex == index,
                                enabled = !isSelecting,
                                onClick = { select(index, item) }
                            )
                            if (index < results.lastIndex) HorizontalDivider()
                        }
                    }
                } else if (!isSearching && searchedQuery != null && searchedQuery == trimmed) {
                    Text(
                        text = "No results for \"$trimmed\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, enabled = !isSelecting) { Text("Close") }
        }
    )
}

@Composable
private fun PickerRow(
    title: String,
    trailing: String?,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (isLoading) {
            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
        } else if (!trailing.isNullOrBlank()) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}