package com.lume.organizer.presentation.screens.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lume.organizer.data.local.entity.ProjectEntity
import com.lume.organizer.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProjectUiState(
    val projects: List<ProjectEntity> = emptyList(),
    val isLoading: Boolean = true,
    val showAddEditDialog: Boolean = false,
    val selectedProject: ProjectEntity? = null
)

@HiltViewModel
class ProjectViewModel @Inject constructor(private val repo: ProjectRepository) : ViewModel() {
    private val _ui = MutableStateFlow(ProjectUiState())
    val uiState: StateFlow<ProjectUiState> = _ui.asStateFlow()
    init { viewModelScope.launch { repo.allProjects.collect { _ui.value = _ui.value.copy(projects = it, isLoading = false) } } }
    fun addProject(p: ProjectEntity) { viewModelScope.launch { repo.insertProject(p) } }
    fun updateProject(p: ProjectEntity) { viewModelScope.launch { repo.updateProject(p.copy(updatedAt = System.currentTimeMillis())) } }
    fun deleteProject(p: ProjectEntity) { viewModelScope.launch { repo.deleteProject(p) } }
    fun showAddDialog() { _ui.value = _ui.value.copy(showAddEditDialog = true, selectedProject = null) }
    fun showEditDialog(p: ProjectEntity) { _ui.value = _ui.value.copy(showAddEditDialog = true, selectedProject = p) }
    fun dismissDialog() { _ui.value = _ui.value.copy(showAddEditDialog = false, selectedProject = null) }
}
