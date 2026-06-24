package com.example.scoretracker.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a single match result between two players.
 *
 * Points are NOT stored here — they are always computed from score1/score2
 * and wonOnPenalties via a query, so they never go out of sync.
 *
 * Scoring rules (applied in PointsCalculator):
 *   - |score1 - score2| in 1..3  → 1 pt  for winner
 *   - |score1 - score2| == 4     → 2 pts for winner
 *   - |score1 - score2| >= 5     → 3 pts for winner
 *   - score1 == score2 (penalty) → 0.5 pt for penaltyWinnerId player
 *
 * Foreign keys cascade delete: if a player is deleted, their matches vanish too.
 */
@Entity(
    tableName = "matches",
    foreignKeys = [
        ForeignKey(
            entity        = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns  = ["player1Id"],
            onDelete      = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity        = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns  = ["player2Id"],
            onDelete      = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("player1Id"),
        Index("player2Id")
    ]
)
data class MatchEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val player1Id: Long,
    val player2Id: Long,

    val score1: Int,
    val score2: Int,

    /** True when the match ended as a draw and was decided by penalty shootout. */
    val wonOnPenalties: Boolean = false,

    /**
     * ID of the player who won on penalties.
     * Null when wonOnPenalties == false.
     * Must be either player1Id or player2Id.
     */
    val penaltyWinnerId: Long? = null,

    val playedAt: Long = System.currentTimeMillis()
)
