package com.lume.organizer.presentation.screens.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lume.organizer.R
import com.lume.organizer.data.local.entity.TaskEntity
import com.lume.organizer.data.model.TaskPriority
import com.lume.organizer.data.model.TaskStatus
import com.lume.organizer.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PD(val labelResId: Int, val count: Int, val color: Long, val percentage: Float)
data class AnalyticsState(
    val totalTasks: Int = 0, val completedTasks: Int = 0, val pendingTasks: Int = 0,
    val totalProjects: Int = 0, val totalIdeas: Int = 0, val totalHabits: Int = 0,
    val productivityScore: Float = 0f,
    val priorityDist: List<PD> = emptyList(),
    val statusDist: List<PD> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    taskRepo: TaskRepository, projectRepo: ProjectRepository,
    ideaRepo: IdeaRepository, private val habitRepo: HabitRepository
) : ViewModel() {
    private val _ui = MutableStateFlow(AnalyticsState())
    val uiState: StateFlow<AnalyticsState> = _ui.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                taskRepo.allTasks,
                taskRepo.completedTaskCount,
                taskRepo.pendingTaskCount,
                projectRepo.totalProjectCount,
                ideaRepo.totalIdeaCount,
                habitRepo.allHabits
            ) { values: Array<Any> ->
                val tasks = values[0] as List<TaskEntity>
                val completed = values[1] as Int
                val pending = values[2] as Int
                val projects = values[3] as Int
                val ideas = values[4] as Int
                val habits = values[5] as List<com.lume.organizer.data.local.entity.HabitEntity>
                buildState(tasks, completed, pending, projects, ideas, habits.size)
            }.collect { _ui.value = it }
        }
    }

    private fun buildState(tasks: List<TaskEntity>, completed: Int, pending: Int,
        projects: Int, ideas: Int, habits: Int): AnalyticsState {
        val active = tasks.filter { it.status != TaskStatus.ARCHIVED }.size
        val score = if (active > 0) (completed.toFloat() / active) * 100 else 0f

        val pd = listOf(
            PD(R.string.urgent, tasks.count { it.priority == TaskPriority.URGENT }, 0xFFEF4444, 0f),
            PD(R.string.high, tasks.count { it.priority == TaskPriority.HIGH }, 0xFFF97316, 0f),
            PD(R.string.medium, tasks.count { it.priority == TaskPriority.MEDIUM }, 0xFFF59E0B, 0f),
            PD(R.string.low, tasks.count { it.priority == TaskPriority.LOW }, 0xFF22C55E, 0f)
        ).map { it.copy(percentage = if (active > 0) (it.count.toFloat() / active) * 100 else 0f) }

        val sd = listOf(
            PD(R.string.not_started, tasks.count { it.status == TaskStatus.NOT_STARTED }, 0xFF6B7280, 0f),
            PD(R.string.in_progress, tasks.count { it.status == TaskStatus.IN_PROGRESS }, 0xFF3B82F6, 0f),
            PD(R.string.completed, completed, 0xFF22C55E, 0f),
            PD(R.string.archived, tasks.count { it.status == TaskStatus.ARCHIVED }, 0xFF9CA3AF, 0f)
        ).map { it.copy(percentage = if (active > 0) (it.count.toFloat() / active) * 100 else 0f) }

        return AnalyticsState(active, completed, pending, projects, ideas, habits,
            score.coerceIn(0f, 100f), pd, sd, false)
    }
}
