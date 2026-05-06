package com.lume.organizer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lume.organizer.data.model.TaskPriority
import com.lume.organizer.data.model.TaskStatus
import com.lume.organizer.data.model.RecurrenceType
import com.lume.organizer.data.model.TimePeriod
import java.util.UUID

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val status: TaskStatus = TaskStatus.NOT_STARTED,
    val categoryId: String? = null,
    val projectId: String? = null,
    val dueDate: Long? = null,
    val timePeriod: TimePeriod = TimePeriod.ALL,
    val scheduledTime: String? = null,
    val reminderTime: Long? = null,
    val isReminderEnabled: Boolean = false,
    val isSubtask: Boolean = false,
    val parentTaskId: String? = null,
    val orderIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val tags: List<String> = emptyList(),
    val colorHex: String? = null,
    val recurrenceType: RecurrenceType = RecurrenceType.NONE,
    val recurrenceEndDate: Long? = null
)
