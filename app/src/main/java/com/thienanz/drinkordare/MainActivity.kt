package com.thienanz.drinkordare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.thienanz.drinkordare.ads.AdMobManager
import com.thienanz.drinkordare.analytics.AnalyticsTracker
import com.thienanz.drinkordare.audio.GameAudioManager
import com.thienanz.drinkordare.data.LanguageManager
import com.thienanz.drinkordare.data.PlayerStorage
import com.thienanz.drinkordare.engine.GameModes
import com.thienanz.drinkordare.model.Player
import com.thienanz.drinkordare.ui.screens.DeckSelectionScreen
import com.thienanz.drinkordare.ui.screens.GameScreen
import com.thienanz.drinkordare.ui.screens.HomeScreen
import com.thienanz.drinkordare.ui.screens.PlayerSetupScreen
import com.thienanz.drinkordare.ui.screens.SummaryScreen
import com.thienanz.drinkordare.ui.theme.BackgroundCream
import com.thienanz.drinkordare.ui.theme.DeckCoral
import com.thienanz.drinkordare.ui.theme.DrinkOrDareTheme
import com.thienanz.drinkordare.viewmodel.AppScreen
import com.thienanz.drinkordare.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            val currentLang = LanguageManager.currentLanguage
            val baseContext = LocalContext.current
            val baseConfig = LocalConfiguration.current

            val localizedConfig = remember(baseConfig, currentLang) {
                LanguageManager.createLocalizedConfiguration(baseConfig, currentLang)
            }
            val localizedContext = remember(baseContext, currentLang) {
                LanguageManager.wrapContext(baseContext, currentLang)
            }

            CompositionLocalProvider(
                LocalConfiguration provides localizedConfig,
                LocalContext provides localizedContext,
                LocalResources provides localizedContext.resources
            ) {
                DrinkOrDareTheme {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = BackgroundCream
                    ) { innerPadding ->
                        DrinkOrDareAppRoot(
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        GameAudioManager.stopActivePlayback()
        if (!isChangingConfigurations) {
            AnalyticsTracker.trackSessionEnd()
        }
    }
}

@Composable
private fun DrinkOrDareAppRoot(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val viewModel: GameViewModel = viewModel()
    val engine = viewModel.engine
    val currentScreen = viewModel.currentScreen
    var showExitDialog by remember { mutableStateOf(false) }

    fun navigateTo(screen: AppScreen) {
        viewModel.navigateTo(screen)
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
            title = { Text(stringResource(id = R.string.exit_dialog_title), fontWeight = FontWeight.Black) },
            text = { Text(stringResource(id = R.string.exit_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        GameAudioManager.playButtonClick()
                        showExitDialog = false
                        navigateTo(AppScreen.HOME)
                    }
                ) {
                    Text(
                        stringResource(id = R.string.exit_dialog_confirm),
                        color = DeckCoral,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        GameAudioManager.playButtonClick()
                        showExitDialog = false
                    }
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
                    onStartClick = {
                        viewModel.selectMode(GameModes.PARTY_CLASSIC)
                        AnalyticsTracker.trackGameModeSelected(GameModes.PARTY_CLASSIC.id)
                        navigateTo(AppScreen.PLAYER_SETUP)
                    },
                    onSelectMode = { mode ->
                        viewModel.selectMode(mode)
                        AnalyticsTracker.trackGameModeSelected(mode.id)
                        navigateTo(AppScreen.PLAYER_SETUP)
                    }
                )
            }

            AppScreen.PLAYER_SETUP -> {
                val isChaosWheelMode = engine.currentGameMode.id == GameModes.CHAOS_WHEEL.id
                val defaultP1 = stringResource(id = R.string.default_player_format, 1)
                val defaultP2 = stringResource(id = R.string.default_player_format, 2)
                val savedPlayers = remember(context) { PlayerStorage.loadSavedPlayers(context) }
                val initialPlayers = when {
                    engine.players.isNotEmpty() -> engine.players
                    savedPlayers.isNotEmpty() -> savedPlayers
                    else -> listOf(Player(name = defaultP1), Player(name = defaultP2))
                }

                PlayerSetupScreen(
                    initialPlayers = initialPlayers,
                    selectedMode = engine.currentGameMode,
                    continueLabel = if (isChaosWheelMode) stringResource(id = R.string.start_game) else null,
                    onBackToHome = { navigateTo(AppScreen.HOME) },
                    onContinue = { updatedPlayers ->
                        PlayerStorage.savePlayerNames(context, updatedPlayers)
                        viewModel.setPlayers(updatedPlayers)
                        if (isChaosWheelMode) {
                            AdMobManager.onNewMatchStarted()
                            viewModel.startGame()
                            AnalyticsTracker.trackGameStart(
                                modeId = engine.currentGameMode.id,
                                playerCount = updatedPlayers.size,
                                totalRounds = engine.totalRounds,
                                timeAttack = engine.isTimeAttackEnabled
                            )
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
                    timeAttackSeconds = engine.timeAttackSeconds,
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
                        AdMobManager.onNewMatchStarted()
                        viewModel.startGame()
                        AnalyticsTracker.trackGameStart(
                            modeId = engine.currentGameMode.id,
                            playerCount = engine.players.size,
                            totalRounds = engine.totalRounds,
                            timeAttack = engine.isTimeAttackEnabled
                        )
                        navigateTo(AppScreen.GAME)
                    }
                )
            }

            AppScreen.GAME -> {
                GameScreen(
                    engine = engine,
                    isPausedByOverlay = showExitDialog,
                    onBackToHome = { showExitDialog = true },
                    onFinishGame = { navigateTo(AppScreen.SUMMARY) },
                    onGrantInGameRewardTokens = { viewModel.grantInGameBonusTokens() }
                )
            }

            AppScreen.SUMMARY -> {
                SummaryScreen(
                    players = engine.players,
                    hasBonusUnlocked = engine.pendingBonusSkips > 0 || engine.pendingBonusReplaces > 0,
                    onGrantBonusTokens = { viewModel.grantSummaryBonusTokens() },
                    onPlayAgain = {
                        AdMobManager.onNewMatchStarted()
                        viewModel.playAgain()
                        AnalyticsTracker.trackGameStart(
                            modeId = engine.currentGameMode.id,
                            playerCount = engine.players.size,
                            totalRounds = engine.totalRounds,
                            timeAttack = engine.isTimeAttackEnabled
                        )
                        navigateTo(AppScreen.GAME)
                    },
                    onBackToHome = { navigateTo(AppScreen.HOME) }
                )
            }
        }
    }
}
