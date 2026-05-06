package com.lume.organizer.presentation.screens.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lume.organizer.R
import com.lume.organizer.data.local.entity.NoteEntity
import com.lume.organizer.presentation.theme.LumePrimary
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(vm: NoteViewModel = hiltViewModel()) {
    val s by vm.uiState.collectAsState()
    val context = LocalContext.current

    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.notes_chat), fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding).background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        LumePrimary.copy(alpha = 0.05f)
                    )
                )
            )
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                    state = listState, reverseLayout = true,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    if (s.notes.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier.size(80.dp).clip(CircleShape)
                                            .background(LumePrimary.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Edit, null, tint = LumePrimary, modifier = Modifier.size(40.dp))
                                    }
                                    Spacer(Modifier.height(16.dp))
                                    Text(stringResource(R.string.notes_empty), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }

                    items(s.notes, key = { it.id }) { note ->
                        NoteBubble(note = note, onDelete = { vm.deleteNote(note) })
                    }
                }

                NoteInputBar(
                    input = input,
                    onInput = { input = it },
                    onSend = {
                        if (input.isNotBlank()) {
                            vm.addNote(content = input.trim())
                            input = ""
                        }
                    },
                    enabled = input.isNotBlank()
                )
            }
        }
    }
}

@Composable
fun NoteBubble(note: NoteEntity, onDelete: () -> Unit) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .shadow(4.dp, RoundedCornerShape(20.dp, 8.dp, 20.dp, 20.dp))
                .clip(RoundedCornerShape(20.dp, 8.dp, 20.dp, 20.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            LumePrimary.copy(alpha = 0.2f),
                            LumePrimary.copy(alpha = 0.12f)
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Column {
                Text(note.content, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(getTimeAgo(note.timestamp, context), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, null, tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun NoteInputBar(
    input: String,
    onInput: (String) -> Unit,
    onSend: () -> Unit,
    enabled: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = onInput,
                placeholder = { Text(stringResource(R.string.type_note), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                modifier = Modifier.weight(1f),
                maxLines = 4,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LumePrimary.copy(alpha = 0.5f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            )
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape)
                    .background(if (enabled) LumePrimary else LumePrimary.copy(alpha = 0.3f))
                    .clickable(enabled = enabled) { onSend() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Send, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

private fun getTimeAgo(ts: Long, context: android.content.Context): String {
    val diff = System.currentTimeMillis() - ts
    return when {
        diff < TimeUnit.MINUTES.toMillis(1) -> context.getString(R.string.just_now)
        diff < TimeUnit.HOURS.toMillis(1) -> "${diff / TimeUnit.MINUTES.toMillis(1)} ${context.getString(R.string.minutes_ago)}"
        diff < TimeUnit.DAYS.toMillis(1) -> "${diff / TimeUnit.HOURS.toMillis(1)} ${context.getString(R.string.hours_ago)}"
        diff < TimeUnit.DAYS.toMillis(7) -> "${diff / TimeUnit.DAYS.toMillis(1)} ${context.getString(R.string.days_ago)}"
        else -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(ts))
    }
}
