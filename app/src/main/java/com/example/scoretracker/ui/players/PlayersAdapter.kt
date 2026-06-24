package com.example.scoretracker.ui.players

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.scoretracker.databinding.ItemPlayerBinding
import com.example.scoretracker.domain.model.Player
import com.example.scoretracker.ui.util.loadPlayerPhoto

class PlayersAdapter(
    private val onEdit:   (Player) -> Unit,
    private val onDelete: (Player) -> Unit
) : ListAdapter<Player, PlayersAdapter.PlayerViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlayerViewHolder {
        val binding = ItemPlayerBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PlayerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PlayerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PlayerViewHolder(
        private val binding: ItemPlayerBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(player: Player) {
            binding.tvPlayerName.text = player.name

            binding.imgAvatar.loadPlayerPhoto(
                photoPath  = player.photoUri,
                name       = player.name,
                colorIndex = player.avatarColorIndex
            )

            binding.btnEdit.setOnClickListener   { onEdit(player) }
            binding.btnDelete.setOnClickListener { onDelete(player) }
        }
    }

    companion object {
        val DiffCallback = object : DiffUtil.ItemCallback<Player>() {
            override fun areItemsTheSame(old: Player, new: Player) = old.id == new.id
            override fun areContentsTheSame(old: Player, new: Player) = old == new
        }
    }
}
