package com.example.ephemeralpad.presentation

import android.app.StatusBarManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.ephemeralpad.R
import com.example.ephemeralpad.domain.model.DurationOption
import com.example.ephemeralpad.domain.model.Note
import com.example.ephemeralpad.presentation.tile.ScratchpadTileService
import com.example.ephemeralpad.presentation.widget.ScratchpadWidgetReceiver
import kotlinx.coroutines.delay
import android.graphics.drawable.Icon as AndroidIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScratchpadScreen(viewModel: MainViewModel) {
    val notes by viewModel.notes.collectAsState()
    val selectedDuration by viewModel.selectedDuration.collectAsState()
    var draft by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                currentTimeMillis = System.currentTimeMillis()
                val millisUntilNextMinute = 60_000L - (currentTimeMillis % 60_000L)
                delay(millisUntilNextMinute)
            }
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val visibleNotes = remember(notes, currentTimeMillis) {
        notes.filter { it.expiresAt > currentTimeMillis }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ephemeral Scratchpad") },
                actions = {
                    IconButton(onClick = { requestAddQuickTile(context) }) {
                        Icon(Icons.Default.EditNote, contentDescription = "Add Quick Settings Tile")
                    }
                    IconButton(onClick = { requestPinWidget(context) }) {
                        Icon(Icons.Default.Widgets, contentDescription = "Pin Home Widget")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            DurationSelectorRow(
                selected = selectedDuration,
                onSelect = { option ->
                    viewModel.selectDuration(option)
                    focusRequester.requestFocus()
                }
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                    placeholder = { Text("Gate code, temp number...") },
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        if (draft.isNotBlank()) {
                            viewModel.saveNote(draft)
                            currentTimeMillis = System.currentTimeMillis()
                            draft = ""
                        }
                    }),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                viewModel.saveNote(draft)
                                currentTimeMillis = System.currentTimeMillis()
                                draft = ""
                            },
                            enabled = draft.isNotBlank()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Save")
                        }
                    }
                )

                FilledTonalIconButton(
                    onClick = {
                        val pastedText = clipboard.getText()?.text?.trim().orEmpty()
                        if (pastedText.isEmpty()) {
                            Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                        } else if (draft.isBlank()) {
                            viewModel.saveNote(pastedText)
                            currentTimeMillis = System.currentTimeMillis()
                            Toast.makeText(
                                context,
                                "Pasted & saved (${selectedDuration.label})",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            draft = "$draft $pastedText"
                            focusRequester.requestFocus()
                        }
                    },
                    modifier = Modifier.size(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentPaste,
                        contentDescription = "Paste from clipboard"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (visibleNotes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Notes auto-destruct after ${selectedDuration.label}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(visibleNotes, key = { it.id }) { note ->
                        NoteCard(
                            note = note,
                            now = currentTimeMillis,
                            onCopy = {
                                clipboard.setText(AnnotatedString(note.content))
                                Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                            },
                            onBurn = { viewModel.burnNote(note.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DurationSelectorRow(
    selected: DurationOption,
    onSelect: (DurationOption) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Timer,
            contentDescription = "Auto-delete timer",
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        DurationOption.entries.forEach { option ->
            val isSelected = option == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(option) },
                label = { Text(option.label) },
                leadingIcon = if (isSelected) {
                    {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else null
            )
        }
    }
}

@Composable
private fun NoteCard(
    note: Note,
    now: Long,
    onCopy: () -> Unit,
    onBurn: () -> Unit
) {
    val hours = note.remainingHours(now)
    val minutes = note.remainingMinutes(now)
    val countdownLabel = when {
        hours > 0 -> "Vanishes in ${hours}h ${minutes}m"
        minutes > 0 -> "Vanishes in ${minutes}m"
        else -> "Vanishes in < 1m"
    }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onCopy) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                }
                IconButton(onClick = onBurn) {
                    Icon(
                        Icons.Default.LocalFireDepartment,
                        contentDescription = "Burn now",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { note.progressFraction(now) },
                modifier = Modifier.fillMaxWidth().height(3.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = countdownLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun requestPinWidget(context: Context) {
    val manager = AppWidgetManager.getInstance(context)
    val provider = ComponentName(context, ScratchpadWidgetReceiver::class.java)
    if (manager.isRequestPinAppWidgetSupported) {
        manager.requestPinAppWidget(provider, null, null)
    } else {
        Toast.makeText(context, "Add widget via your launcher's widget menu", Toast.LENGTH_LONG).show()
    }
}

private fun requestAddQuickTile(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val statusBarManager = context.getSystemService(StatusBarManager::class.java)
        statusBarManager.requestAddTileService(
            ComponentName(context, ScratchpadTileService::class.java),
            "Scratchpad",
            AndroidIcon.createWithResource(context, R.drawable.ic_tile_scratchpad),
            context.mainExecutor
        ) { result ->
            if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED) {
                Toast.makeText(context, "Tile added to Quick Settings", Toast.LENGTH_SHORT).show()
            }
        }
    } else {
        Toast.makeText(
            context,
            "Swipe down twice and tap Edit to add the Scratchpad tile",
            Toast.LENGTH_LONG
        ).show()
    }
}
