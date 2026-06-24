package com.example.scoretracker.ui.history

import androidx.lifecycle.*
import com.example.scoretracker.data.repository.MatchRepository
import com.example.scoretracker.domain.model.MatchDetail
import com.example.scoretracker.domain.model.MatchDisplay
import com.example.scoretracker.domain.model.Standing
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HistoryViewModel(private val repo: MatchRepository) : ViewModel() {

    // ── Standings tab ─────────────────────────────────────────────────────────

    val standings: LiveData<List<Standing>> = repo.standingsFlow().asLiveData()

    // ── All Matches tab ───────────────────────────────────────────────────────

    val allMatches: LiveData<List<MatchDisplay>> = repo.allMatches.asLiveData()

    // ── Match Detail ──────────────────────────────────────────────────────────

    private val _detailPair = MutableStateFlow<Pair<Long, Long>?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val matchDetail: LiveData<MatchDetail?> = _detailPair
        .filterNotNull()
        .flatMapLatest { (p1, p2) -> repo.matchDetailFlow(p1, p2) }
        .asLiveData()

    fun loadMatchDetail(player1Id: Long, player2Id: Long) {
        _detailPair.value = Pair(player1Id, player2Id)
    }
}

class HistoryViewModelFactory(
    private val repo: MatchRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        HistoryViewModel(repo) as T
}
