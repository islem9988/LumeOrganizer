package com.lume.organizer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val icon: String = "star",
    val type: String = "",
    val requirement: Int = 0,
    val unlocked: Boolean = false,
    val unlockedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
