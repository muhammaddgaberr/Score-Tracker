package com.example.scoretracker.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a player stored in the database.
 *
 * @param id              Auto-generated primary key
 * @param name            Display name of the player
 * @param photoUri        Local URI string to the player's photo (null = use initials avatar)
 * @param avatarColorIndex Index into AvatarHelper.palette for consistent color assignment
 * @param createdAt       Timestamp of creation (used for ordering)
 */
@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val photoUri: String? = null,
    val avatarColorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
