package com.example.scoretracker.ui.home

import androidx.lifecycle.*
import com.example.scoretracker.data.repository.MatchRepository
import com.example.scoretracker.data.repository.PlayerRepository
import com.example.scoretracker.domain.model.Player
import kotlinx.coroutines.launch

class HomeViewModel(
    private val playerRepo: PlayerRepository,
    private val matchRepo: MatchRepository
) : ViewModel() {

    // ── Players (for wheel pickers) ───────────────────────────────────────────

    val players: LiveData<List<Player>> = playerRepo.players.asLiveData()

    // ── Match added signal ────────────────────────────────────────────────────

    private val _matchAdded = MutableLiveData(false)
    val matchAdded: LiveData<Boolean> = _matchAdded

    // ── Add Match ─────────────────────────────────────────────────────────────

    /**
     * @param player1Index  Position in the players list
     * @param player2Index  Position in the players list
     * @param score1        Raw score (same as index for 0-9 range)
     * @param score2        Raw score
     * @param penaltyWinner 0 = player1 won penalties, 1 = player2, -1 = no penalty
     */
    fun addMatch(
        player1Index: Int,
        player2Index: Int,
        score1: Int,
        score2: Int,
        penaltyWinner: Int
    ) {
        val currentPlayers = players.value ?: return
        if (currentPlayers.size < 2) return

        val p1 = currentPlayers[player1Index]
        val p2 = currentPlayers[player2Index]
        if (p1.id == p2.id) return // same player selected on both sides

        val penaltyWinnerId = when (penaltyWinner) {
            0    -> p1.id
            1    -> p2.id
            else -> null
        }

        viewModelScope.launch {
            matchRepo.addMatch(
                player1Id       = p1.id,
                player2Id       = p2.id,
                score1          = score1,
                score2          = score2,
                penaltyWinnerId = penaltyWinnerId
            )
            _matchAdded.value = true
        }
    }

    fun onMatchAddedHandled() { _matchAdded.value = false }
}

// ── Factory ───────────────────────────────────────────────────────────────────

class HomeViewModelFactory(
    private val playerRepo: PlayerRepository,
    private val matchRepo: MatchRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        HomeViewModel(playerRepo, matchRepo) as T
}
