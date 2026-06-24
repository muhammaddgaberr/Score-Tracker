package com.example.scoretracker.ui.util

import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.scoretracker.ScoreTrackerApp
import com.example.scoretracker.ui.history.HistoryViewModel
import com.example.scoretracker.ui.history.HistoryViewModelFactory
import com.example.scoretracker.ui.home.HomeViewModel
import com.example.scoretracker.ui.home.HomeViewModelFactory
import com.example.scoretracker.ui.players.PlayersViewModel
import com.example.scoretracker.ui.players.PlayersViewModelFactory

/**
 * Convenience extensions so fragments don't need to repeat factory boilerplate.
 *
 * Usage inside a Fragment:
 *   private val viewModel: HomeViewModel by homeViewModel()
 */

fun Fragment.app() = requireActivity().application as ScoreTrackerApp

inline fun <reified VM : ViewModel> Fragment.viewModelWith(
    factory: ViewModelProvider.Factory
): VM = ViewModelProvider(requireActivity(), factory)[VM::class.java]

fun Fragment.homeViewModel() = viewModelWith<HomeViewModel>(
    HomeViewModelFactory(app().playerRepo, app().matchRepo)
)

fun Fragment.playersViewModel() = viewModelWith<PlayersViewModel>(
    PlayersViewModelFactory(app().playerRepo)
)

fun Fragment.historyViewModel() = viewModelWith<HistoryViewModel>(
    HistoryViewModelFactory(app().matchRepo)
)
