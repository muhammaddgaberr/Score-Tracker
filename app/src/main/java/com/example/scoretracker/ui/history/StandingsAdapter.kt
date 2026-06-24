package com.example.scoretracker.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.scoretracker.databinding.ItemStandingBinding
import com.example.scoretracker.domain.model.Standing
import com.example.scoretracker.domain.usecase.PointsCalculator
import com.example.scoretracker.ui.util.loadPlayerPhoto

class StandingsAdapter(
    private val onClick: (Standing) -> Unit
) : ListAdapter<Standing, StandingsAdapter.StandingViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StandingViewHolder {
        val binding = ItemStandingBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return StandingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StandingViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class StandingViewHolder(
        private val binding: ItemStandingBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(standing: Standing) {
            val p1 = standing.player1
            val p2 = standing.player2

            // Player 1
            binding.tvP1Name.text  = p1.name
            binding.tvP1Label.text = p1.name
            binding.tvP1Pts.text   = PointsCalculator.format(standing.points1)
            binding.imgP1.loadPlayerPhoto(p1.photoUri, p1.name, p1.avatarColorIndex)

            // Player 2
            binding.tvP2Name.text  = p2.name
            binding.tvP2Label.text = p2.name
            binding.tvP2Pts.text   = PointsCalculator.format(standing.points2)
            binding.imgP2.loadPlayerPhoto(p2.photoUri, p2.name, p2.avatarColorIndex)

            binding.root.setOnClickListener { onClick(standing) }
        }
    }

    companion object {
        val DiffCallback = object : DiffUtil.ItemCallback<Standing>() {
            override fun areItemsTheSame(old: Standing, new: Standing) =
                old.player1.id == new.player1.id && old.player2.id == new.player2.id
            override fun areContentsTheSame(old: Standing, new: Standing) = old == new
        }
    }
}
