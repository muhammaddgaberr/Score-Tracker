package com.example.scoretracker.ui.players

import androidx.lifecycle.*
import com.example.scoretracker.data.repository.PlayerRepository
import com.example.scoretracker.domain.model.Player
import kotlinx.coroutines.launch

class PlayersViewModel(private val repo: PlayerRepository) : ViewModel() {

    val players: LiveData<List<Player>> = repo.players.asLiveData()

    fun addPlayer(name: String, photoUri: String?) {
        viewModelScope.launch { repo.addPlayer(name, photoUri) }
    }

    fun updatePlayer(player: Player, newPhotoUri: String? = null) {
        viewModelScope.launch { repo.updatePlayer(player, newPhotoUri) }
    }

    fun deletePlayer(player: Player) {
        viewModelScope.launch { repo.deletePlayer(player) }
    }
}

class PlayersViewModelFactory(
    private val repo: PlayerRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        PlayersViewModel(repo) as T
}