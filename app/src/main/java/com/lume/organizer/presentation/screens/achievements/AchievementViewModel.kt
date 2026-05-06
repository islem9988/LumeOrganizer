package com.lume.organizer.presentation.screens.achievements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lume.organizer.data.local.entity.AchievementEntity
import com.lume.organizer.data.repository.AchievementRepository
import com.lume.organizer.data.repository.HabitRepository
import com.lume.organizer.data.repository.IdeaRepository
import com.lume.organizer.data.repository.ProjectRepository
import com.lume.organizer.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AchievementUiState(
    val achievements: List<AchievementEntity> = emptyList(),
    val unlockedCount: Int = 0,
    val totalCount: Int = 0,
    val isLoading: Boolean = true
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val type: String,
    val requirement: Int
)

@HiltViewModel
class AchievementViewModel @Inject constructor(
    private val achievementRepository: AchievementRepository,
    private val taskRepository: TaskRepository,
    private val projectRepository: ProjectRepository,
    private val ideaRepository: IdeaRepository,
    private val habitRepository: HabitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AchievementUiState())
    val uiState: StateFlow<AchievementUiState> = _uiState.asStateFlow()

    init {
        loadAchievements()
        checkAndUnlockAchievements()
    }

    private fun loadAchievements() {
        viewModelScope.launch {
            achievementRepository.allAchievements.collect { achievements ->
                _uiState.value = _uiState.value.copy(
                    achievements = achievements,
                    unlockedCount = achievements.count { it.unlocked },
                    totalCount = achievements.size,
                    isLoading = false
                )
            }
        }
    }

    private fun checkAndUnlockAchievements() {
        val achievements = listOf(
            AchievementDef("first_task", "First Step", "Complete your first task", "task", 1),
            AchievementDef("ten_tasks", "Getting Things Done", "Complete 10 tasks", "task", 10),
            AchievementDef("fifty_tasks", "Productivity Master", "Complete 50 tasks", "task", 50),
            AchievementDef("hundred_tasks", "Legend", "Complete 100 tasks", "task", 100),
            AchievementDef("first_project", "Project Starter", "Create your first project", "project", 1),
            AchievementDef("five_projects", "Project Manager", "Create 5 projects", "project", 5),
            AchievementDef("first_idea", "Idea Spark", "Create your first idea", "idea", 1),
            AchievementDef("ten_ideas", "Creative Mind", "Create 10 ideas", "idea", 10),
            AchievementDef("first_habit", "Habit Builder", "Create your first habit", "habit", 1)
        )

        viewModelScope.launch {
            combine(
                taskRepository.completedTaskCount,
                projectRepository.totalProjectCount,
                ideaRepository.totalIdeaCount,
                habitRepository.allHabits
            ) { completedTasks, projects, ideas, habits ->
                achievements.forEach { def ->
                    val count = when (def.type) {
                        "task" -> completedTasks
                        "project" -> projects
                        "idea" -> ideas
                        "habit" -> habits.size
                        else -> 0
                    }

                    if (count >= def.requirement) {
                        val existing = achievementRepository.getAchievementById(def.id)
                        if (existing == null) {
                            achievementRepository.insertAchievement(
                                AchievementEntity(
                                    id = def.id,
                                    title = def.title,
                                    description = def.description,
                                    type = def.type,
                                    requirement = def.requirement,
                                    unlocked = true,
                                    unlockedAt = System.currentTimeMillis()
                                )
                            )
                        } else if (!existing.unlocked) {
                            achievementRepository.unlockAchievement(def.id)
                        }
                    }
                }
            }.collect { }
        }
    }
}
