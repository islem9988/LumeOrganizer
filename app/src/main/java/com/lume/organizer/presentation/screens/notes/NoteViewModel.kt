package com.lume.organizer.presentation.screens.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lume.organizer.data.local.entity.NoteEntity
import com.lume.organizer.data.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NoteUiState(
    val notes: List<NoteEntity> = emptyList()
)

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val repo: NoteRepository
) : ViewModel() {
    private val _ui = MutableStateFlow(NoteUiState())
    val uiState: StateFlow<NoteUiState> = _ui.asStateFlow()

    init {
        repo.allNotes.onEach { notes -> _ui.value = NoteUiState(notes) }.launchIn(viewModelScope)
    }

    fun addNote(content: String, imagePath: String? = null) {
        viewModelScope.launch { repo.addNote(NoteEntity(content = content, imagePath = imagePath)) }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch { repo.deleteNote(note) }
    }
}
