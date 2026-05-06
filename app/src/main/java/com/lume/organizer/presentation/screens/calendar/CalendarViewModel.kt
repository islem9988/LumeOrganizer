package com.lume.organizer.presentation.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lume.organizer.data.local.entity.TaskEntity
import com.lume.organizer.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class CalendarUiState(
    val selectedDate: Long = System.currentTimeMillis(),
    val tasksForSelectedDate: List<TaskEntity> = emptyList(),
    val monthlyTasks: Map<Long, List<TaskEntity>> = emptyMap(),
    val isLoading: Boolean = true
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        loadTasks()
    }

    private fun loadTasks() {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            val monthStart = calendar.timeInMillis

            calendar.add(Calendar.MONTH, 1)
            calendar.add(Calendar.DAY_OF_MONTH, -1)
            val monthEnd = calendar.timeInMillis

            taskRepository.getTasksByDateRange(monthStart, monthEnd).collect { tasks ->
                val monthlyMap = tasks.groupBy { it.dueDate ?: 0L }

                val selectedTasks = tasks.filter { task ->
                    task.dueDate != null && isSameDay(task.dueDate!!, _uiState.value.selectedDate)
                }

                _uiState.value = _uiState.value.copy(
                    tasksForSelectedDate = selectedTasks,
                    monthlyTasks = monthlyMap,
                    isLoading = false
                )
            }
        }
    }

    fun selectDate(date: Long) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
        val tasks = _uiState.value.monthlyTasks.values.flatten()
        val selectedTasks = tasks.filter { task ->
            task.dueDate != null && isSameDay(task.dueDate!!, date)
        }
        _uiState.value = _uiState.value.copy(tasksForSelectedDate = selectedTasks)
    }

    private fun isSameDay(time1: Long, time2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = time1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = time2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}
