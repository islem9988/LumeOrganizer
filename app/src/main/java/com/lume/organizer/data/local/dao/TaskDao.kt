package com.lume.organizer.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lume.organizer.data.local.entity.TaskEntity
import com.lume.organizer.data.model.TaskPriority
import com.lume.organizer.data.model.TaskStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks WHERE isSubtask = 0 ORDER BY orderIndex ASC, createdAt DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isSubtask = 0 AND status = :status ORDER BY orderIndex ASC")
    fun getTasksByStatus(status: TaskStatus): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isSubtask = 0 AND priority = :priority ORDER BY dueDate ASC")
    fun getTasksByPriority(priority: TaskPriority): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isSubtask = 0 AND categoryId = :categoryId ORDER BY orderIndex ASC")
    fun getTasksByCategory(categoryId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isSubtask = 0 AND projectId = :projectId ORDER BY orderIndex ASC")
    fun getTasksByProject(projectId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isSubtask = 0 AND parentTaskId = :parentId ORDER BY orderIndex ASC")
    fun getSubtasks(parentId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isSubtask = 0 AND dueDate BETWEEN :start AND :end ORDER BY dueDate ASC")
    fun getTasksByDateRange(start: Long, end: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isSubtask = 0 AND dueDate IS NOT NULL AND dueDate < :now AND status != 'COMPLETED' ORDER BY dueDate ASC")
    fun getOverdueTasks(now: Long = System.currentTimeMillis()): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isSubtask = 0 AND dueDate = :date ORDER BY priority DESC")
    fun getTasksForDate(date: Long): Flow<List<TaskEntity>>

    @Query("SELECT COUNT(*) FROM tasks WHERE isSubtask = 0")
    fun getTotalTaskCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE isSubtask = 0 AND status = 'COMPLETED'")
    fun getCompletedTaskCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE isSubtask = 0 AND status != 'COMPLETED' AND status != 'ARCHIVED'")
    fun getPendingTaskCount(): Flow<Int>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: String)

    @Query("UPDATE tasks SET status = 'COMPLETED', completedAt = :completedAt, updatedAt = :updatedAt WHERE id = :id")
    suspend fun completeTask(id: String, completedAt: Long = System.currentTimeMillis(), updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE tasks SET status = 'NOT_STARTED', completedAt = NULL, updatedAt = :updatedAt WHERE id = :id")
    suspend fun uncompleteTask(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM tasks WHERE isSubtask = 0 AND title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    fun searchTasks(query: String): Flow<List<TaskEntity>>

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    suspend fun getAllTasksSync(): List<TaskEntity>
}
