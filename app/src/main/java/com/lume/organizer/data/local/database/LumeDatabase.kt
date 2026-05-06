package com.lume.organizer.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.lume.organizer.data.local.dao.*
import com.lume.organizer.data.local.database.converters.EnumConverters
import com.lume.organizer.data.local.database.converters.ListConverters
import com.lume.organizer.data.local.entity.*

@Database(
    entities = [TaskEntity::class, ProjectEntity::class, IdeaEntity::class,
        CategoryEntity::class, HabitEntity::class, HabitCompletionEntity::class,
        AchievementEntity::class, NoteEntity::class, AppointmentEntity::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(EnumConverters::class, ListConverters::class)
abstract class LumeDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun projectDao(): ProjectDao
    abstract fun ideaDao(): IdeaDao
    abstract fun categoryDao(): CategoryDao
    abstract fun habitDao(): HabitDao
    abstract fun achievementDao(): AchievementDao
    abstract fun noteDao(): NoteDao
    abstract fun appointmentDao(): AppointmentDao
}
