package com.lume.organizer.presentation.screens.ideas

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lume.organizer.R
import com.lume.organizer.data.local.entity.IdeaEntity
import com.lume.organizer.data.model.IdeaStatus
import com.lume.organizer.presentation.theme.LumePrimary
import com.lume.organizer.presentation.theme.LumeSecondary
import com.lume.organizer.presentation.theme.LumeWarning
import com.lume.organizer.presentation.theme.LumeError
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeasScreen(
    viewModel: IdeaViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val sortedIdeas = remember(uiState.ideas) {
        uiState.ideas.sortedWith(
            compareByDescending<IdeaEntity> { it.status == IdeaStatus.NEW }
                .thenByDescending { it.isFavorite }
                .thenByDescending { it.createdAt }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.ideas), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.showAddDialog() }) {
                        Icon(Icons.Default.Add, stringResource(R.string.add_idea))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.showAddDialog() }, containerColor = LumeSecondary) {
                Icon(Icons.Default.Lightbulb, stringResource(R.string.add_idea))
            }
        }
    ) { padding ->
        if (sortedIdeas.isEmpty() && !uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Lightbulb, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(R.string.no_ideas), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                val newIdeas = sortedIdeas.filter { it.status == IdeaStatus.NEW }
                val otherIdeas = sortedIdeas.filter { it.status != IdeaStatus.NEW }

                if (newIdeas.isNotEmpty()) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(androidx.compose.foundation.shape.CircleShape).background(LumeSecondary))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.new_ideas), fontWeight = FontWeight.Bold, color = LumeSecondary, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.width(8.dp))
                            Text("(${newIdeas.size})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                    items(newIdeas) { idea -> SwipeableIdeaCard(idea, { viewModel.showEditDialog(idea) }, { viewModel.deleteIdea(idea) }, { viewModel.toggleFavorite(idea.id, !idea.isFavorite) }, true) }
                }

                if (newIdeas.isNotEmpty() && otherIdeas.isNotEmpty()) {
                    item { Spacer(Modifier.height(12.dp)) }
                }

                if (otherIdeas.isNotEmpty()) {
                    item {
                        Text(stringResource(R.string.other_ideas), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                    }
                    items(otherIdeas) { idea -> SwipeableIdeaCard(idea, { viewModel.showEditDialog(idea) }, { viewModel.deleteIdea(idea) }, { viewModel.toggleFavorite(idea.id, !idea.isFavorite) }, false) }
                }
            }
        }
    }

    if (uiState.showAddEditDialog) {
        IdeaDialog(idea = uiState.selectedIdea, onDismiss = { viewModel.dismissDialog() }, onSave = { idea ->
            if (uiState.selectedIdea != null) viewModel.updateIdea(idea) else viewModel.addIdea(idea)
            viewModel.dismissDialog()
        })
    }
}

@Composable
fun IdeaCard(idea: IdeaEntity, onEdit: () -> Unit, onDelete: () -> Unit, onToggleFavorite: () -> Unit, isNew: Boolean) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isNew) LumeSecondary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isNew) {
                        Box(modifier = Modifier.size(6.dp).clip(androidx.compose.foundation.shape.CircleShape).background(LumeSecondary))
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(idea.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                Row {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (idea.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.favorite),
                            tint = if (idea.isFavorite) LumeSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box {
                        IconButton(onClick = { expanded = true }) { Icon(Icons.Default.MoreVert, null) }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            DropdownMenuItem(text = { Text(stringResource(R.string.edit)) }, onClick = { expanded = false; onEdit() }, leadingIcon = { Icon(Icons.Default.Edit, null) })
                            DropdownMenuItem(text = { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }, onClick = { expanded = false; onDelete() }, leadingIcon = { Icon(Icons.Default.Delete, null) })
                        }
                    }
                }
            }
            if (idea.description.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(idea.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val statusColor = when (idea.status) {
                    IdeaStatus.NEW -> LumeSecondary
                    IdeaStatus.RESEARCHING -> LumePrimary
                    IdeaStatus.PLANNING -> LumeWarning
                    IdeaStatus.IMPLEMENTED -> Color(0xFF4CAF50)
                    IdeaStatus.DISCARDED -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(statusColor.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                    Text(getStatusText(idea.status, ctx), style = MaterialTheme.typography.labelSmall, color = statusColor)
                }
                if (idea.category.isNotBlank()) {
                    AssistChip(onClick = {}, label = { Text(idea.category) }, leadingIcon = { Icon(Icons.Default.Label, null, Modifier.size(14.dp)) }, colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surface))
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(getTimeAgo(idea.createdAt, ctx), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableIdeaCard(idea: IdeaEntity, onEdit: () -> Unit, onDelete: () -> Unit, onToggleFavorite: () -> Unit, isNew: Boolean) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else false
        },
        positionalThreshold = { it * 0.25f }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
                Box(
                    modifier = Modifier.fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LumeError),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(Icons.Default.Delete, null, tint = Color.White, modifier = Modifier.padding(end = 20.dp).size(24.dp))
                }
            }
        },
        enableDismissFromStartToEnd = false,
        content = {
            IdeaCard(idea = idea, onEdit = onEdit, onDelete = onDelete, onToggleFavorite = onToggleFavorite, isNew = isNew)
        }
    )
}

