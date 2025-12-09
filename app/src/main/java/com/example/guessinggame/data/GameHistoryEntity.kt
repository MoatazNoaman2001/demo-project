package com.example.guessinggame.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_history")
data class GameHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val targetNumber: Int,
    val numberOfAttempts: Int,
    val isWon: Boolean,
    val timestamp: Long,
    val duration: Long  // Duration in seconds
)
