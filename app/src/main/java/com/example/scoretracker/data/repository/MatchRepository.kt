package com.example.scoretracker.data.repository

import com.example.scoretracker.data.db.dao.MatchDao
import com.example.scoretracker.data.db.dao.PlayerDao
import com.example.scoretracker.data.db.entity.MatchEntity
import com.example.scoretracker.data.db.model.MatchWithPlayers
import com.example.scoretracker.data.db.model.StandingRow
import com.example.scoretracker.domain.model.MatchDetail
import com.example.scoretracker.domain.model.MatchDisplay
import com.example.scoretracker.domain.model.Player
import com.example.scoretracker.domain.model.Standing
import com.example.scoretracker.domain.usecase.PointsCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.Date

class MatchRepository(
    private val matchDao: MatchDao,
    private val playerDao: PlayerDao
) {

    // ── Insert ────────────────────────────────────────────────────────────────

    /**
     * Saves a match result.
     *
     * @param player1Id       DB id of player 1
     * @param player2Id       DB id of player 2
     * @param score1          Goals by player 1
     * @param score2          Goals by player 2
     * @param penaltyWinnerId ID of penalty winner; null when scores differ
     */
    suspend fun addMatch(
        player1Id: Long,
        player2Id: Long,
        score1: Int,
        score2: Int,
        penaltyWinnerId: Long?
    ): Long {
        val wonOnPenalties = score1 == score2 && penaltyWinnerId != null
        val entity = MatchEntity(
            player1Id       = player1Id,
            player2Id       = player2Id,
            score1          = score1,
            score2          = score2,
            wonOnPenalties  = wonOnPenalties,
            penaltyWinnerId = if (wonOnPenalties) penaltyWinnerId else null
        )
        return matchDao.insert(entity)
    }

    // ── All Matches Flow ──────────────────────────────────────────────────────

    val allMatches: Flow<List<MatchDisplay>> =
        matchDao.getAllMatchesFlow().map { list -> list.map { it.toDisplay() } }

    // ── Standings Flow ────────────────────────────────────────────────────────

    /**
     * Combines the raw standing rows (which only have IDs) with the players
     * table to build fully-populated Standing domain objects.
     */
    fun standingsFlow(): Flow<List<Standing>> =
        combine(
            matchDao.getStandingsFlow(),
            playerDao.getAllFlow()
        ) { rows, players ->
            val playerMap = players.associateBy { it.id }
            rows.mapNotNull { row ->
                val pA = playerMap[row.playerAId]?.toDomain() ?: return@mapNotNull null
                val pB = playerMap[row.playerBId]?.toDomain() ?: return@mapNotNull null
                Standing(
                    player1 = pA,
                    player2 = pB,
                    points1 = row.pointsAx2 / 2f,
                    points2 = row.pointsBx2 / 2f
                )
            }
        }

    // ── Match Detail Flow ─────────────────────────────────────────────────────

    /**
     * Reactive stream for the Match Detail screen.
     * Returns null until both player records are found.
     */
    fun matchDetailFlow(player1Id: Long, player2Id: Long): Flow<MatchDetail?> =
        combine(
            matchDao.getMatchesBetweenFlow(player1Id, player2Id),
            playerDao.getAllFlow()
        ) { matches, players ->
            val playerMap = players.associateBy { it.id }
            val p1 = playerMap[player1Id]?.toDomain() ?: return@combine null
            val p2 = playerMap[player2Id]?.toDomain() ?: return@combine null

            // Compute totals from the match list
            var pts1 = 0f
            var pts2 = 0f
            val displays = matches.map { m ->
                val penaltyWinnerIs1 = m.penaltyWinnerId == player1Id
                val (mp1, mp2) = PointsCalculator.calculateWithWinner(
                    score1           = if (m.player1Id == player1Id) m.score1 else m.score2,
                    score2           = if (m.player1Id == player1Id) m.score2 else m.score1,
                    wonOnPenalties   = m.wonOnPenalties,
                    penaltyWinnerIs1 = if (m.wonOnPenalties) penaltyWinnerIs1 else null
                )
                pts1 += mp1
                pts2 += mp2
                m.toDisplay()
            }

            MatchDetail(
                player1 = p1,
                player2 = p2,
                points1 = pts1,
                points2 = pts2,
                matches = displays
            )
        }

    // ── Mapping helpers ───────────────────────────────────────────────────────

    private fun MatchWithPlayers.toDisplay(): MatchDisplay {
        val penaltyWinnerIs1 = penaltyWinnerId == player1Id
        val (pts1, pts2) = PointsCalculator.calculateWithWinner(
            score1           = score1,
            score2           = score2,
            wonOnPenalties   = wonOnPenalties,
            penaltyWinnerIs1 = if (wonOnPenalties) penaltyWinnerIs1 else null
        )
        val winnerName = when {
            wonOnPenalties && penaltyWinnerIs1 -> player1Name
            wonOnPenalties                     -> player2Name
            score1 > score2                    -> player1Name
            score2 > score1                    -> player2Name
            else                               -> "-"
        }
        val pointsAwarded = if (pts1 > 0) pts1 else pts2

        return MatchDisplay(
            id             = id,
            player1Name    = player1Name,
            player2Name    = player2Name,
            score1         = score1,
            score2         = score2,
            wonOnPenalties = wonOnPenalties,
            winnerName     = winnerName,
            pointsAwarded  = pointsAwarded,
            date           = Date(playedAt)
        )
    }

    private fun com.example.scoretracker.data.db.entity.PlayerEntity.toDomain() = Player(
        id               = id,
        name             = name,
        photoUri         = photoUri,
        avatarColorIndex = avatarColorIndex
    )
}
