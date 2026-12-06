package com.znraznra.candy.data.repository

import com.znraznra.candy.data.dao.CandyDao
import com.znraznra.candy.data.entity.AchievementEntity
import com.znraznra.candy.data.entity.DailyLoginEntity
import com.znraznra.candy.data.entity.DailyPuzzleEntity
import com.znraznra.candy.data.entity.GameScoreEntity
import kotlinx.coroutines.flow.Flow

class CandyRepository(private val dao: CandyDao) {
    val topScores: Flow<List<GameScoreEntity>> = dao.getTopScores()
    val achievements: Flow<List<AchievementEntity>> = dao.getAllAchievements()
    val recentDailyPuzzles: Flow<List<DailyPuzzleEntity>> = dao.getRecentDailyPuzzles()
    val dailyLoginStatus: Flow<DailyLoginEntity?> = dao.observeDailyLoginStatus()

    suspend fun insertScore(score: GameScoreEntity) = dao.insertScore(score)
    suspend fun upsertAchievement(achievement: AchievementEntity) = dao.upsertAchievement(achievement)
    suspend fun getDailyPuzzle(dateKey: String): DailyPuzzleEntity? = dao.getDailyPuzzle(dateKey)
    suspend fun upsertDailyPuzzle(puzzle: DailyPuzzleEntity) = dao.upsertDailyPuzzle(puzzle)

    suspend fun getDailyLoginStatus(): DailyLoginEntity =
        dao.getDailyLoginStatus() ?: DailyLoginEntity()

    suspend fun upsertDailyLoginStatus(status: DailyLoginEntity) =
        dao.upsertDailyLoginStatus(status)

    suspend fun resetAllData() {
        dao.clearAllScores()
        dao.resetAchievements()
        dao.clearDailyPuzzles()
        dao.clearDailyLoginStatus()
    }
}
