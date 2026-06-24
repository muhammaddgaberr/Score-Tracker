package com.example.scoretracker.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Database migrations.
 *
 * Add a new Migration object here whenever you change the schema.
 * Then register it in AppDatabase.buildDatabase() instead of
 * fallbackToDestructiveMigration().
 *
 * Example:
 *   val MIGRATION_1_2 = object : Migration(1, 2) {
 *       override fun migrate(db: SupportSQLiteDatabase) {
 *           db.execSQL("ALTER TABLE players ADD COLUMN nickname TEXT")
 *       }
 *   }
 *
 * Registration in AppDatabase:
 *   .addMigrations(Migrations.MIGRATION_1_2)
 */
object Migrations {
    // No migrations yet — schema version is 1
}
