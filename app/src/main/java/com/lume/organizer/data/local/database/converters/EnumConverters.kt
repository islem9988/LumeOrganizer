package com.lume.organizer.data.local.database.converters

import androidx.room.TypeConverter
import com.lume.organizer.data.model.RecurrenceType
import com.lume.organizer.data.model.IdeaStatus
import com.lume.organizer.data.model.ProjectStatus
import com.lume.organizer.data.model.TaskPriority
import com.lume.organizer.data.model.TaskStatus
import com.lume.organizer.data.model.ThemeMode
import com.lume.organizer.data.model.TimePeriod

class EnumConverters {

    @TypeConverter
    fun fromTaskPriority(value: TaskPriority): String = value.name

    @TypeConverter
    fun toTaskPriority(value: String): TaskPriority = TaskPriority.valueOf(value)

    @TypeConverter
    fun fromTaskStatus(value: TaskStatus): String = value.name

    @TypeConverter
    fun toTaskStatus(value: String): TaskStatus = TaskStatus.valueOf(value)

    @TypeConverter
    fun fromProjectStatus(value: ProjectStatus): String = value.name

    @TypeConverter
    fun toProjectStatus(value: String): ProjectStatus = ProjectStatus.valueOf(value)

    @TypeConverter
    fun fromIdeaStatus(value: IdeaStatus): String = value.name

    @TypeConverter
    fun toIdeaStatus(value: String): IdeaStatus = IdeaStatus.valueOf(value)

    @TypeConverter
    fun fromThemeMode(value: ThemeMode): String = value.name

    @TypeConverter
    fun toThemeMode(value: String): ThemeMode = ThemeMode.valueOf(value)

    @TypeConverter
    fun fromRecurrenceType(value: RecurrenceType): String = value.name

    @TypeConverter
    fun toRecurrenceType(value: String): RecurrenceType = RecurrenceType.valueOf(value)

    @TypeConverter
    fun fromTimePeriod(value: TimePeriod): String = value.name

    @TypeConverter
    fun toTimePeriod(value: String): TimePeriod = TimePeriod.valueOf(value)
}
