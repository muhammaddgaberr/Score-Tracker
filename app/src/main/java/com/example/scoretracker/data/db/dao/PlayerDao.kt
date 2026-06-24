package com.example.scoretracker.data.db.dao

import androidx.room.*
import com.example.scoretracker.data.db.entity.PlayerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {

    // ── Insert / Update / Delete ───────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(player: PlayerEntity): Long

    @Update
    suspend fun update(player: PlayerEntity)

    @Delete
    suspend fun delete(player: PlayerEntity)

    // ── Queries ───────────────────────────────────────────────────────────────

    /** All players ordered by creation time — reactive stream for the UI. */
    @Query("SELECT * FROM players ORDER BY createdAt ASC")
    fun getAllFlow(): Flow<List<PlayerEntity>>

    /** One-shot list used by ViewModel when building picker items. */
    @Query("SELECT * FROM players ORDER BY createdAt ASC")
    suspend fun getAll(): List<PlayerEntity>

    @Query("SELECT * FROM players WHERE id = :id")
    suspend fun getById(id: Long): PlayerEntity?

    /** Count of existing players — used to assign avatarColorIndex. */
    @Query("SELECT COUNT(*) FROM players")
    suspend fun count(): Int
}
