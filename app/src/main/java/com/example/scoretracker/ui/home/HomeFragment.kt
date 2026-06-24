package com.example.scoretracker.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import coil.load
import com.example.scoretracker.R
import com.example.scoretracker.databinding.FragmentHomeBinding
import com.example.scoretracker.domain.model.Player
import com.example.scoretracker.ui.util.homeViewModel
import com.example.scoretracker.ui.widget.WheelPickerView

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by lazy { homeViewModel() }

    // -1 = no penalty winner selected, 0 = player1, 1 = player2
    private var penaltyWinner: Int = -1

    // Keep a reference to the current player list so we can update penalty names
    private var currentPlayers: List<Player> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupScorePickers()
        setupPenaltyCards()
        setupAddButton()
        observeViewModel()
    }

    // ── Score pickers ─────────────────────────────────────────────────────────

    private fun setupScorePickers() {
        binding.pickerScore1.setScores(0..9)
        binding.pickerScore2.setScores(0..9)

        binding.pickerScore1.onItemSelected = { _ -> checkForDraw() }
        binding.pickerScore2.onItemSelected = { _ -> checkForDraw() }
        binding.pickerPlayer1.onItemSelected = { idx -> updatePenaltyPlayer(0, idx) }
        binding.pickerPlayer2.onItemSelected = { idx -> updatePenaltyPlayer(1, idx) }
    }

    // ── Penalty section ───────────────────────────────────────────────────────

    private fun setupPenaltyCards() {
        binding.cardPenaltyP1.setOnClickListener { selectPenalty(0) }
        binding.cardPenaltyP2.setOnClickListener { selectPenalty(1) }
    }

    private fun checkForDraw() {
        val isDraw = binding.pickerScore1.selectedIndex() == binding.pickerScore2.selectedIndex()
        togglePenaltySection(isDraw)
        refreshAddButton(isDraw)
    }

    private fun togglePenaltySection(show: Boolean) {
        val section = binding.layoutPenalty
        if (show && !section.isVisible) {
            section.visibility = View.VISIBLE
            section.startAnimation(AnimationUtils.loadAnimation(requireContext(), R.anim.slide_in_penalty))
            penaltyWinner = -1
            resetPenaltyCards()
        } else if (!show && section.isVisible) {
            val anim = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_out_penalty)
            anim.setAnimationListener(object : android.view.animation.Animation.AnimationListener {
                override fun onAnimationStart(a: android.view.animation.Animation?) {}
                override fun onAnimationRepeat(a: android.view.animation.Animation?) {}
                override fun onAnimationEnd(a: android.view.animation.Animation?) {
                    section.visibility = View.GONE
                }
            })
            section.startAnimation(anim)
            penaltyWinner = -1
        }
    }

    private fun selectPenalty(idx: Int) {
        penaltyWinner = idx
        binding.cardPenaltyP1.isSelected = idx == 0
        binding.cardPenaltyP2.isSelected = idx == 1
        binding.cardPenaltyP1.alpha = if (idx == 0) 1f else 0.35f
        binding.cardPenaltyP2.alpha = if (idx == 1) 1f else 0.35f
        refreshAddButton(isDraw = true)
    }

    private fun resetPenaltyCards() {
        binding.cardPenaltyP1.isSelected = false
        binding.cardPenaltyP2.isSelected = false
        binding.cardPenaltyP1.alpha = 1f
        binding.cardPenaltyP2.alpha = 1f
    }

    /** Update the penalty card names whenever the player picker scrolls. */
    private fun updatePenaltyPlayer(side: Int, pickerIndex: Int) {
        if (currentPlayers.isEmpty()) return
        val safeIdx = pickerIndex.coerceIn(currentPlayers.indices)
        val name = currentPlayers[safeIdx].name
        val url = currentPlayers[safeIdx].photoUri
        if (side == 0){
            binding.tvPenaltyP1Name.text = name
            binding.imgPenaltyP1.load(url)
        }
        else{
            binding.tvPenaltyP2Name.text = name
            binding.imgPenaltyP2.load(url)
        }
        checkForDraw()
    }

    private fun refreshAddButton(isDraw: Boolean) {
        binding.btnAddMatch.isEnabled = !isDraw || penaltyWinner != -1
    }

    // ── Add button ────────────────────────────────────────────────────────────

    private fun setupAddButton() {
        binding.btnAddMatch.setOnClickListener {
            viewModel.addMatch(
                player1Index  = binding.pickerPlayer1.selectedIndex(),
                player2Index  = binding.pickerPlayer2.selectedIndex(),
                score1        = binding.pickerScore1.selectedIndex(),
                score2        = binding.pickerScore2.selectedIndex(),
                penaltyWinner = penaltyWinner
            )
        }
    }

    // ── ViewModel observation ─────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.players.observe(viewLifecycleOwner) { players ->
            currentPlayers = players
            val items = players.map {
                WheelPickerView.WheelItem.Player(
                    id             = it.id,
                    name           = it.name,
                    photoUri       = it.photoUri,
                    initials       = it.name.take(2).uppercase(),
                    bgColor        = com.example.scoretracker.ui.util.AvatarHelper.getColor(it.avatarColorIndex).bg,
                    textColor      = com.example.scoretracker.ui.util.AvatarHelper.getColor(it.avatarColorIndex).text
                )
            }
            binding.pickerPlayer1.setPlayers(items)
            binding.pickerPlayer2.setPlayers(items)
            if (players.size > 1) {
                binding.pickerPlayer2.selectIndex(1)
                binding.tvPenaltyP1Name.text = players[0].name
                binding.tvPenaltyP2Name.text = players[1].name

                binding.imgPenaltyP1.load(players[0].photoUri)
                binding.imgPenaltyP2.load(players[1].photoUri)
            }
        }

        viewModel.matchAdded.observe(viewLifecycleOwner) { added ->
            if (!added) return@observe
            // Bounce animation on button
            binding.btnAddMatch.animate()
                .scaleX(0.95f).scaleY(0.95f).setDuration(80)
                .withEndAction {
                    binding.btnAddMatch.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
                }.start()
            // Reset scores
            binding.pickerScore1.selectIndex(0)
            binding.pickerScore2.selectIndex(0)
            togglePenaltySection(false)
            penaltyWinner = -1
            binding.btnAddMatch.isEnabled = true
            viewModel.onMatchAddedHandled()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
