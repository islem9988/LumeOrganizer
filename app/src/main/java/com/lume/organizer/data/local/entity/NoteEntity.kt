package com.lume.organizer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val content: String = "",
    val imagePath: String? = null,
    val pdfPath: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
