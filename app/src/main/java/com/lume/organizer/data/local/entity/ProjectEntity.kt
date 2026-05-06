package com.lume.organizer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lume.organizer.data.model.ProjectStatus
import java.util.UUID

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val status: ProjectStatus = ProjectStatus.PLANNING,
    val colorHex: String = "#6366F1",
    val icon: String = "folder",
    val startDate: Long? = null,
    val endDate: Long? = null,
    val orderIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
