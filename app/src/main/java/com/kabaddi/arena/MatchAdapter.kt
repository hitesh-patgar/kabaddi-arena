package com.kabaddi.arena

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kabaddi.arena.databinding.ItemMatchBinding
import com.kabaddi.arena.data.entity.Match

class MatchAdapter(
    private val onItemClick: (Match) -> Unit,
    private val onLongClick: (Match) -> Unit
) : ListAdapter<Match, MatchAdapter.MatchViewHolder>(MatchDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MatchViewHolder {
        val binding = ItemMatchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MatchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MatchViewHolder, position: Int) {
        val match = getItem(position)
        holder.bind(match)
    }

    inner class MatchViewHolder(private val binding: ItemMatchBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(match: Match) {
            binding.tvItemMatchTitle.text = "${match.playerName} vs ${match.opponentTeam}"
            binding.tvItemMatchDate.text = match.matchDate
            // Correct calculation: touchPoints + bonusPoints + superTackles
            binding.tvItemMatchPoints.text = "${match.touchPoints + match.bonusPoints + match.superTackles} PTS"

            binding.root.setOnClickListener { onItemClick(match) }
            binding.root.setOnLongClickListener {
                onLongClick(match)
                true
            }
        }
    }

    class MatchDiffCallback : DiffUtil.ItemCallback<Match>() {
        override fun areItemsTheSame(oldItem: Match, newItem: Match): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Match, newItem: Match): Boolean = oldItem == newItem
    }
}
