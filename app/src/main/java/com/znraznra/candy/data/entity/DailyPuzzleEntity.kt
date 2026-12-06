package com.znraznra.candy.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_puzzles")
data class DailyPuzzleEntity(
    @PrimaryKey val dateKey: String,
    val isSolved: Boolean = false,
    val stars: Int = 0,
    val bestScore: Int = 0
)
