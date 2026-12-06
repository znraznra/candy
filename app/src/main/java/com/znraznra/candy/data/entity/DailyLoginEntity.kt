package com.znraznra.candy.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_login_status")
data class DailyLoginEntity(
    @PrimaryKey val id: Int = 1,
    val streakDay: Int = 0, // 0..7 claimed in current 7-day cycle
    val lastClaimDateKey: String = "",
    val totalDaysClaimed: Int = 0,
    val pantryMallets: Int = 0,
    val pantryShuffles: Int = 0,
    val pantryExtras: Int = 0,
    val pantryStripedStarters: Int = 0,
    val pantryWrappedStarters: Int = 0,
    val pantryRainbowStarters: Int = 0
)
