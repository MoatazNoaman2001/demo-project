package com.example.guessinggame.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import com.example.guessinggame.proto.GameStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

private val Context.gameStatsDataStore: DataStore<GameStats> by dataStore(
    fileName = "game_stats.pb",
    serializer = GameStatsSerializer
)

class GameRepository(private val context: Context) {
    private val gameHistoryDao = GameDatabase.getDatabase(context).gameHistoryDao()
    private val dataStore = context.gameStatsDataStore

    val gameStats: Flow<GameStats> = dataStore.data
    val gameHistory: Flow<List<GameHistoryEntity>> = gameHistoryDao.getAllGames()

    suspend fun updateStats(
        isWon: Boolean,
        attempts: Int,
        currentStreak: Int
    ) {
        dataStore.updateData { currentStats ->
            val builder = currentStats.toBuilder()
                .setTotalGames(currentStats.totalGames + 1)
                .setCurrentStreak(currentStreak)
                .setLastPlayedTimestamp(System.currentTimeMillis())

            if (isWon) {
                builder.setTotalWins(currentStats.totalWins + 1)

                if (currentStats.bestScore == 0 || attempts < currentStats.bestScore) {
                    builder.setBestScore(attempts)
                }

                if (currentStreak > currentStats.longestStreak) {
                    builder.setLongestStreak(currentStreak)
                }
            } else {
                builder.setTotalLosses(currentStats.totalLosses + 1)
            }

            builder.build()
        }
    }

    suspend fun saveGameHistory(
        targetNumber: Int,
        attempts: Int,
        isWon: Boolean,
        duration: Long
    ) {
        val game = GameHistoryEntity(
            targetNumber = targetNumber,
            numberOfAttempts = attempts,
            isWon = isWon,
            timestamp = System.currentTimeMillis(),
            duration = duration
        )
        gameHistoryDao.insertGame(game)
    }

    suspend fun getRecentGames(limit: Int): Flow<List<GameHistoryEntity>> {
        return gameHistoryDao.getRecentGames(limit)
    }

    suspend fun resetStats() {
        dataStore.updateData {
            GameStats.getDefaultInstance()
        }
        gameHistoryDao.deleteAllGames()
    }

    suspend fun getCurrentStats(): GameStats {
        return dataStore.data.first()
    }
}
