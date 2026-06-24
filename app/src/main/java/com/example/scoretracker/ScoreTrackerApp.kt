package com.example.scoretracker

import android.app.Application
import com.example.scoretracker.data.db.AppDatabase
import com.example.scoretracker.data.repository.MatchRepository
import com.example.scoretracker.data.repository.PlayerRepository

/**
 * Application class — acts as a simple manual DI container.
 *
 * All repositories are created once here and accessed via
 * (requireActivity().application as ScoreTrackerApp).playerRepo
 *
 * If you later migrate to Hilt/Koin just delete this class and
 * annotate the repositories with @Singleton.
 */
class ScoreTrackerApp : Application() {

    // ── Database ──────────────────────────────────────────────────────────────

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    // ── Repositories ──────────────────────────────────────────────────────────

    val playerRepo: PlayerRepository by lazy {
        PlayerRepository(database.playerDao())
    }

    val matchRepo: MatchRepository by lazy {
        MatchRepository(database.matchDao(), database.playerDao())
    }
}
