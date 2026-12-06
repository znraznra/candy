package com.znraznra.candy.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.znraznra.candy.data.entity.AchievementEntity
import com.znraznra.candy.data.entity.DailyLoginEntity
import com.znraznra.candy.data.entity.DailyPuzzleEntity
import com.znraznra.candy.data.entity.GameScoreEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CandyDao {
    @Query("SELECT * FROM game_scores ORDER BY score DESC LIMIT 20")
    fun getTopScores(): Flow<List<GameScoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(score: GameScoreEntity)

    @Query("DELETE FROM game_scores")
    suspend fun clearAllScores()

    @Query("SELECT * FROM achievements ORDER BY isUnlocked DESC, title ASC")
    fun getAllAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(achievement: AchievementEntity)

    @Query("UPDATE achievements SET isUnlocked = 0, unlockedAt = 0")
    suspend fun resetAchievements()

    @Query("SELECT * FROM daily_puzzles WHERE dateKey = :dateKey")
    suspend fun getDailyPuzzle(dateKey: String): DailyPuzzleEntity?

    @Query("SELECT * FROM daily_puzzles ORDER BY dateKey DESC LIMIT 14")
    fun getRecentDailyPuzzles(): Flow<List<DailyPuzzleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyPuzzle(puzzle: DailyPuzzleEntity)

    @Query("DELETE FROM daily_puzzles")
    suspend fun clearDailyPuzzles()

    @Query("SELECT * FROM daily_login_status WHERE id = 1")
    fun observeDailyLoginStatus(): Flow<DailyLoginEntity?>

    @Query("SELECT * FROM daily_login_status WHERE id = 1")
    suspend fun getDailyLoginStatus(): DailyLoginEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLoginStatus(status: DailyLoginEntity)

    @Query("DELETE FROM daily_login_status")
    suspend fun clearDailyLoginStatus()
}
