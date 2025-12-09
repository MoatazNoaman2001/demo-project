package com.example.guessinggame.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GameHistoryDao {
    @Query("SELECT * FROM game_history ORDER BY timestamp DESC")
    fun getAllGames(): Flow<List<GameHistoryEntity>>

    @Query("SELECT * FROM game_history ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentGames(limit: Int): Flow<List<GameHistoryEntity>>

    @Query("SELECT * FROM game_history WHERE isWon = 1 ORDER BY numberOfAttempts ASC LIMIT 1")
    suspend fun getBestGame(): GameHistoryEntity?

    @Insert
    suspend fun insertGame(game: GameHistoryEntity)

    @Query("DELETE FROM game_history")
    suspend fun deleteAllGames()

    @Query("SELECT COUNT(*) FROM game_history")
    suspend fun getGamesCount(): Int
}
