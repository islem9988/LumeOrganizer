package com.lume.organizer.data.local.database.converters

import androidx.room.TypeConverter

class ListConverters {

    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString("|")

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split("|").filter { it.isNotEmpty() }
}
