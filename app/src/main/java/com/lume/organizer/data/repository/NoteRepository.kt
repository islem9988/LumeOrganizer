package com.lume.organizer.data.repository

import com.lume.organizer.data.local.dao.NoteDao
import com.lume.organizer.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepository @Inject constructor(
    private val noteDao: NoteDao
) {
    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()
    suspend fun addNote(note: NoteEntity) = noteDao.insertNote(note)
    suspend fun deleteNote(note: NoteEntity) = noteDao.deleteNote(note)
    suspend fun clearAll() = noteDao.deleteAllNotes()
}
