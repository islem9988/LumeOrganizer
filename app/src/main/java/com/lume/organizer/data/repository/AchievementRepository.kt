package com.lume.organizer.data.repository

import com.lume.organizer.data.local.dao.AchievementDao
import com.lume.organizer.data.local.entity.AchievementEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AchievementRepository @Inject constructor(
    private val achievementDao: AchievementDao
) {
    val allAchievements: Flow<List<AchievementEntity>> = achievementDao.getAllAchievements()
    val unlockedAchievements: Flow<List<AchievementEntity>> = achievementDao.getUnlockedAchievements()
    val lockedAchievements: Flow<List<AchievementEntity>> = achievementDao.getLockedAchievements()

    suspend fun getAchievementById(id: String): AchievementEntity? =
        achievementDao.getAchievementById(id)

    suspend fun insertAchievement(achievement: AchievementEntity): Long =
        achievementDao.insertAchievement(achievement)

    suspend fun unlockAchievement(id: String) =
        achievementDao.unlockAchievement(id)

    suspend fun deleteAllAchievements() =
        achievementDao.deleteAllAchievements()
}
