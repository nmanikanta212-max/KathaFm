package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SeriesEntity::class,
        EpisodeEntity::class,
        UserProfileEntity::class,
        StreakDayEntity::class,
        CoinTransactionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class KathaDatabase : RoomDatabase() {
    abstract fun kathaDao(): KathaDao

    companion object {
        @Volatile
        private var INSTANCE: KathaDatabase? = null

        fun getInstance(context: Context): KathaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KathaDatabase::class.java,
                    "kathafm_database.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
