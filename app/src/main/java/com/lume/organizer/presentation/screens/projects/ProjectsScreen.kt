package com.lume.organizer.presentation.screens.projects

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lume.organizer.R
import com.lume.organizer.data.local.entity.ProjectEntity
import com.lume.organizer.data.model.ProjectStatus
import com.lume.organizer.presentation.theme.LumePrimary
import com.lume.organizer.presentation.theme.LumeError

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen(
    vm: ProjectViewModel = hiltViewModel(),
    onProjectClick: (String) -> Unit = {},
    onBack: () -> Unit = {}
) {
    val s by vm.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.projects), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { vm.showAddDialog() }, containerColor = LumePrimary) {
                Icon(Icons.Default.Add, null)
            }
        }
    ) { padding ->
        if (s.projects.isEmpty() && !s.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Folder, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(R.string.no_projects), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(s.projects, key = { it.id }) { p ->
                    SwipeableProjectCard(p, { onProjectClick(p.id) }, { vm.showEditDialog(p) }, { vm.deleteProject(p) })
                }
            }
        }
    }

    if (s.showAddEditDialog) {
        ProjectDialog(s.selectedProject, { vm.dismissDialog() }) { proj ->
            if (s.selectedProject != null) vm.updateProject(proj) else vm.addProject(proj)
            vm.dismissDialog()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableProjectCard(p: ProjectEntity, onClick: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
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
                        .clip(RoundedCornerShape(16.dp))
                        .background(LumeError),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(Icons.Default.Delete, null, tint = Color.White, modifier = Modifier.padding(end = 20.dp).size(24.dp))
                }
            }
        },
        enableDismissFromStartToEnd = false,
        content = {
            ProjectCard(p, onClick, onEdit, onDelete)
        }
    )
}

@Composable
fun ProjectCard(p: ProjectEntity, onClick: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    val c = Color(android.graphics.Color.parseColor(p.colorHex))

    Card(
        modifier = Modifier.fillMaxWidth().height(140.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = c.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(c), contentAlignment = Alignment.Center) {
                    Text(getProjectIcon(p.icon), fontSize = MaterialTheme.typography.titleSmall.fontSize)
                }
                Box {
                    IconButton(onClick = { expanded = true }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.MoreVert, null, modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(text = { Text(stringResource(R.string.edit)) }, onClick = { expanded = false; onEdit() }, leadingIcon = { Icon(Icons.Default.Edit, null) })
                        DropdownMenuItem(text = { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }, onClick = { expanded = false; onDelete() }, leadingIcon = { Icon(Icons.Default.Delete, null) })
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(p.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = c, maxLines = 1)
            if (p.description.isNotEmpty()) {
                Text(p.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(getStatusColor(p.status)))
                Spacer(Modifier.width(4.dp))
                Text(getStatusLabel(p.status, ctx), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun getProjectIcon(icon: String): String = when (icon) {
    "folder" -> "\uD83D\uDCC1"; "work" -> "\uD83D\uDCBC"; "code" -> "\uD83D\uDCBB"; "design" -> "\uD83C\uDFA8"
    "study" -> "\uD83D\uDCDA"; "health" -> "\uD83D\uDCAA"; "money" -> "\uD83D\uDCB0"; "home" -> "\uD83C\uDFE0"
    else -> "\uD83D\uDCC1"
}

private fun getStatusColor(status: ProjectStatus): Color = when (status) {
    ProjectStatus.PLANNING -> Color(0xFFFFA500)
    ProjectStatus.IN_PROGRESS -> Color(0xFF2196F3)
    ProjectStatus.ON_HOLD -> Color(0xFFFF9800)
    ProjectStatus.COMPLETED -> Color(0xFF4CAF50)
    ProjectStatus.ARCHIVED -> Color(0xFF9E9E9E)
}

private fun getStatusLabel(status: ProjectStatus, ctx: android.content.Context): String {
    return when (status) {
        ProjectStatus.PLANNING -> ctx.getString(R.string.not_started)
        ProjectStatus.IN_PROGRESS -> ctx.getString(R.string.in_progress)
        ProjectStatus.ON_HOLD -> ctx.getString(R.string.in_progress)
        ProjectStatus.COMPLETED -> ctx.getString(R.string.completed)
        ProjectStatus.ARCHIVED -> ctx.getString(R.string.archived)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDialog(project: ProjectEntity? = null, onDismiss: () -> Unit, onSave: (ProjectEntity) -> Unit) {
    var name by remember { mutableStateOf(project?.name ?: "") }
    var desc by remember { mutableStateOf(project?.description ?: "") }
    var colorHex by remember { mutableStateOf(project?.colorHex ?: "#6366F1") }
    var icon by remember { mutableStateOf(project?.icon ?: "folder") }
    var status by remember { mutableStateOf(project?.status ?: ProjectStatus.PLANNING) }

    val colors = listOf("#6366F1", "#EC4899", "#14B8A6", "#F59E0B", "#3B82F6", "#8B5CF6", "#EF4444", "#22C55E")
    val iconOptions = listOf(
        "folder" to "\uD83D\uDCC1", "work" to "\uD83D\uDCBC", "code" to "\uD83D\uDCBB",
        "design" to "\uD83C\uDFA8", "study" to "\uD83D\uDCDA", "health" to "\uD83D\uDCAA",
        "money" to "\uD83D\uDCB0", "home" to "\uD83C\uDFE0"
    )

    val statusLabels = listOf(
        ProjectStatus.PLANNING to R.string.not_started,
        ProjectStatus.IN_PROGRESS to R.string.in_progress,
        ProjectStatus.ON_HOLD to R.string.in_progress,
        ProjectStatus.COMPLETED to R.string.completed,
        ProjectStatus.ARCHIVED to R.string.archived
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (project == null) stringResource(R.string.add_project) else stringResource(R.string.edit_project), maxLines = 1) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text(stringResource(R.string.name)) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )

                OutlinedTextField(
                    value = desc, onValueChange = { desc = it },
                    label = { Text(stringResource(R.string.description)) },
                    modifier = Modifier.fillMaxWidth(), maxLines = 3
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.icon_label), style = MaterialTheme.typography.labelMedium)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(90.dp)
                    ) {
                        iconOptions.forEach { (key, emoji) ->
                            val isSelected = icon == key
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) LumePrimary else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { icon = key },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(emoji, fontSize = MaterialTheme.typography.titleMedium.fontSize)
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.status), style = MaterialTheme.typography.labelMedium)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.height(150.dp)
                    ) {
                        statusLabels.forEach { (s, labelRes) ->
                            item {
                                FilterChip(
                                    selected = status == s,
                                    onClick = { status = s },
                                    label = {
                                        Text(
                                            stringResource(labelRes),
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

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.color), style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        colors.forEach { c ->
                            val isSelected = colorHex == c
                            val cv = Color(android.graphics.Color.parseColor(c))
                            Box(
                                modifier = Modifier.size(32.dp).clip(CircleShape).background(cv).clickable { colorHex = c },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    val p = if (project != null) project.copy(name = name, description = desc, colorHex = colorHex,
                        icon = icon, status = status, updatedAt = System.currentTimeMillis())
                    else ProjectEntity(name = name, description = desc, colorHex = colorHex, icon = icon, status = status)
                    onSave(p)
                }
            }, enabled = name.isNotBlank()) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}
