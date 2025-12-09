# Number Guessing Game - Android Kotlin

A simple number guessing game built with native Android and Kotlin, featuring Protocol Buffers (Proto3) for statistics storage and Room database for game history.

## Features

- **Complete Game Flow**: Start game, make guesses, win/lose, and restart
- **Proto3 Data Storage**: Game statistics stored using Protocol Buffers 3
- **Room Database**: Persistent game history with full CRUD operations
- **Statistics Tracking**:
  - Total games played
  - Wins and losses
  - Best score (fewest attempts)
  - Current and longest win streaks
  - Detailed game history

## Game Rules

- Guess a number between 1 and 100
- You have 10 attempts to find the number
- After each guess, you'll get feedback: "Too high" or "Too low"
- Win by guessing correctly within 10 attempts

## Technical Stack

- **Language**: Kotlin
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Architecture**: MVVM with Repository Pattern
- **Data Storage**:
  - Protocol Buffers 3 (Proto3) for statistics via DataStore
  - Room Database for game history
- **UI**: Material Design Components with ViewBinding
- **Async**: Kotlin Coroutines and Flow

## Project Structure

```
app/
├── src/main/
│   ├── java/com/example/guessinggame/
│   │   ├── data/
│   │   │   ├── GameDatabase.kt          # Room database
│   │   │   ├── GameHistoryDao.kt        # Database operations
│   │   │   ├── GameHistoryEntity.kt     # Room entity
│   │   │   ├── GameRepository.kt        # Data layer
│   │   │   └── GameStatsSerializer.kt   # Proto3 serializer
│   │   └── ui/
│   │       ├── GameState.kt             # Game state sealed class
│   │       ├── GameViewModel.kt         # ViewModel with logic
│   │       ├── MainActivity.kt          # Main game screen
│   │       ├── StatsActivity.kt         # Statistics screen
│   │       └── GameHistoryAdapter.kt    # RecyclerView adapter
│   ├── proto/
│   │   └── game_stats.proto             # Proto3 schema
│   └── res/
│       └── layout/                       # XML layouts
├── build.gradle.kts                      # App-level Gradle
└── proguard-rules.pro                    # ProGuard rules

build.gradle.kts                          # Project-level Gradle
settings.gradle.kts                       # Gradle settings
```

## Building the Project

1. Open the project in Android Studio
2. Sync Gradle files
3. Build and run on an emulator or physical device

```bash
./gradlew build
```

## Data Storage Details

### Proto3 Statistics (GameStats)
Stored in DataStore at `game_stats.pb`:
- `total_games`: Total number of games played
- `total_wins`: Number of games won
- `total_losses`: Number of games lost
- `best_score`: Lowest number of attempts to win
- `current_streak`: Current consecutive wins
- `longest_streak`: Longest consecutive wins
- `last_played_timestamp`: Last game timestamp

### Room Database (game_database)
Table: `game_history`
- `id`: Auto-generated primary key
- `targetNumber`: The number to guess
- `numberOfAttempts`: Attempts made
- `isWon`: Game result
- `timestamp`: Game completion time
- `duration`: Time taken in seconds

## License

MIT License
