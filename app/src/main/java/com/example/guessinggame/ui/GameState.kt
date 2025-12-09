package com.example.guessinggame.ui

sealed class GameState {
    object Initial : GameState()
    data class Playing(
        val attempts: Int,
        val lastGuess: Int?,
        val message: String
    ) : GameState()
    data class Won(
        val attempts: Int,
        val targetNumber: Int,
        val duration: Long
    ) : GameState()
    data class Lost(
        val attempts: Int,
        val targetNumber: Int,
        val duration: Long
    ) : GameState()
}
