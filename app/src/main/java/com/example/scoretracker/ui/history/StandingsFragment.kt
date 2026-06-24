package com.example.scoretracker.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.scoretracker.R
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.scoretracker.databinding.FragmentStandingsBinding
import com.example.scoretracker.ui.util.historyViewModel

class StandingsFragment : Fragment() {

    private var _binding: FragmentStandingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HistoryViewModel by lazy { historyViewModel() }
    private lateinit var standingsAdapter: StandingsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStandingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        standingsAdapter = StandingsAdapter { standing ->
            // Navigate to match detail for this pair
            val action = HistoryFragmentDirections
                .actionHistoryToMatchDetail(
                    player1Id = standing.player1.id,
                    player2Id = standing.player2.id
                )
            // Navigate from parent HistoryFragment
            parentFragment?.findNavController()?.navigate(action)
                ?: findNavController().navigate(
                    R.id.action_history_to_matchDetail,
                    Bundle().apply {
                        putLong("player1Id", standing.player1.id)
                        putLong("player2Id", standing.player2.id)
                    }
                )
        }
        binding.rvStandings.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = standingsAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.standings.observe(viewLifecycleOwner) { standings ->
            standingsAdapter.submitList(standings)
            binding.tvEmptyStandings.isVisible = standings.isEmpty()
            binding.rvStandings.isVisible      = standings.isNotEmpty()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}