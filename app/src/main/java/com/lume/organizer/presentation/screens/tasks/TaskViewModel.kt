package com.lume.organizer.presentation.screens.tasks

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lume.organizer.data.local.entity.CategoryEntity
import com.lume.organizer.data.local.entity.TaskEntity
import com.lume.organizer.data.model.TaskPriority
import com.lume.organizer.data.model.TaskStatus
import com.lume.organizer.data.model.TimePeriod
import com.lume.organizer.data.repository.CategoryRepository
import com.lume.organizer.data.repository.TaskRepository
import com.lume.organizer.notification.NotificationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TaskUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val filteredTasks: List<TaskEntity> = emptyList(),
    val isLoading: Boolean = true,
    val showCompleted: Boolean = false,
    val selectedTimePeriod: TimePeriod = TimePeriod.ALL,
    val selectedCategoryId: String? = null,
    val selectedPriority: TaskPriority? = null,
    val searchQuery: String = "",
    val selectedTask: TaskEntity? = null,
    val showAddEditDialog: Boolean = false,
    val showDeleteConfirmation: Boolean = false,
    val taskToDelete: TaskEntity? = null
)

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskRepo: TaskRepository,
    private val categoryRepo: CategoryRepository,
    private val app: Application
) : ViewModel() {
    private val _ui = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _ui.asStateFlow()
    private val notificationHelper = NotificationHelper(app.applicationContext)

    init { loadTasks() }

    private fun loadTasks() {
        combine(taskRepo.allTasks, categoryRepo.allCategories) { tasks, cats ->
            Pair(tasks, cats)
        }.onEach { (tasks, cats) ->
            _ui.value = _ui.value.copy(
                tasks = tasks,
                categories = cats,
                filteredTasks = applyFilters(tasks),
                isLoading = false
            )
        }.launchIn(viewModelScope)
    }

    private fun applyFilters(tasks: List<TaskEntity>): List<TaskEntity> {
        var f = tasks
        if (_ui.value.showCompleted) {
            f = f.filter { it.status == TaskStatus.COMPLETED }
        } else {
            f = f.filter { it.status != TaskStatus.COMPLETED }
        }
        if (_ui.value.selectedTimePeriod != TimePeriod.ALL) {
            f = f.filter { it.timePeriod == _ui.value.selectedTimePeriod }
        }
        _ui.value.selectedCategoryId?.let { catId ->
            f = f.filter { it.categoryId == catId }
        }
        _ui.value.selectedPriority?.let { p -> f = f.filter { it.priority == p } }
        val q = _ui.value.searchQuery
        if (q.isNotBlank()) f = f.filter { it.title.contains(q, true) || it.description.contains(q, true) }
        return f.sortedWith(compareBy({ it.timePeriod }, { it.createdAt }))
    }

    fun toggleCompleted() { _ui.value = _ui.value.copy(showCompleted = !_ui.value.showCompleted); applyFilter() }
    fun setTimePeriod(period: TimePeriod) { _ui.value = _ui.value.copy(selectedTimePeriod = period); applyFilter() }
    fun setCategory(catId: String?) { _ui.value = _ui.value.copy(selectedCategoryId = catId); applyFilter() }
    fun setPriorityFilter(p: TaskPriority?) { _ui.value = _ui.value.copy(selectedPriority = p); applyFilter() }
    fun setSearchQuery(q: String) { _ui.value = _ui.value.copy(searchQuery = q); applyFilter() }
    private fun applyFilter() { _ui.value = _ui.value.copy(filteredTasks = applyFilters(_ui.value.tasks)) }

    fun addTask(t: TaskEntity) {
        viewModelScope.launch {
            taskRepo.insertTask(t)
            if (t.isReminderEnabled && t.dueDate != null) {
                notificationHelper.scheduleTaskReminder(t.id, t.title, t.dueDate)
            }
        }
    }
    fun updateTask(t: TaskEntity) {
        viewModelScope.launch {
            taskRepo.updateTask(t.copy(updatedAt = System.currentTimeMillis()))
            notificationHelper.cancelTaskReminder(t.id)
            if (t.isReminderEnabled && t.dueDate != null) {
                notificationHelper.scheduleTaskReminder(t.id, t.title, t.dueDate)
            }
        }
    }
    fun deleteTask(t: TaskEntity) {
        viewModelScope.launch {
            taskRepo.deleteTask(t)
            notificationHelper.cancelTaskReminder(t.id)
        }
    }
    fun completeTask(id: String) { viewModelScope.launch { taskRepo.completeTask(id) } }
    fun uncompleteTask(id: String) { viewModelScope.launch { taskRepo.uncompleteTask(id) } }
    fun showAddDialog() { _ui.value = _ui.value.copy(showAddEditDialog = true, selectedTask = null) }
    fun showEditDialog(t: TaskEntity) { _ui.value = _ui.value.copy(showAddEditDialog = true, selectedTask = t) }
    fun dismissDialog() { _ui.value = _ui.value.copy(showAddEditDialog = false, selectedTask = null) }
    fun showDeleteConfirmation(t: TaskEntity) { _ui.value = _ui.value.copy(showDeleteConfirmation = true, taskToDelete = t) }
    fun dismissDeleteConfirmation() { _ui.value = _ui.value.copy(showDeleteConfirmation = false, taskToDelete = null) }
    fun confirmDelete() { _ui.value.taskToDelete?.let { deleteTask(it) }; dismissDeleteConfirmation() }

    fun getTaskCountForCategory(catId: String): Int = _ui.value.tasks.count { it.categoryId == catId && it.status != TaskStatus.COMPLETED }
}
