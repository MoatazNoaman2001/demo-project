package com.example.guessinggame.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.guessinggame.data.GameRepository
import com.example.guessinggame.proto.GameStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(application)

    private val _gameState = MutableLiveData<GameState>(GameState.Initial)
    val gameState: LiveData<GameState> = _gameState

    val gameStats = repository.gameStats.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        GameStats.getDefaultInstance()
    )

    val gameHistory = repository.gameHistory.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private var targetNumber: Int = 0
    private var attempts: Int = 0
    private var startTime: Long = 0
    private val maxAttempts = 10
    private val minNumber = 1
    private val maxNumber = 100

    fun startNewGame() {
        targetNumber = Random.nextInt(minNumber, maxNumber + 1)
        attempts = 0
        startTime = System.currentTimeMillis()
        _gameState.value = GameState.Playing(
            attempts = 0,
            lastGuess = null,
            message = "I'm thinking of a number between $minNumber and $maxNumber. You have $maxAttempts attempts!"
        )
    }

    fun makeGuess(guess: Int) {
        val currentState = _gameState.value
        if (currentState !is GameState.Playing) return

        attempts++

        when {
            guess == targetNumber -> {
                val duration = (System.currentTimeMillis() - startTime) / 1000
                _gameState.value = GameState.Won(
                    attempts = attempts,
                    targetNumber = targetNumber,
                    duration = duration
                )
                saveGameResult(true, duration)
            }
            attempts >= maxAttempts -> {
                val duration = (System.currentTimeMillis() - startTime) / 1000
                _gameState.value = GameState.Lost(
                    attempts = attempts,
                    targetNumber = targetNumber,
                    duration = duration
                )
                saveGameResult(false, duration)
            }
            guess < targetNumber -> {
                _gameState.value = GameState.Playing(
                    attempts = attempts,
                    lastGuess = guess,
                    message = "Too low! Attempt $attempts/$maxAttempts"
                )
            }
            else -> {
                _gameState.value = GameState.Playing(
                    attempts = attempts,
                    lastGuess = guess,
                    message = "Too high! Attempt $attempts/$maxAttempts"
                )
            }
        }
    }

    private fun saveGameResult(isWon: Boolean, duration: Long) {
        viewModelScope.launch {
            val currentStats = repository.getCurrentStats()
            val newStreak = if (isWon) currentStats.currentStreak + 1 else 0

            repository.updateStats(isWon, attempts, newStreak)
            repository.saveGameHistory(targetNumber, attempts, isWon, duration)
        }
    }

    fun resetAllStats() {
        viewModelScope.launch {
            repository.resetStats()
            _gameState.value = GameState.Initial
        }
    }
}
