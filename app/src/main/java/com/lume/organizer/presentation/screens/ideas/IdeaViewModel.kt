package com.lume.organizer.presentation.screens.ideas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lume.organizer.data.local.entity.IdeaEntity
import com.lume.organizer.data.repository.IdeaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class IdeaUiState(
    val ideas: List<IdeaEntity> = emptyList(),
    val isLoading: Boolean = true,
    val showAddEditDialog: Boolean = false,
    val selectedIdea: IdeaEntity? = null
)

@HiltViewModel
class IdeaViewModel @Inject constructor(private val repo: IdeaRepository) : ViewModel() {
    private val _ui = MutableStateFlow(IdeaUiState())
    val uiState: StateFlow<IdeaUiState> = _ui.asStateFlow()
    init { viewModelScope.launch { repo.allIdeas.collect { _ui.value = _ui.value.copy(ideas = it, isLoading = false) } } }
    fun addIdea(i: IdeaEntity) { viewModelScope.launch { repo.insertIdea(i) } }
    fun updateIdea(i: IdeaEntity) { viewModelScope.launch { repo.updateIdea(i.copy(updatedAt = System.currentTimeMillis())) } }
    fun deleteIdea(i: IdeaEntity) { viewModelScope.launch { repo.deleteIdea(i) } }
    fun toggleFavorite(id: String, fav: Boolean) { viewModelScope.launch { repo.toggleFavorite(id, fav) } }
    fun showAddDialog() { _ui.value = _ui.value.copy(showAddEditDialog = true, selectedIdea = null) }
    fun showEditDialog(i: IdeaEntity) { _ui.value = _ui.value.copy(showAddEditDialog = true, selectedIdea = i) }
    fun dismissDialog() { _ui.value = _ui.value.copy(showAddEditDialog = false, selectedIdea = null) }
}
