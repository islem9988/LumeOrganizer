package com.lume.organizer.data.repository

import com.lume.organizer.data.local.dao.TaskDao
import com.lume.organizer.data.local.entity.TaskEntity
import com.lume.organizer.data.model.TaskPriority
import com.lume.organizer.data.model.TaskStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao
) {
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()
    val totalTaskCount: Flow<Int> = taskDao.getTotalTaskCount()
    val completedTaskCount: Flow<Int> = taskDao.getCompletedTaskCount()
    val pendingTaskCount: Flow<Int> = taskDao.getPendingTaskCount()

    fun getTasksByStatus(status: TaskStatus): Flow<List<TaskEntity>> =
        taskDao.getTasksByStatus(status)

    fun getTasksByPriority(priority: TaskPriority): Flow<List<TaskEntity>> =
        taskDao.getTasksByPriority(priority)

    fun getTasksByCategory(categoryId: String): Flow<List<TaskEntity>> =
        taskDao.getTasksByCategory(categoryId)

    fun getTasksByProject(projectId: String): Flow<List<TaskEntity>> =
        taskDao.getTasksByProject(projectId)

    fun getSubtasks(parentId: String): Flow<List<TaskEntity>> =
        taskDao.getSubtasks(parentId)

    fun getTasksByDateRange(start: Long, end: Long): Flow<List<TaskEntity>> =
        taskDao.getTasksByDateRange(start, end)

    fun getOverdueTasks(): Flow<List<TaskEntity>> =
        taskDao.getOverdueTasks()

    fun getTasksForDate(date: Long): Flow<List<TaskEntity>> =
        taskDao.getTasksForDate(date)

    fun searchTasks(query: String): Flow<List<TaskEntity>> =
        taskDao.searchTasks(query)

    suspend fun getTaskById(id: String): TaskEntity? = taskDao.getTaskById(id)

    suspend fun insertTask(task: TaskEntity): Long = taskDao.insertTask(task)

    suspend fun updateTask(task: TaskEntity) = taskDao.updateTask(task)

    suspend fun deleteTask(task: TaskEntity) = taskDao.deleteTask(task)

    suspend fun deleteTaskById(id: String) = taskDao.deleteTaskById(id)

    suspend fun completeTask(id: String) = taskDao.completeTask(id)

    suspend fun uncompleteTask(id: String) = taskDao.uncompleteTask(id)

    suspend fun deleteAllTasks() = taskDao.deleteAllTasks()
}
