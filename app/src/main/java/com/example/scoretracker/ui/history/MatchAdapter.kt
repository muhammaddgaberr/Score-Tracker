package com.example.scoretracker.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.scoretracker.databinding.ItemMatchBinding
import com.example.scoretracker.domain.model.MatchDisplay
import java.text.SimpleDateFormat
import java.util.Locale

class MatchAdapter(
    private val showMatchupLabel: Boolean = false
) : ListAdapter<MatchDisplay, MatchAdapter.MatchViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MatchViewHolder {
        val binding = ItemMatchBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MatchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MatchViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MatchViewHolder(
        private val binding: ItemMatchBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())

        fun bind(match: MatchDisplay) {
            // Score
            binding.tvScore.text = "${match.score1} – ${match.score2}"

            // Matchup label (only in AllMatches tab)
            binding.tvMatchupLabel.isVisible = showMatchupLabel
            if (showMatchupLabel) {
                binding.tvMatchupLabel.text = "${match.player1Name} vs ${match.player2Name}"
            }

            // Points badge
            binding.tvPtsBadge.text = "+${formatPoints(match.pointsAwarded)} pts → ${match.winnerName}"

            // Penalty label
            if (match.wonOnPenalties) {
                binding.tvPenaltyLabel.isVisible = true
                binding.tvPenaltyLabel.text = "Penalties → ${match.winnerName}"
            } else {
                binding.tvPenaltyLabel.isVisible = false
            }

            // Date
            binding.tvMatchDate.text = dateFormat.format(match.date)
        }

        private fun formatPoints(pts: Float) =
            if (pts % 1 == 0f) pts.toInt().toString() else pts.toString()
    }

    companion object {
        val DiffCallback = object : DiffUtil.ItemCallback<MatchDisplay>() {
            override fun areItemsTheSame(old: MatchDisplay, new: MatchDisplay) = old.id == new.id
            override fun areContentsTheSame(old: MatchDisplay, new: MatchDisplay) = old == new
        }
    }
}