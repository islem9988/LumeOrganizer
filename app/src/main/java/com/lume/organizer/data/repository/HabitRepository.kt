package com.lume.organizer.data.repository

import com.lume.organizer.data.local.dao.HabitDao
import com.lume.organizer.data.local.entity.HabitCompletionEntity
import com.lume.organizer.data.local.entity.HabitEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepository @Inject constructor(
    private val habitDao: HabitDao
) {
    val allHabits: Flow<List<HabitEntity>> = habitDao.getAllHabits()

    fun getCompletionsForHabit(habitId: String, start: Long, end: Long): Flow<List<HabitCompletionEntity>> =
        habitDao.getCompletionsForHabit(habitId, start, end)

    suspend fun getHabitById(id: String): HabitEntity? = habitDao.getHabitById(id)

    suspend fun isCompletedForDate(habitId: String, date: Long): Boolean =
        habitDao.isCompletedForDate(habitId, date) > 0

    suspend fun insertHabit(habit: HabitEntity): Long = habitDao.insertHabit(habit)

    suspend fun updateHabit(habit: HabitEntity) = habitDao.updateHabit(habit)

    suspend fun deleteHabit(habit: HabitEntity) = habitDao.deleteHabit(habit)

    suspend fun deleteHabitById(id: String) = habitDao.deleteHabitById(id)

    suspend fun completeHabit(habitId: String, date: Long = System.currentTimeMillis(), notes: String = ""): Long {
        val completion = HabitCompletionEntity(
            habitId = habitId,
            date = date,
            notes = notes
        )
        return habitDao.insertCompletion(completion)
    }

    suspend fun uncompleteHabit(habitId: String, date: Long) {
        val completion = habitDao.getCompletionForDate(habitId, date)
        completion?.let { habitDao.deleteCompletion(it) }
    }

    suspend fun deleteAllHabits() = habitDao.deleteAllHabits()
}
