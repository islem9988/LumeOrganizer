package com.lume.organizer.data.repository

import com.lume.organizer.data.local.dao.IdeaDao
import com.lume.organizer.data.local.entity.IdeaEntity
import com.lume.organizer.data.model.IdeaStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IdeaRepository @Inject constructor(
    private val ideaDao: IdeaDao
) {
    val allIdeas: Flow<List<IdeaEntity>> = ideaDao.getAllIdeas()
    val totalIdeaCount: Flow<Int> = ideaDao.getTotalIdeaCount()
    val favoriteIdeas: Flow<List<IdeaEntity>> = ideaDao.getFavoriteIdeas()

    fun getIdeasByStatus(status: IdeaStatus): Flow<List<IdeaEntity>> =
        ideaDao.getIdeasByStatus(status)

    fun getIdeasByCategory(category: String): Flow<List<IdeaEntity>> =
        ideaDao.getIdeasByCategory(category)

    fun searchIdeas(query: String): Flow<List<IdeaEntity>> =
        ideaDao.searchIdeas(query)

    suspend fun getIdeaById(id: String): IdeaEntity? = ideaDao.getIdeaById(id)

    suspend fun insertIdea(idea: IdeaEntity): Long = ideaDao.insertIdea(idea)

    suspend fun updateIdea(idea: IdeaEntity) = ideaDao.updateIdea(idea)

    suspend fun deleteIdea(idea: IdeaEntity) = ideaDao.deleteIdea(idea)

    suspend fun deleteIdeaById(id: String) = ideaDao.deleteIdeaById(id)

    suspend fun toggleFavorite(id: String, isFavorite: Boolean) =
        ideaDao.toggleFavorite(id, isFavorite)

    suspend fun deleteAllIdeas() = ideaDao.deleteAllIdeas()
}
