package com.example.drinkordare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.drinkordare.audio.GameAudioManager
import com.example.drinkordare.data.LanguageManager
import com.example.drinkordare.engine.GameModes
import com.example.drinkordare.model.Player
import com.example.drinkordare.ui.screens.DeckSelectionScreen
import com.example.drinkordare.ui.screens.GameScreen
import com.example.drinkordare.ui.screens.HomeScreen
import com.example.drinkordare.ui.screens.PlayerSetupScreen
import com.example.drinkordare.ui.screens.SummaryScreen
import com.example.drinkordare.ui.theme.BackgroundBlack
import com.example.drinkordare.ui.theme.DrinkOrDareTheme
import com.example.drinkordare.viewmodel.AppScreen
import com.example.drinkordare.viewmodel.GameViewModel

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

    override fun onDestroy() {
        super.onDestroy()
        GameAudioManager.release()
    }
}

@Composable
private fun DrinkOrDareAppRoot(modifier: Modifier = Modifier) {
    val viewModel: GameViewModel = viewModel()
    val engine = viewModel.engine
    var currentScreen by remember { mutableStateOf(viewModel.currentScreen) }
    var showExitDialog by remember { mutableStateOf(false) }

    fun navigateTo(screen: AppScreen) {
        viewModel.navigateTo(screen)
        currentScreen = screen
    }

    BackHandler(enabled = currentScreen != AppScreen.HOME) {
        if (currentScreen == AppScreen.GAME) {
            showExitDialog = true
        } else {
            navigateTo(
                when (currentScreen) {
                    AppScreen.HOME -> AppScreen.HOME
                    AppScreen.PLAYER_SETUP -> AppScreen.HOME
                    AppScreen.DECK_SELECTION -> AppScreen.PLAYER_SETUP
                    AppScreen.GAME -> AppScreen.HOME
                    AppScreen.SUMMARY -> AppScreen.HOME
                }
            )
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(stringResource(id = R.string.exit_dialog_title)) },
            text = { Text(stringResource(id = R.string.exit_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        navigateTo(AppScreen.HOME)
                    }
                ) {
                    Text(stringResource(id = R.string.exit_dialog_confirm), color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showExitDialog = false }
                ) {
                    Text(stringResource(id = R.string.exit_dialog_dismiss))
                }
            }
        )
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            val isForward = targetState.ordinal >= initialState.ordinal
            val duration = 300
            if (isForward) {
                (slideInHorizontally(
                    animationSpec = tween(duration, easing = FastOutSlowInEasing),
                    initialOffsetX = { it / 4 }
                ) + fadeIn(tween(duration))) togetherWith (slideOutHorizontally(
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    targetOffsetX = { -it / 5 }
                ) + fadeOut(tween(200)))
            } else {
                (slideInHorizontally(
                    animationSpec = tween(duration, easing = FastOutSlowInEasing),
                    initialOffsetX = { -it / 4 }
                ) + fadeIn(tween(duration))) togetherWith (slideOutHorizontally(
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    targetOffsetX = { it / 5 }
                ) + fadeOut(tween(200)))
            }
        },
        modifier = modifier.fillMaxSize(),
        label = "app_screen_navigation"
    ) { screen ->
        when (screen) {
            AppScreen.HOME -> {
                HomeScreen(
                    onStartClick = { navigateTo(AppScreen.PLAYER_SETUP) },
                    onSelectMode = { mode ->
                        viewModel.selectMode(mode)
                        navigateTo(AppScreen.PLAYER_SETUP)
                    }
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
                    onBackToHome = { navigateTo(AppScreen.HOME) },
                    onContinue = { updatedPlayers ->
                        viewModel.setPlayers(updatedPlayers)
                        if (isChaosWheelMode) {
                            viewModel.startGame()
                            navigateTo(AppScreen.GAME)
                        } else {
                            navigateTo(AppScreen.DECK_SELECTION)
                        }
                    }
                )
            }

            AppScreen.DECK_SELECTION -> {
                DeckSelectionScreen(
                    initialDecks = engine.selectedDecks,
                    initialDifficulty = engine.selectedDifficulty,
                    initialTimeAttack = engine.isTimeAttackEnabled,
                    initialTotalRounds = engine.totalRounds,
                    onBack = { navigateTo(AppScreen.PLAYER_SETUP) },
                    onBackToHome = { navigateTo(AppScreen.HOME) },
                    onStartMatch = { decks, difficulty, timeAttack, totalRounds ->
                        viewModel.updateConfig(
                            decks = decks,
                            difficulty = difficulty,
                            timeAttack = timeAttack,
                            roundsLimit = totalRounds
                        )
                        viewModel.startGame()
                        navigateTo(AppScreen.GAME)
                    }
                )
            }

            AppScreen.GAME -> {
                GameScreen(
                    engine = engine,
                    onBackToHome = { showExitDialog = true },
                    onFinishGame = { navigateTo(AppScreen.SUMMARY) }
                )
            }

            AppScreen.SUMMARY -> {
                SummaryScreen(
                    players = engine.players,
                    onPlayAgain = {
                        val resetPlayers = engine.players.map {
                            it.copy(score = 0, skipsRemaining = 2, replacesRemaining = 2)
                        }
                        viewModel.setPlayers(resetPlayers)
                        viewModel.startGame()
                        navigateTo(AppScreen.GAME)
                    },
                    onBackToHome = { navigateTo(AppScreen.HOME) }
                )
            }
        }
    }
}
