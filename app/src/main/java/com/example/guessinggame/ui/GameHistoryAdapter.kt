package com.example.guessinggame.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.guessinggame.R
import com.example.guessinggame.data.GameHistoryEntity
import java.text.SimpleDateFormat
import java.util.*

class GameHistoryAdapter : ListAdapter<GameHistoryEntity, GameHistoryAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_game_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val resultText: TextView = itemView.findViewById(R.id.resultText)
        private val dateText: TextView = itemView.findViewById(R.id.dateText)
        private val detailsText: TextView = itemView.findViewById(R.id.detailsText)

        fun bind(game: GameHistoryEntity) {
            resultText.text = if (game.isWon) "Won" else "Lost"
            resultText.setTextColor(
                if (game.isWon)
                    itemView.context.getColor(android.R.color.holo_green_dark)
                else
                    itemView.context.getColor(android.R.color.holo_red_dark)
            )

            val dateFormat = SimpleDateFormat("MM/dd/yyyy HH:mm", Locale.getDefault())
            dateText.text = dateFormat.format(Date(game.timestamp))

            detailsText.text = "Number: ${game.targetNumber} | " +
                    "Attempts: ${game.numberOfAttempts} | " +
                    "Time: ${game.duration}s"
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<GameHistoryEntity>() {
        override fun areItemsTheSame(oldItem: GameHistoryEntity, newItem: GameHistoryEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: GameHistoryEntity, newItem: GameHistoryEntity): Boolean {
            return oldItem == newItem
        }
    }
}
