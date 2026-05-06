package com.lume.organizer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lume.organizer.data.model.IdeaStatus
import java.util.UUID

@Entity(tableName = "ideas")
data class IdeaEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val status: IdeaStatus = IdeaStatus.NEW,
    val category: String = "",
    val tags: List<String> = emptyList(),
    val colorHex: String? = null,
    val isFavorite: Boolean = false,
    val attachments: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
