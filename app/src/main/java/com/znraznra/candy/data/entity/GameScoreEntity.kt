package com.znraznra.candy.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_scores")
data class GameScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mode: String,
    val score: Int,
    val maxCombo: Int,
    val stars: Int = 1,
    val gridSize: Int = 10,
    val levelReached: Int = 1,
    val timestamp: Long = System.currentTimeMillis()
)
