package com.example.scoretracker.domain.model

import java.util.Date

/**
 * Clean domain model for a player — decoupled from Room entity.
 */
data class Player(
    val id: Long,
    val name: String,
    val photoUri: String?,
    val avatarColorIndex: Int
)

/**
 * A pair of players with their cumulative points against each other.
 * Shown on the Standings screen.
 */
data class Standing(
    val player1: Player,
    val player2: Player,
    val points1: Float,   // total points player1 earned against player2
    val points2: Float    // total points player2 earned against player1
)

/**
 * A single match result enriched with player names — ready for the UI.
 * Used in both the "All Matches" tab and the Match Detail screen.
 */
data class MatchDisplay(
    val id: Long,
    val player1Name: String,
    val player2Name: String,
    val score1: Int,
    val score2: Int,
    val wonOnPenalties: Boolean,
    val winnerName: String,
    val pointsAwarded: Float,
    val date: Date
)

/**
 * Data package passed to the Match Detail screen.
 */
data class MatchDetail(
    val player1: Player,
    val player2: Player,
    val points1: Float,
    val points2: Float,
    val matches: List<MatchDisplay>
)
