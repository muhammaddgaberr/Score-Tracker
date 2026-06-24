package com.example.scoretracker.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.scoretracker.data.db.dao.MatchDao
import com.example.scoretracker.data.db.dao.PlayerDao
import com.example.scoretracker.data.db.entity.MatchEntity
import com.example.scoretracker.data.db.entity.PlayerEntity

@Database(
    entities  = [PlayerEntity::class, MatchEntity::class],
    version   = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun playerDao(): PlayerDao
    abstract fun matchDao(): MatchDao

    companion object {
        private const val DB_NAME = "scoretracker.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DB_NAME
            )
            .fallbackToDestructiveMigration() // replace with proper Migration objects in production
            .build()
    }
}
