package com.lume.organizer.presentation.screens.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lume.organizer.R
import com.lume.organizer.data.local.entity.TaskEntity
import com.lume.organizer.data.local.entity.ProjectEntity
import com.lume.organizer.data.local.entity.IdeaEntity
import com.lume.organizer.presentation.screens.tasks.TaskViewModel
import com.lume.organizer.presentation.screens.projects.ProjectViewModel
import com.lume.organizer.presentation.screens.ideas.IdeaViewModel
import com.lume.organizer.data.model.TaskPriority
import com.lume.organizer.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    taskVm: TaskViewModel = hiltViewModel(),
    projectVm: ProjectViewModel = hiltViewModel(),
    ideaVm: IdeaViewModel = hiltViewModel(),
    onDismiss: () -> Unit = {},
    onTaskClick: (String) -> Unit = {},
    onProjectClick: (String) -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    val taskState by taskVm.uiState.collectAsState()
    val projectState by projectVm.uiState.collectAsState()
    val ideaState by ideaVm.uiState.collectAsState()

    val filteredTasks = taskState.tasks.filter {
        it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true)
    }
    val filteredProjects = projectState.projects.filter {
        it.name.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true)
    }
    val filteredIdeas = ideaState.ideas.filter {
        it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true)
    }

    Scaffold(topBar = {
        TopAppBar(title = {
            OutlinedTextField(value = query, onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = { if (query.isNotEmpty()) IconButton({ query = "" }) { Icon(Icons.Default.Clear, null) } },
                modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp)
            )
        },
        navigationIcon = { IconButton(onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back)) } })
    }) { padding ->
        if (query.isBlank()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Search, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(R.string.type_to_search), style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(vertical = 8.dp)) {

                if (filteredTasks.isNotEmpty()) {
                    item { Text(stringResource(R.string.tasks) + " (${filteredTasks.size})", fontWeight = FontWeight.SemiBold,
                        color = LumePrimary); Spacer(Modifier.height(4.dp)) }
                    items(filteredTasks) { t ->
                        ResultCard(t.title, t.description, Icons.Default.CheckCircle,
                            when(t.priority) { TaskPriority.URGENT -> PriorityUrgent; TaskPriority.HIGH -> PriorityHigh
                                TaskPriority.MEDIUM -> PriorityMedium; else -> PriorityLow },
                            onClick = { onTaskClick(t.id) }
                        )
                    }
                }
                if (filteredProjects.isNotEmpty()) {
                    item { Text(stringResource(R.string.projects) + " (${filteredProjects.size})", fontWeight = FontWeight.SemiBold,
                        color = LumeTertiary); Spacer(Modifier.height(4.dp)) }
                    items(filteredProjects) { p ->
                        val c = Color(android.graphics.Color.parseColor(p.colorHex))
                        ResultCard(p.name, p.description, Icons.Default.Folder, c,
                            onClick = { onProjectClick(p.id) }
                        )
                    }
                }
                if (filteredIdeas.isNotEmpty()) {
                    item { Text(stringResource(R.string.ideas) + " (${filteredIdeas.size})", fontWeight = FontWeight.SemiBold,
                        color = LumeSecondary); Spacer(Modifier.height(4.dp)) }
                    items(filteredIdeas) { i -> ResultCard(i.title, i.description, Icons.Default.Lightbulb, LumeSecondary) }
                }
                if (filteredTasks.isEmpty() && filteredProjects.isEmpty() && filteredIdeas.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.SearchOff, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(16.dp))
                                Text(stringResource(R.string.no_results), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResultCard(title: String, sub: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: (() -> Unit)? = null) {
    Card(modifier = Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier), shape = RoundedCornerShape(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Medium)
                if (sub.isNotEmpty()) Text(sub, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1,
                    style = MaterialTheme.typography.bodySmall)
            }
            if (onClick != null) {
                Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
