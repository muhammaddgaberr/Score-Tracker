package com.example.scoretracker.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.scoretracker.databinding.FragmentMatchDetailBinding
import com.example.scoretracker.domain.usecase.PointsCalculator
import com.example.scoretracker.ui.history.HistoryViewModel
import com.example.scoretracker.ui.util.historyViewModel
import com.example.scoretracker.ui.util.loadPlayerPhoto

class MatchDetailFragment : Fragment() {

    private var _binding: FragmentMatchDetailBinding? = null
    private val binding get() = _binding!!

    private val args: MatchDetailFragmentArgs by navArgs()
    private val viewModel: HistoryViewModel by lazy { historyViewModel() }
    private lateinit var matchAdapter: MatchAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMatchDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupBackButton()
        observeViewModel()
        viewModel.loadMatchDetail(args.player1Id, args.player2Id)
    }

    private fun setupRecyclerView() {
        matchAdapter = MatchAdapter(showMatchupLabel = false)
        binding.rvMatchDetail.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = matchAdapter
        }
    }

    private fun setupBackButton() {
        binding.btnBack.setOnClickListener { findNavController().navigateUp() }
    }

    private fun observeViewModel() {
        viewModel.matchDetail.observe(viewLifecycleOwner) { detail ->
            detail ?: return@observe

            val p1 = detail.player1
            val p2 = detail.player2

            // Top bar title
            binding.tvDetailTitle.text = "${p1.name} vs ${p2.name}"

            // Header card
            binding.imgDetailP1.loadPlayerPhoto(p1.photoUri, p1.name, p1.avatarColorIndex)
            binding.imgDetailP2.loadPlayerPhoto(p2.photoUri, p2.name, p2.avatarColorIndex)
            binding.tvDetailP1Name.text  = p1.name
            binding.tvDetailP2Name.text  = p2.name
            binding.tvDetailP1Total.text = "${PointsCalculator.format(detail.points1)} pts"
            binding.tvDetailP2Total.text = "${PointsCalculator.format(detail.points2)} pts"

            matchAdapter.submitList(detail.matches)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
