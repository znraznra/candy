package com.znraznra.candy.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.znraznra.candy.data.dao.CandyDao
import com.znraznra.candy.data.entity.AchievementEntity
import com.znraznra.candy.data.entity.DailyLoginEntity
import com.znraznra.candy.data.entity.DailyPuzzleEntity
import com.znraznra.candy.data.entity.GameScoreEntity

@Database(
    entities = [
        GameScoreEntity::class,
        AchievementEntity::class,
        DailyPuzzleEntity::class,
        DailyLoginEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun candyDao(): CandyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "candy_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
