package com.thienanz.drinkordare.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.thienanz.drinkordare.engine.GameEngine
import com.thienanz.drinkordare.engine.GameMode
import com.thienanz.drinkordare.model.DeckType
import com.thienanz.drinkordare.model.DifficultyLevel
import com.thienanz.drinkordare.model.Player

enum class AppScreen {
    HOME,
    PLAYER_SETUP,
    DECK_SELECTION,
    GAME,
    SUMMARY
}

class GameViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val engine = GameEngine(savedStateHandle)

    private var _currentScreen by mutableStateOf(
        savedStateHandle.get<String>("current_screen")?.let {
            try { AppScreen.valueOf(it) } catch (_: Exception) { AppScreen.HOME }
        } ?: AppScreen.HOME
    )
    var currentScreen: AppScreen
        get() = _currentScreen
        private set(value) {
            _currentScreen = value
            savedStateHandle["current_screen"] = value.name
        }

    fun navigateTo(screen: AppScreen) {
        currentScreen = screen
    }

    fun selectMode(mode: GameMode) {
        engine.selectGameMode(mode)
    }

    fun setPlayers(players: List<Player>) {
        engine.setPlayers(players)
    }

    fun updateConfig(
        decks: Set<DeckType>,
        difficulty: DifficultyLevel,
        timeAttack: Boolean,
        roundsLimit: Int,
        mode: GameMode = engine.currentGameMode
    ) {
        engine.updateGameConfig(
            decks = decks,
            difficulty = difficulty,
            timeAttack = timeAttack,
            roundsLimit = roundsLimit,
            mode = mode
        )
    }

    fun startGame() {
        engine.startGame()
    }

    fun playAgain() {
        engine.resetPlayersForPlayAgain()
        engine.startGame()
    }

    fun grantSummaryBonusTokens() {
        engine.grantNextMatchBonusTokens(extraSkips = 1, extraReplaces = 1)
    }

    fun grantInGameBonusTokens(): Boolean {
        return engine.grantActivePlayerBonusTokens(extraSkips = 1, extraReplaces = 1)
    }
}
