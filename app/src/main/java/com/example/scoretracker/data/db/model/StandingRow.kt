package com.example.scoretracker.data.db.model

/**
 * Raw standings row returned by the standings SQL query.
 *
 * Points are stored as integer × 2 to avoid floating point in SQL:
 *   pointsAx2 = 1  → 0.5 pts (penalty win)
 *   pointsAx2 = 2  → 1 pt
 *   pointsAx2 = 4  → 2 pts
 *   pointsAx2 = 6  → 3 pts
 *
 * The repository divides by 2f when building domain models.
 */
data class StandingRow(
    val playerAId: Long,
    val playerBId: Long,
    val pointsAx2: Int,
    val pointsBx2: Int
)
