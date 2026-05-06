package com.lume.organizer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val date: Long,
    val time: String = "12:00",
    val location: String = "",
    val withPerson: String = "",
    val notes: String = "",
    val reminderEnabled: Boolean = false,
    val reminderMinutes: Int = 15,
    val colorHex: String = "#6366F1",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
