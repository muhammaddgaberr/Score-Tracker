package com.example.scoretracker.data.repository

import com.example.scoretracker.data.db.dao.PlayerDao
import com.example.scoretracker.data.db.entity.PlayerEntity
import com.example.scoretracker.domain.model.Player
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlayerRepository(private val dao: PlayerDao) {

    // ── Reactive stream ───────────────────────────────────────────────────────

    val players: Flow<List<Player>> = dao.getAllFlow().map { entities ->
        entities.map { it.toDomain() }
    }

    // ── Mutations ─────────────────────────────────────────────────────────────

    suspend fun addPlayer(name: String, photoUri: String?): Long {
        // Assign avatar color based on how many players already exist
        val colorIndex = dao.count() % 6
        val entity = PlayerEntity(
            name             = name,
            photoUri         = photoUri,
            avatarColorIndex = colorIndex
        )
        return dao.insert(entity)
    }

    suspend fun updatePlayer(player: Player, newPhotoUri: String?) {
        val existing = dao.getById(player.id) ?: return
        dao.update(
            existing.copy(
                name     = player.name,
                photoUri = newPhotoUri ?: player.photoUri
            )
        )
    }

    suspend fun deletePlayer(player: Player) {
        val entity = dao.getById(player.id) ?: return
        dao.delete(entity)
        // Note: related matches are deleted automatically via CASCADE
    }

    suspend fun getAll(): List<Player> = dao.getAll().map { it.toDomain() }

    // ── Mapping ───────────────────────────────────────────────────────────────

    private fun PlayerEntity.toDomain() = Player(
        id               = id,
        name             = name,
        photoUri         = photoUri,
        avatarColorIndex = avatarColorIndex
    )
}
