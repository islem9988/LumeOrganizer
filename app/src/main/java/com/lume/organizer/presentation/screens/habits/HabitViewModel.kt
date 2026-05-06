package com.lume.organizer.presentation.screens.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lume.organizer.data.local.entity.HabitEntity
import com.lume.organizer.data.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class HabitUiState(
    val habits: List<HabitData> = emptyList(),
    val isLoading: Boolean = true,
    val showAddEditDialog: Boolean = false,
    val selectedHabit: HabitEntity? = null
)

data class HabitData(
    val habit: HabitEntity,
    val isCompletedToday: Boolean = false,
    val currentStreak: Int = 0,
    val completionsThisWeek: Int = 0
)

@HiltViewModel
class HabitViewModel @Inject constructor(
    private val habitRepository: HabitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState: StateFlow<HabitUiState> = _uiState.asStateFlow()

    init {
        loadHabits()
    }

    private fun loadHabits() {
        viewModelScope.launch {
            habitRepository.allHabits.onEach { habits ->
                val startOfWeek = getStartOfWeek()
                val endOfWeek = System.currentTimeMillis()
                val todayStart = getStartOfDay()
                val todayEnd = getEndOfDay()

                val habitDataList = habits.map { habit ->
                    val isCompletedToday = habitRepository.isCompletedForDate(habit.id, todayStart)
                    val streak = calculateStreak(habit.id)
                    HabitData(
                        habit = habit,
                        isCompletedToday = isCompletedToday,
                        currentStreak = streak,
                        completionsThisWeek = 0
                    )
                }

                _uiState.value = _uiState.value.copy(
                    habits = habitDataList,
                    isLoading = false
                )
            }.launchIn(viewModelScope)
        }
    }

    private suspend fun calculateStreak(habitId: String): Int {
        var streak = 0
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        for (i in 0 until 365) {
            val date = calendar.timeInMillis
            if (habitRepository.isCompletedForDate(habitId, date)) {
                streak++
                calendar.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }

    fun toggleHabit(habitId: String) {
        viewModelScope.launch {
            val todayStart = getStartOfDay()
            val isCompleted = habitRepository.isCompletedForDate(habitId, todayStart)

            if (isCompleted) {
                habitRepository.uncompleteHabit(habitId, todayStart)
            } else {
                habitRepository.completeHabit(habitId, todayStart)
            }
        }
    }

    fun addHabit(habit: HabitEntity) {
        viewModelScope.launch {
            habitRepository.insertHabit(habit)
        }
    }

    fun updateHabit(habit: HabitEntity) {
        viewModelScope.launch {
            habitRepository.updateHabit(habit.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            habitRepository.deleteHabit(habit)
        }
    }

    fun showAddDialog() {
        _uiState.value = _uiState.value.copy(showAddEditDialog = true, selectedHabit = null)
    }

    fun showEditDialog(habit: HabitEntity) {
        _uiState.value = _uiState.value.copy(showAddEditDialog = true, selectedHabit = habit)
    }

    fun dismissDialog() {
        _uiState.value = _uiState.value.copy(showAddEditDialog = false, selectedHabit = null)
    }

    private fun getStartOfDay(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getEndOfDay(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }

    private fun getStartOfWeek(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
