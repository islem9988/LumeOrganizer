package com.lume.organizer.util

import android.content.Context
import com.google.gson.GsonBuilder
import com.lume.organizer.data.local.entity.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

data class LumeBackupData(
    val version: Int = 2,
    val exportDate: String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
    val tasks: List<TaskEntity> = emptyList(),
    val projects: List<ProjectEntity> = emptyList(),
    val ideas: List<IdeaEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val appointments: List<AppointmentEntity> = emptyList()
)

class DataExportImport(private val context: Context) {
    private val gson = GsonBuilder().setPrettyPrinting().create()

    suspend fun exportToJson(tasks: List<TaskEntity>, projects: List<ProjectEntity>,
        ideas: List<IdeaEntity>, habits: List<HabitEntity>): Result<String> = withContext(Dispatchers.IO) {
        try {
            val data = LumeBackupData(tasks = tasks, projects = projects, ideas = ideas, habits = habits)
            val json = gson.toJson(data)
            val file = File(context.getExternalFilesDir(null), "lume_backup_${System.currentTimeMillis()}.json")
            file.writeText(json)
            Result.success(file.absolutePath)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun exportToString(tasks: List<TaskEntity>, projects: List<ProjectEntity>,
        ideas: List<IdeaEntity>, habits: List<HabitEntity>): Result<String> = withContext(Dispatchers.IO) {
        try {
            val data = LumeBackupData(tasks = tasks, projects = projects, ideas = ideas, habits = habits)
            Result.success(gson.toJson(data))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun importFromJson(json: String): Result<LumeBackupData> = withContext(Dispatchers.IO) {
        try { Result.success(gson.fromJson(json, LumeBackupData::class.java)) }
        catch (e: Exception) { Result.failure(e) }
    }
}
