package com.example.guessinggame.ui

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.guessinggame.R
import kotlinx.coroutines.launch

class StatsActivity : AppCompatActivity() {
    private val viewModel: GameViewModel by viewModels()
    private lateinit var adapter: GameHistoryAdapter

    private lateinit var totalGamesText: TextView
    private lateinit var totalWinsText: TextView
    private lateinit var totalLossesText: TextView
    private lateinit var winRateText: TextView
    private lateinit var bestScoreText: TextView
    private lateinit var currentStreakText: TextView
    private lateinit var longestStreakText: TextView
    private lateinit var historyRecyclerView: RecyclerView
    private lateinit var resetStatsButton: Button
    private lateinit var backButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)

        initViews()
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }

    private fun initViews() {
        totalGamesText = findViewById(R.id.totalGamesText)
        totalWinsText = findViewById(R.id.totalWinsText)
        totalLossesText = findViewById(R.id.totalLossesText)
        winRateText = findViewById(R.id.winRateText)
        bestScoreText = findViewById(R.id.bestScoreText)
        currentStreakText = findViewById(R.id.currentStreakText)
        longestStreakText = findViewById(R.id.longestStreakText)
        historyRecyclerView = findViewById(R.id.historyRecyclerView)
        resetStatsButton = findViewById(R.id.resetStatsButton)
        backButton = findViewById(R.id.backButton)
    }

    private fun setupRecyclerView() {
        adapter = GameHistoryAdapter()
        historyRecyclerView.adapter = adapter
        historyRecyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.gameStats.collect { stats ->
                totalGamesText.text = "Total Games: ${stats.totalGames}"
                totalWinsText.text = "Total Wins: ${stats.totalWins}"
                totalLossesText.text = "Total Losses: ${stats.totalLosses}"

                val winRate = if (stats.totalGames > 0) {
                    (stats.totalWins.toFloat() / stats.totalGames * 100).toInt()
                } else {
                    0
                }
                winRateText.text = "Win Rate: $winRate%"

                val bestScore = if (stats.bestScore > 0) stats.bestScore.toString() else "-"
                bestScoreText.text = "Best Score: $bestScore attempts"

                currentStreakText.text = "Current Streak: ${stats.currentStreak}"
                longestStreakText.text = "Longest Streak: ${stats.longestStreak}"
            }
        }

        lifecycleScope.launch {
            viewModel.gameHistory.collect { history ->
                adapter.submitList(history.take(20))
            }
        }
    }

    private fun setupClickListeners() {
        resetStatsButton.setOnClickListener {
            showResetConfirmationDialog()
        }

        backButton.setOnClickListener {
            finish()
        }
    }

    private fun showResetConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Reset Statistics")
            .setMessage("Are you sure you want to reset all statistics and game history? This action cannot be undone.")
            .setPositiveButton("Reset") { _, _ ->
                viewModel.resetAllStats()
                finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
