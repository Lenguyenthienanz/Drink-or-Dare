package com.example.drinkordare.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.drinkordare.engine.GameEngine
import com.example.drinkordare.engine.GameMode
import com.example.drinkordare.model.DeckType
import com.example.drinkordare.model.DifficultyLevel
import com.example.drinkordare.model.Player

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

    var currentScreen: AppScreen
        get() = savedStateHandle.get<String>("current_screen")?.let {
            try { AppScreen.valueOf(it) } catch (_: Exception) { AppScreen.HOME }
        } ?: AppScreen.HOME
        set(value) {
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

    fun completeChallenge() {
        engine.completeCurrentChallenge()
    }

    fun skipChallenge(): Boolean {
        return engine.skipCurrentChallenge()
    }

    fun replaceCard(): Boolean {
        return engine.replaceCurrentCard()
    }

    fun completeSecretChallenge(points: Int) {
        engine.completeSecretChallenge(points)
    }

    fun skipSecretChallenge() {
        engine.skipSecretChallenge()
    }

    fun onTimeExpired() {
        engine.onTimeExpired()
    }

    fun clearStatusMessage() {
        engine.clearStatusMessage()
    }
}
