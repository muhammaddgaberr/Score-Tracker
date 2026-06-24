package com.example.scoretracker.data.db.dao

import androidx.room.*
import com.example.scoretracker.data.db.entity.MatchEntity
import com.example.scoretracker.data.db.model.MatchWithPlayers
import com.example.scoretracker.data.db.model.StandingRow
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {

    // ── Insert / Delete ───────────────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(match: MatchEntity): Long

    @Delete
    suspend fun delete(match: MatchEntity)

    // ── All Matches (for "All Matches" tab) ───────────────────────────────────

    /**
     * Returns every match with both players' data, newest first.
     * Used in the "All Matches" tab.
     */
    @Query("""
        SELECT 
            m.id,
            m.player1Id,
            m.player2Id,
            m.score1,
            m.score2,
            m.wonOnPenalties,
            m.penaltyWinnerId,
            m.playedAt,
            p1.name        AS player1Name,
            p1.photoUri    AS player1Photo,
            p1.avatarColorIndex AS player1ColorIndex,
            p2.name        AS player2Name,
            p2.photoUri    AS player2Photo,
            p2.avatarColorIndex AS player2ColorIndex
        FROM matches m
        INNER JOIN players p1 ON m.player1Id = p1.id
        INNER JOIN players p2 ON m.player2Id = p2.id
        ORDER BY m.playedAt DESC
    """)
    fun getAllMatchesFlow(): Flow<List<MatchWithPlayers>>

    // ── Matches between two specific players ──────────────────────────────────

    /**
     * Returns all matches between player A and player B (in either direction),
     * newest first. Used in the Match Detail screen.
     */
    @Query("""
        SELECT 
            m.id,
            m.player1Id,
            m.player2Id,
            m.score1,
            m.score2,
            m.wonOnPenalties,
            m.penaltyWinnerId,
            m.playedAt,
            p1.name        AS player1Name,
            p1.photoUri    AS player1Photo,
            p1.avatarColorIndex AS player1ColorIndex,
            p2.name        AS player2Name,
            p2.photoUri    AS player2Photo,
            p2.avatarColorIndex AS player2ColorIndex
        FROM matches m
        INNER JOIN players p1 ON m.player1Id = p1.id
        INNER JOIN players p2 ON m.player2Id = p2.id
        WHERE (m.player1Id = :idA AND m.player2Id = :idB)
           OR (m.player1Id = :idB AND m.player2Id = :idA)
        ORDER BY m.playedAt DESC
    """)
    fun getMatchesBetweenFlow(idA: Long, idB: Long): Flow<List<MatchWithPlayers>>

    // ── Standings (points per pair) ───────────────────────────────────────────

    /**
     * Computes cumulative points for every player-pair that has at least one match.
     *
     * Strategy:
     *   - For each match, determine the winner and compute points using CASE expressions.
     *   - Normalise pairs so the player with the smaller id is always "playerAId",
     *     avoiding duplicate (A vs B) / (B vs A) rows.
     *   - SUM per normalised pair to get total points for each side.
     *
     * Points formula (mirrors PointsCalculator.kt):
     *   wonOnPenalties = 1  → winner gets 0.5  (stored as INTEGER 0 or 1, multiplied)
     *   goal diff 1-3       → 1 pt
     *   goal diff 4         → 2 pts
     *   goal diff >= 5      → 3 pts
     *
     * Room doesn't support CASE with float literals well, so we store as INTEGER * 2
     * (i.e. 0.5 pt = 1, 1 pt = 2, 2 pt = 4, 3 pt = 6) and divide in the repository.
     * See StandingRow.pointsA / pointsB — they carry the raw *2 values.
     */
    @Query("""
        SELECT
            MIN(player1Id, player2Id)  AS playerAId,
            MAX(player1Id, player2Id)  AS playerBId,

            SUM(CASE
                WHEN wonOnPenalties = 1 AND penaltyWinnerId = MIN(player1Id, player2Id) THEN 1
                WHEN wonOnPenalties = 0 AND player1Id < player2Id AND score1 > score2 THEN
                    CASE
                        WHEN (score1 - score2) >= 5 THEN 6
                        WHEN (score1 - score2) = 4  THEN 4
                        ELSE 2
                    END
                WHEN wonOnPenalties = 0 AND player2Id < player1Id AND score2 > score1 THEN
                    CASE
                        WHEN (score2 - score1) >= 5 THEN 6
                        WHEN (score2 - score1) = 4  THEN 4
                        ELSE 2
                    END
                ELSE 0
            END) AS pointsAx2,

            SUM(CASE
                WHEN wonOnPenalties = 1 AND penaltyWinnerId = MAX(player1Id, player2Id) THEN 1
                WHEN wonOnPenalties = 0 AND player2Id > player1Id AND score2 > score1 THEN
                    CASE
                        WHEN (score2 - score1) >= 5 THEN 6
                        WHEN (score2 - score1) = 4  THEN 4
                        ELSE 2
                    END
                WHEN wonOnPenalties = 0 AND player1Id > player2Id AND score1 > score2 THEN
                    CASE
                        WHEN (score1 - score2) >= 5 THEN 6
                        WHEN (score1 - score2) = 4  THEN 4
                        ELSE 2
                    END
                ELSE 0
            END) AS pointsBx2

        FROM matches
        GROUP BY MIN(player1Id, player2Id), MAX(player1Id, player2Id)
        ORDER BY (pointsAx2 + pointsBx2) DESC
    """)
    fun getStandingsFlow(): Flow<List<StandingRow>>
}
