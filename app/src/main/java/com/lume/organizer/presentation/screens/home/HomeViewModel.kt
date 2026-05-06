package com.lume.organizer.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lume.organizer.data.local.entity.TaskEntity
import com.lume.organizer.data.model.TaskStatus
import com.lume.organizer.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class HomeUiState(
    val greetingHour: Int = 0,
    val todayTasks: List<TaskEntity> = emptyList(),
    val upcomingTasks: List<TaskEntity> = emptyList(),
    val overdueTasks: List<TaskEntity> = emptyList(),
    val completedToday: Int = 0,
    val totalPending: Int = 0,
    val productivityScore: Float = 0f,
    val isLoading: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val taskRepo: TaskRepository
) : ViewModel() {
    private val _ui = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val tasksFlow = taskRepo.allTasks
                val completedFlow = taskRepo.completedTaskCount
                val pendingFlow = taskRepo.pendingTaskCount
                val overdueFlow = taskRepo.getOverdueTasks()

                combine(tasksFlow, completedFlow, pendingFlow, overdueFlow) { tasks, completed, pending, overdue ->
                    updateUiState(tasks, completed, pending, overdue)
                }.collect { _ui.value = it }
            } catch (e: Exception) {
                _ui.value = HomeUiState(isLoading = false)
            }
        }
    }

    private fun updateUiState(tasks: List<TaskEntity>, completed: Int, pending: Int, overdue: List<TaskEntity>): HomeUiState {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val startOfDay = cal.timeInMillis
        val endOfDay = startOfDay + 86399999
        val today = tasks.filter { it.dueDate != null && it.dueDate!! in startOfDay..endOfDay }
        val upcoming = tasks.filter { it.dueDate != null && it.dueDate!! > endOfDay &&
            it.status != TaskStatus.COMPLETED && it.status != TaskStatus.ARCHIVED }.sortedBy { it.dueDate }
        val compToday = tasks.count { it.completedAt != null && it.completedAt!! >= startOfDay }
        val total = tasks.filter { it.status != TaskStatus.ARCHIVED }.size
        val score = if (total > 0) (completed.toFloat() / total) * 100 else 0f
        return HomeUiState(hour, today, upcoming, overdue, compToday, pending, score.coerceIn(0f, 100f), false)
    }
}
