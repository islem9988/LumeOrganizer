package com.lume.organizer.data.repository

import com.lume.organizer.data.local.dao.ProjectDao
import com.lume.organizer.data.local.entity.ProjectEntity
import com.lume.organizer.data.model.ProjectStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepository @Inject constructor(
    private val projectDao: ProjectDao
) {
    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()
    val totalProjectCount: Flow<Int> = projectDao.getTotalProjectCount()
    val completedProjectCount: Flow<Int> = projectDao.getCompletedProjectCount()

    fun getProjectsByStatus(status: ProjectStatus): Flow<List<ProjectEntity>> =
        projectDao.getProjectsByStatus(status)

    fun searchProjects(query: String): Flow<List<ProjectEntity>> =
        projectDao.searchProjects(query)

    suspend fun getProjectById(id: String): ProjectEntity? = projectDao.getProjectById(id)

    suspend fun insertProject(project: ProjectEntity): Long = projectDao.insertProject(project)

    suspend fun updateProject(project: ProjectEntity) = projectDao.updateProject(project)

    suspend fun deleteProject(project: ProjectEntity) = projectDao.deleteProject(project)

    suspend fun deleteProjectById(id: String) = projectDao.deleteProjectById(id)

    suspend fun deleteAllProjects() = projectDao.deleteAllProjects()
}
