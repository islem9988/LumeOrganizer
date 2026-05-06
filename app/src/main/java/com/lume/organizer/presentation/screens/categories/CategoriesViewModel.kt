package com.lume.organizer.presentation.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lume.organizer.data.local.entity.CategoryEntity
import com.lume.organizer.data.local.entity.TaskEntity
import com.lume.organizer.data.repository.CategoryRepository
import com.lume.organizer.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoriesUiState(
    val categories: List<CategoryEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val isLoading: Boolean = false,
    val showAddEditDialog: Boolean = false,
    val selectedCategory: CategoryEntity? = null,
    val showDeleteConfirmation: Boolean = false
)

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val categoryRepo: CategoryRepository,
    private val taskRepo: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    init {
        combine(categoryRepo.allCategories, taskRepo.allTasks) { categories, tasks ->
            categories to tasks
        }.onEach { (categories, tasks) ->
            _uiState.value = _uiState.value.copy(
                categories = categories,
                tasks = tasks,
                isLoading = false
            )
        }.launchIn(viewModelScope)
    }

    fun showAddDialog() {
        _uiState.value = _uiState.value.copy(showAddEditDialog = true, selectedCategory = null)
    }

    fun showEditDialog(category: CategoryEntity) {
        _uiState.value = _uiState.value.copy(showAddEditDialog = true, selectedCategory = category)
    }

    fun dismissDialog() {
        _uiState.value = _uiState.value.copy(showAddEditDialog = false, selectedCategory = null)
    }

    fun addCategory(category: CategoryEntity) {
        viewModelScope.launch { categoryRepo.insertCategory(category) }
    }

    fun updateCategory(category: CategoryEntity) {
        viewModelScope.launch { categoryRepo.updateCategory(category) }
    }

    fun deleteCategory(category: CategoryEntity) {
        _uiState.value = _uiState.value.copy(showDeleteConfirmation = true, selectedCategory = category)
    }

    fun confirmDelete() {
        viewModelScope.launch {
            _uiState.value.selectedCategory?.let { categoryRepo.deleteCategory(it) }
            _uiState.value = _uiState.value.copy(showDeleteConfirmation = false, selectedCategory = null)
        }
    }

    fun dismissDeleteConfirmation() {
        _uiState.value = _uiState.value.copy(showDeleteConfirmation = false, selectedCategory = null)
    }

    fun getTaskCountForCategory(categoryId: String): Int {
        return _uiState.value.tasks.count { it.categoryId == categoryId && it.status != com.lume.organizer.data.model.TaskStatus.COMPLETED }
    }
}
