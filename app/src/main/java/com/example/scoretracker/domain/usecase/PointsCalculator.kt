package com.example.scoretracker.domain.usecase

/**
 * PointsCalculator
 *
 * Single source of truth for the scoring rules.
 * Both the Repository (for display) and any future export/share feature
 * must go through this object — never duplicate the logic.
 *
 * Rules:
 *   | Goal difference | Points for winner |
 *   |-----------------|-------------------|
 *   | 1 – 3 goals     | 1 pt              |
 *   | 4 goals         | 2 pts             |
 *   | 5+ goals        | 3 pts             |
 *   | Penalties       | 0.5 pt            |
 */
object PointsCalculator {

    /**
     * @param score1         Goals scored by player 1
     * @param score2         Goals scored by player 2
     * @param wonOnPenalties True when the match ended in a draw and was settled by shootout
     * @return Pair(pointsForPlayer1, pointsForPlayer2)
     */
    fun calculate(score1: Int, score2: Int, wonOnPenalties: Boolean): Pair<Float, Float> {
        return when {
            wonOnPenalties -> {
                // score1 == score2; penalty winner determined separately by penaltyWinnerId
                // Return equal halves — caller assigns 0.5 to the actual winner
                Pair(0f, 0f) // placeholder; use calculateWithWinner() below
            }
            score1 > score2 -> Pair(pointsForDiff(score1 - score2), 0f)
            score2 > score1 -> Pair(0f, pointsForDiff(score2 - score1))
            else            -> Pair(0f, 0f) // shouldn't happen without penalties
        }
    }

    /**
     * Full calculation that includes the penalty winner.
     *
     * @param score1           Goals scored by player 1
     * @param score2           Goals scored by player 2
     * @param wonOnPenalties   True when decided by shootout
     * @param penaltyWinnerIs1 True if player 1 won penalties; null when wonOnPenalties = false
     * @return Pair(pointsForPlayer1, pointsForPlayer2)
     */
    fun calculateWithWinner(
        score1: Int,
        score2: Int,
        wonOnPenalties: Boolean,
        penaltyWinnerIs1: Boolean? = null
    ): Pair<Float, Float> {
        return when {
            wonOnPenalties && penaltyWinnerIs1 == true  -> Pair(0.5f, 0f)
            wonOnPenalties && penaltyWinnerIs1 == false -> Pair(0f, 0.5f)
            score1 > score2 -> Pair(pointsForDiff(score1 - score2), 0f)
            score2 > score1 -> Pair(0f, pointsForDiff(score2 - score1))
            else            -> Pair(0f, 0f)
        }
    }

    /**
     * Points earned by the winning side based on goal difference.
     */
    fun pointsForDiff(diff: Int): Float = when {
        diff >= 5 -> 3f
        diff == 4 -> 2f
        else      -> 1f  // diff in 1..3
    }

    /**
     * Human-readable description of a points value.
     * e.g.  0.5 → "0.5"   1.0 → "1"   2.0 → "2"
     */
    fun format(pts: Float): String =
        if (pts % 1 == 0f) pts.toInt().toString() else pts.toString()
}
