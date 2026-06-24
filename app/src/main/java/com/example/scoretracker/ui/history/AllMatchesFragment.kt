package com.example.scoretracker.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.scoretracker.databinding.FragmentAllMatchesBinding
import com.example.scoretracker.ui.history.HistoryViewModel
import com.example.scoretracker.ui.util.historyViewModel

class AllMatchesFragment : Fragment() {

    private var _binding: FragmentAllMatchesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HistoryViewModel by lazy { historyViewModel() }
    private lateinit var matchAdapter: MatchAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAllMatchesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        matchAdapter = MatchAdapter(showMatchupLabel = true)
        binding.rvAllMatches.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = matchAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.allMatches.observe(viewLifecycleOwner) { matches ->
            matchAdapter.submitList(matches)
            binding.tvEmptyMatches.isVisible = matches.isEmpty()
            binding.rvAllMatches.isVisible   = matches.isNotEmpty()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
