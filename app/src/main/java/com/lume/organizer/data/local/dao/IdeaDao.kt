package com.lume.organizer.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lume.organizer.data.local.entity.IdeaEntity
import com.lume.organizer.data.model.IdeaStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface IdeaDao {

    @Query("SELECT * FROM ideas ORDER BY createdAt DESC")
    fun getAllIdeas(): Flow<List<IdeaEntity>>

    @Query("SELECT * FROM ideas WHERE status = :status ORDER BY createdAt DESC")
    fun getIdeasByStatus(status: IdeaStatus): Flow<List<IdeaEntity>>

    @Query("SELECT * FROM ideas WHERE category = :category ORDER BY createdAt DESC")
    fun getIdeasByCategory(category: String): Flow<List<IdeaEntity>>

    @Query("SELECT * FROM ideas WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoriteIdeas(): Flow<List<IdeaEntity>>

    @Query("SELECT * FROM ideas WHERE id = :id")
    suspend fun getIdeaById(id: String): IdeaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdea(idea: IdeaEntity): Long

    @Update
    suspend fun updateIdea(idea: IdeaEntity)

    @Delete
    suspend fun deleteIdea(idea: IdeaEntity)

    @Query("DELETE FROM ideas WHERE id = :id")
    suspend fun deleteIdeaById(id: String)

    @Query("UPDATE ideas SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: String, isFavorite: Boolean)

    @Query("SELECT COUNT(*) FROM ideas")
    fun getTotalIdeaCount(): Flow<Int>

    @Query("SELECT * FROM ideas WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    fun searchIdeas(query: String): Flow<List<IdeaEntity>>

    @Query("DELETE FROM ideas")
    suspend fun deleteAllIdeas()

    @Query("SELECT * FROM ideas ORDER BY createdAt DESC")
    suspend fun getAllIdeasSync(): List<IdeaEntity>
}
