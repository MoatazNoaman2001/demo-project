package com.example.guessinggame.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.guessinggame.R
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val viewModel: GameViewModel by viewModels()

    private lateinit var titleText: TextView
    private lateinit var messageText: TextView
    private lateinit var attemptsText: TextView
    private lateinit var guessInput: EditText
    private lateinit var guessButton: Button
    private lateinit var newGameButton: Button
    private lateinit var viewStatsButton: Button
    private lateinit var quickStatsText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupObservers()
        setupClickListeners()
    }

    private fun initViews() {
        titleText = findViewById(R.id.titleText)
        messageText = findViewById(R.id.messageText)
        attemptsText = findViewById(R.id.attemptsText)
        guessInput = findViewById(R.id.guessInput)
        guessButton = findViewById(R.id.guessButton)
        newGameButton = findViewById(R.id.newGameButton)
        viewStatsButton = findViewById(R.id.viewStatsButton)
        quickStatsText = findViewById(R.id.quickStatsText)
    }

    private fun setupObservers() {
        viewModel.gameState.observe(this) { state ->
            when (state) {
                is GameState.Initial -> {
                    messageText.text = "Press 'Start New Game' to begin!"
                    attemptsText.text = "Attempts: 0/10"
                    guessInput.isEnabled = false
                    guessButton.isEnabled = false
                    guessInput.text.clear()
                }
                is GameState.Playing -> {
                    messageText.text = state.message
                    attemptsText.text = "Attempts: ${state.attempts}/10"
                    guessInput.isEnabled = true
                    guessButton.isEnabled = true
                }
                is GameState.Won -> {
                    messageText.text = "🎉 You won! The number was ${state.targetNumber}.\n" +
                            "Attempts: ${state.attempts} | Time: ${state.duration}s"
                    guessInput.isEnabled = false
                    guessButton.isEnabled = false
                }
                is GameState.Lost -> {
                    messageText.text = "😔 Game Over! The number was ${state.targetNumber}.\n" +
                            "Attempts: ${state.attempts} | Time: ${state.duration}s"
                    guessInput.isEnabled = false
                    guessButton.isEnabled = false
                }
            }
        }

        lifecycleScope.launch {
            viewModel.gameStats.collect { stats ->
                val bestScore = if (stats.bestScore > 0) stats.bestScore.toString() else "-"
                quickStatsText.text = "Games: ${stats.totalGames} | " +
                        "Wins: ${stats.totalWins} | " +
                        "Best: $bestScore"
            }
        }
    }

    private fun setupClickListeners() {
        newGameButton.setOnClickListener {
            viewModel.startNewGame()
        }

        guessButton.setOnClickListener {
            val guessText = guessInput.text.toString()
            if (guessText.isNotEmpty()) {
                val guess = guessText.toIntOrNull()
                if (guess != null && guess in 1..100) {
                    viewModel.makeGuess(guess)
                    guessInput.text.clear()
                } else {
                    messageText.text = "Please enter a number between 1 and 100"
                }
            }
        }

        viewStatsButton.setOnClickListener {
            startActivity(Intent(this, StatsActivity::class.java))
        }
    }
}
