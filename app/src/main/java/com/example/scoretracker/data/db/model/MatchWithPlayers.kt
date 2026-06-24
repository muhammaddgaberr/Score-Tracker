package com.example.scoretracker.data.db.model

/**
 * Flat result object returned by JOIN queries in MatchDao.
 * Room maps query columns directly to these fields.
 */
data class MatchWithPlayers(
    val id: Long,
    val player1Id: Long,
    val player2Id: Long,
    val score1: Int,
    val score2: Int,
    val wonOnPenalties: Boolean,
    val penaltyWinnerId: Long?,
    val playedAt: Long,

    // Player 1 fields
    val player1Name: String,
    val player1Photo: String?,
    val player1ColorIndex: Int,

    // Player 2 fields
    val player2Name: String,
    val player2Photo: String?,
    val player2ColorIndex: Int
)