private fun getStatusText(status: IdeaStatus, ctx: Context): String = when (status) {
    IdeaStatus.NEW -> ctx.getString(R.string.status_new)
    IdeaStatus.RESEARCHING -> ctx.getString(R.string.status_researching)
    IdeaStatus.PLANNING -> ctx.getString(R.string.status_planning)
    IdeaStatus.IMPLEMENTED -> ctx.getString(R.string.status_implemented)
    IdeaStatus.DISCARDED -> ctx.getString(R.string.status_discarded)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaDialog(idea: IdeaEntity? = null, onDismiss: () -> Unit, onSave: (IdeaEntity) -> Unit) {
    var title by remember { mutableStateOf(idea?.title ?: "") }
    var description by remember { mutableStateOf(idea?.description ?: "") }
    var category by remember { mutableStateOf(idea?.category ?: "") }
    var status by remember { mutableStateOf(idea?.status ?: IdeaStatus.NEW) }

    val statusLabels = listOf(
        R.string.status_new,
        R.string.status_researching,
        R.string.status_planning,
        R.string.status_implemented,
        R.string.status_discarded
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (idea == null) stringResource(R.string.add_idea) else stringResource(R.string.edit_idea), maxLines = 1) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text(stringResource(R.string.idea_title)) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )

                OutlinedTextField(
                    value = description, onValueChange = { description = it },
                    label = { Text(stringResource(R.string.task_description)) },
                    modifier = Modifier.fillMaxWidth(), maxLines = 3
                )

                OutlinedTextField(
                    value = category, onValueChange = { category = it },
                    label = { Text(stringResource(R.string.category)) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.idea_status), style = MaterialTheme.typography.labelMedium)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.heightIn(max = 180.dp)
                    ) {
                        IdeaStatus.values().forEachIndexed { i, s ->
                            item {
                                FilterChip(
                                    selected = status == s,
                                    onClick = { status = s },
                                    label = {
                                        Text(
                                            stringResource(statusLabels[i]),
                                            style = MaterialTheme.typography.labelSmall,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    val newIdea = if (idea != null) {
                        idea.copy(title = title, description = description, category = category, status = status, updatedAt = System.currentTimeMillis())
                    } else {
                        IdeaEntity(title = title, description = description, category = category, status = status)
                    }
                    onSave(newIdea)
                }
            }, enabled = title.isNotBlank()) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

private fun getTimeAgo(timestamp: Long, ctx: Context): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < TimeUnit.MINUTES.toMillis(1) -> ctx.getString(R.string.just_now)
        diff < TimeUnit.HOURS.toMillis(1) -> "${diff / TimeUnit.MINUTES.toMillis(1)} ${ctx.getString(R.string.minutes_ago)}"
        diff < TimeUnit.DAYS.toMillis(1) -> "${diff / TimeUnit.HOURS.toMillis(1)} ${ctx.getString(R.string.hours_ago)}"
        diff < TimeUnit.DAYS.toMillis(7) -> "${diff / TimeUnit.DAYS.toMillis(1)} ${ctx.getString(R.string.days_ago)}"
        else -> java.text.SimpleDateFormat("MMM dd", java.util.Locale.getDefault()).format(java.util.Date(timestamp))
    }
}
