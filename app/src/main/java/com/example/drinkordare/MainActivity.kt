package com.example.drinkordare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.drinkordare.data.LanguageManager
import com.example.drinkordare.engine.GameEngine
import com.example.drinkordare.engine.GameModes
import com.example.drinkordare.model.Player
import com.example.drinkordare.ui.screens.DeckSelectionScreen
import com.example.drinkordare.ui.screens.GameScreen
import com.example.drinkordare.ui.screens.HomeScreen
import com.example.drinkordare.ui.screens.PlayerSetupScreen
import com.example.drinkordare.ui.screens.SummaryScreen
import com.example.drinkordare.ui.theme.BackgroundBlack
import com.example.drinkordare.ui.theme.DrinkOrDareTheme

private enum class AppScreen {
    HOME,
    PLAYER_SETUP,
    DECK_SELECTION,
    GAME,
    SUMMARY
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LanguageManager.init(this)
        enableEdgeToEdge()
        setContent {
            DrinkOrDareTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = BackgroundBlack
                ) { innerPadding ->
                    DrinkOrDareAppRoot(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun DrinkOrDareAppRoot(modifier: Modifier = Modifier) {
    val engine = remember { GameEngine() }
    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }

    BackHandler(enabled = currentScreen != AppScreen.HOME) {
        currentScreen = when (currentScreen) {
            AppScreen.HOME -> AppScreen.HOME
            AppScreen.PLAYER_SETUP -> AppScreen.HOME
            AppScreen.DECK_SELECTION -> AppScreen.PLAYER_SETUP
            AppScreen.GAME -> AppScreen.HOME
            AppScreen.SUMMARY -> AppScreen.HOME
        }
    }

    when (currentScreen) {
        AppScreen.HOME -> {
            HomeScreen(
                onStartClick = { currentScreen = AppScreen.PLAYER_SETUP },
                onSelectMode = { mode ->
                    engine.selectGameMode(mode)
                    currentScreen = AppScreen.PLAYER_SETUP
                },
                modifier = modifier
            )
        }

        AppScreen.PLAYER_SETUP -> {
            val isChaosWheelMode = engine.currentGameMode.id == GameModes.CHAOS_WHEEL.id
            PlayerSetupScreen(
                initialPlayers = engine.players.ifEmpty {
                    listOf(Player(name = "Player 1"), Player(name = "Player 2"))
                },
                minPlayers = engine.currentGameMode.minPlayers,
                continueLabel = if (isChaosWheelMode) stringResource(id = R.string.start_game) else null,
                onBackToHome = { currentScreen = AppScreen.HOME },
                onContinue = { updatedPlayers ->
                    engine.setPlayers(updatedPlayers)
                    if (isChaosWheelMode) {
                        engine.startGame()
                        currentScreen = AppScreen.GAME
                    } else {
                        currentScreen = AppScreen.DECK_SELECTION
                    }
                },
                modifier = modifier
            )
        }

        AppScreen.DECK_SELECTION -> {
            DeckSelectionScreen(
                initialDecks = engine.selectedDecks,
                initialDifficulty = engine.selectedDifficulty,
                initialTimeAttack = engine.isTimeAttackEnabled,
                onBack = { currentScreen = AppScreen.PLAYER_SETUP },
                onBackToHome = { currentScreen = AppScreen.HOME },
                onStartMatch = { decks, difficulty, timeAttack ->
                    engine.updateGameConfig(
                        decks = decks,
                        difficulty = difficulty,
                        timeAttack = timeAttack
                    )
                    engine.startGame()
                    currentScreen = AppScreen.GAME
                },
                modifier = modifier
            )
        }

        AppScreen.GAME -> {
            GameScreen(
                engine = engine,
                onBackToHome = { currentScreen = AppScreen.HOME },
                onFinishGame = { currentScreen = AppScreen.SUMMARY },
                modifier = modifier
            )
        }

        AppScreen.SUMMARY -> {
            SummaryScreen(
                players = engine.players,
                onPlayAgain = {
                    val resetPlayers = engine.players.map {
                        it.copy(score = 0, skipsRemaining = 2, replacesRemaining = 2)
                    }
                    engine.setPlayers(resetPlayers)
                    engine.startGame()
                    currentScreen = AppScreen.GAME
                },
                onBackToHome = { currentScreen = AppScreen.HOME },
                modifier = modifier
            )
        }
    }
}
