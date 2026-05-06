package com.lume.organizer.presentation.screens.tasks

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.SwipeToDismissBoxState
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lume.organizer.R
import com.lume.organizer.data.local.entity.CategoryEntity
import com.lume.organizer.data.local.entity.TaskEntity
import com.lume.organizer.data.model.TaskPriority
import com.lume.organizer.data.model.TaskStatus
import com.lume.organizer.data.model.TimePeriod
import com.lume.organizer.presentation.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    viewModel: TaskViewModel = hiltViewModel(),
    onTaskClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tasks)) },
                actions = {
                    IconButton(onClick = { viewModel.showAddDialog() }) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.showAddDialog() }, containerColor = LumePrimary) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !uiState.showCompleted,
                    onClick = { viewModel.toggleCompleted() },
                    label = { Text(stringResource(R.string.all)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LumePrimary,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = uiState.showCompleted,
                    onClick = { viewModel.toggleCompleted() },
                    label = { Text(stringResource(R.string.completed)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LumeSuccess,
                        selectedLabelColor = Color.White
                    )
                )
            }

            if (uiState.categories.isNotEmpty()) {
                CategoryFilterRow(
                    categories = uiState.categories,
                    selectedCategoryId = uiState.selectedCategoryId,
                    viewModel = viewModel,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            TimePeriodRow(
                selectedPeriod = uiState.selectedTimePeriod,
                onPeriodSelected = { viewModel.setTimePeriod(it) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                if (uiState.filteredTasks.isEmpty() && !uiState.isLoading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(64.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(64.dp))
                                Spacer(Modifier.height(16.dp))
                                Text(stringResource(R.string.no_tasks), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    items(uiState.filteredTasks, key = { it.id }) { task ->
                        SwipeableTaskItem(
                            task = task,
                            category = uiState.categories.find { it.id == task.categoryId },
                            onClick = { onTaskClick(task.id) },
                            onComplete = { viewModel.completeTask(task.id) },
                            onUncomplete = { viewModel.uncompleteTask(task.id) },
                            onEdit = { viewModel.showEditDialog(task) },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                }
            }
        }
    }

    if (uiState.showAddEditDialog) {
        TaskDialog(
            task = uiState.selectedTask,
            categories = uiState.categories,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { task ->
                if (uiState.selectedTask != null) viewModel.updateTask(task) else viewModel.addTask(task)
                viewModel.dismissDialog()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableTaskItem(
    task: TaskEntity,
    category: CategoryEntity?,
    onClick: () -> Unit,
    onComplete: () -> Unit,
    onUncomplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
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
            TaskListItem(
                task = task,
                category = category,
                onClick = onClick,
                onComplete = onComplete,
                onUncomplete = onUncomplete,
                onEdit = onEdit,
                onDelete = {
                    onDelete()
                }
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListItem(
    task: TaskEntity,
    category: CategoryEntity?,
    onClick: () -> Unit,
    onComplete: () -> Unit,
    onUncomplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val isCompleted = task.status == TaskStatus.COMPLETED

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = isCompleted, onCheckedChange = { if (isCompleted) onUncomplete() else onComplete() })
            Spacer(Modifier.width(8.dp))

            val priorityColor = when (task.priority) {
                TaskPriority.URGENT -> PriorityUrgent
                TaskPriority.HIGH -> PriorityHigh
                TaskPriority.MEDIUM -> PriorityMedium
                TaskPriority.LOW -> PriorityLow
            }
            Box(modifier = Modifier.width(4.dp).height(32.dp).clip(RoundedCornerShape(2.dp)).background(priorityColor))
            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = task.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium,
                    color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                if (task.description.isNotBlank()) {
                    Text(text = task.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (category != null) {
                        val catColor = Color(android.graphics.Color.parseColor(category.colorHex))
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(catColor))
                        Spacer(Modifier.width(4.dp))
                        Text(category.name, style = MaterialTheme.typography.labelSmall, color = catColor)
                        Spacer(Modifier.width(8.dp))
                    }
                    if (task.timePeriod != TimePeriod.ALL) {
                        Text(stringResource(task.timePeriod.labelRes), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(8.dp))
                    }
                    task.scheduledTime?.let { time ->
                        Text(time, style = MaterialTheme.typography.labelSmall, color = LumePrimary)
                    }
                    task.dueDate?.let { date ->
                        Spacer(Modifier.width(8.dp))
                        Text(formatDate(date), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Box {
                IconButton(onClick = { expanded = true }) { Icon(Icons.Default.MoreVert, null) }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(text = { Text(stringResource(R.string.edit)) }, onClick = { expanded = false; onEdit() }, leadingIcon = { Icon(Icons.Default.Edit, null) })
                    DropdownMenuItem(text = { Text(stringResource(R.string.delete), color = LumeError) }, onClick = { expanded = false; onDelete() }, leadingIcon = { Icon(Icons.Default.Delete, null) })
                }
            }
        }
    }
}

@Composable
fun CategoryFilterRow(
    categories: List<CategoryEntity>,
    selectedCategoryId: String?,
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        item {
            val isSelected = selectedCategoryId == null
            FilterChip(
                selected = isSelected,
                onClick = { viewModel.setCategory(null) },
                label = { Text(stringResource(R.string.all)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.White
                )
            )
        }
        items(categories) { category ->
            val isSelected = selectedCategoryId == category.id
            val count = viewModel.getTaskCountForCategory(category.id)
            val color = Color(android.graphics.Color.parseColor(category.colorHex))
            FilterChip(
                selected = isSelected,
                onClick = { viewModel.setCategory(if (isSelected) null else category.id) },
                label = { Text(category.name) },
                leadingIcon = if (isSelected) {
                    { Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(color)) }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = color.copy(alpha = 0.2f),
                    selectedLabelColor = color
                )
            )
        }
    }
}

@Composable
fun TimePeriodRow(
    selectedPeriod: TimePeriod,
    onPeriodSelected: (TimePeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        item { TimePeriodChip(TimePeriod.ALL, selectedPeriod, onPeriodSelected) }
        item { TimePeriodChip(TimePeriod.MORNING, selectedPeriod, onPeriodSelected) }
        item { TimePeriodChip(TimePeriod.AFTERNOON, selectedPeriod, onPeriodSelected) }
        item { TimePeriodChip(TimePeriod.EVENING, selectedPeriod, onPeriodSelected) }
        item { TimePeriodChip(TimePeriod.NIGHT, selectedPeriod, onPeriodSelected) }
    }
}

@Composable
fun TimePeriodChip(
    period: TimePeriod,
    selected: TimePeriod,
    onSelected: (TimePeriod) -> Unit
) {
    FilterChip(
        selected = period == selected,
        onClick = { onSelected(period) },
        label = { Text(stringResource(period.labelRes), style = MaterialTheme.typography.labelSmall) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = LumePrimary,
            selectedLabelColor = Color.White
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDialog(
    task: TaskEntity? = null,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (TaskEntity) -> Unit
) {
    val ctx = LocalContext.current
    var title by remember { mutableStateOf(task?.title ?: "") }
    var description by remember { mutableStateOf(task?.description ?: "") }
    var priority by remember { mutableStateOf(task?.priority ?: TaskPriority.MEDIUM) }
    var status by remember { mutableStateOf(task?.status ?: TaskStatus.NOT_STARTED) }
    var timePeriod by remember { mutableStateOf(task?.timePeriod ?: TimePeriod.ALL) }
    var scheduledTime by remember { mutableStateOf(task?.scheduledTime ?: "") }
    var selectedCategoryId by remember { mutableStateOf(task?.categoryId) }
    var showTimePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (task == null) stringResource(R.string.add_task) else stringResource(R.string.edit_task)) },
        text = {
            Column {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(stringResource(R.string.task_title)) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text(stringResource(R.string.task_description)) },
                    modifier = Modifier.fillMaxWidth(), maxLines = 3)
                Spacer(Modifier.height(8.dp))

                if (categories.isNotEmpty()) {
                    Text(stringResource(R.string.category), style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(selected = selectedCategoryId == null, onClick = { selectedCategoryId = null },
                                label = { Text(stringResource(R.string.all)) })
                        }
                        items(categories) { cat ->
                            val color = Color(android.graphics.Color.parseColor(cat.colorHex))
                            FilterChip(selected = selectedCategoryId == cat.id, onClick = { selectedCategoryId = cat.id },
                                label = { Text(cat.name) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = color.copy(alpha = 0.3f)))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                Text(stringResource(R.string.task_time), style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(selected = timePeriod == TimePeriod.ALL, onClick = { timePeriod = TimePeriod.ALL }, label = { Text(stringResource(R.string.no_time)) }) }
                    item { FilterChip(selected = timePeriod == TimePeriod.MORNING, onClick = { timePeriod = TimePeriod.MORNING }, label = { Text(stringResource(R.string.time_morning)) }) }
                    item { FilterChip(selected = timePeriod == TimePeriod.AFTERNOON, onClick = { timePeriod = TimePeriod.AFTERNOON }, label = { Text(stringResource(R.string.time_afternoon)) }) }
                    item { FilterChip(selected = timePeriod == TimePeriod.EVENING, onClick = { timePeriod = TimePeriod.EVENING }, label = { Text(stringResource(R.string.time_evening)) }) }
                    item { FilterChip(selected = timePeriod == TimePeriod.NIGHT, onClick = { timePeriod = TimePeriod.NIGHT }, label = { Text(stringResource(R.string.time_night)) }) }
                }
                Spacer(Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = scheduledTime, onValueChange = { scheduledTime = it },
                        label = { Text(stringResource(R.string.specific_time)) },
                        modifier = Modifier.weight(1f), singleLine = true, enabled = false,
                        placeholder = { Text(stringResource(R.string.pick_time)) })
                    Button(onClick = {
                        val cal = Calendar.getInstance()
                        TimePickerDialog(ctx, { _, hour, minute ->
                            scheduledTime = String.format("%02d:%02d", hour, minute)
                        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
                    }) {
                        Icon(Icons.Default.AccessTime, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.pick_time))
                    }
                }
                Spacer(Modifier.height(8.dp))

                Text(stringResource(R.string.priority_label), style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { PriorityButton(TaskPriority.LOW, priority, PriorityLow, R.string.priority_low) { priority = it } }
                    item { PriorityButton(TaskPriority.MEDIUM, priority, PriorityMedium, R.string.priority_medium) { priority = it } }
                    item { PriorityButton(TaskPriority.HIGH, priority, PriorityHigh, R.string.priority_high) { priority = it } }
                    item { PriorityButton(TaskPriority.URGENT, priority, PriorityUrgent, R.string.priority_urgent) { priority = it } }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    val newTask = if (task != null) {
                        task.copy(title = title, description = description, priority = priority, status = status,
                            timePeriod = timePeriod, scheduledTime = scheduledTime.takeIf { it.isNotEmpty() },
                            categoryId = selectedCategoryId, updatedAt = System.currentTimeMillis())
                    } else {
                        TaskEntity(title = title, description = description, priority = priority, status = status,
                            timePeriod = timePeriod, scheduledTime = scheduledTime.takeIf { it.isNotEmpty() }, categoryId = selectedCategoryId)
                    }
                    onSave(newTask)
                }
            }, enabled = title.isNotBlank()) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel)) } })
}

@Composable
fun PriorityButton(priority: TaskPriority, selected: TaskPriority, color: Color, @androidx.annotation.StringRes labelRes: Int, onSelect: (TaskPriority) -> Unit) {
    FilterChip(selected = priority == selected, onClick = { onSelect(priority) },
        label = { Text(stringResource(labelRes), color = if (priority == selected) Color.White else MaterialTheme.colorScheme.onSurface) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = color))
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
