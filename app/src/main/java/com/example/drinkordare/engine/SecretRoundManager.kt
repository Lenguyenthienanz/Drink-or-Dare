package com.example.drinkordare.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.drinkordare.data.SecretCardsRepository
import com.example.drinkordare.model.SecretChallenge
import androidx.lifecycle.SavedStateHandle
import kotlin.random.Random

class SecretRoundManager(private val savedStateHandle: SavedStateHandle? = null) {

    var isSecretRoundActive: Boolean
        get() = savedStateHandle?.get<Boolean>("secret_round_active") ?: _isSecretRoundActive
        private set(value) {
            _isSecretRoundActive = value
            savedStateHandle?.set("secret_round_active", value)
        }
    private var _isSecretRoundActive by mutableStateOf(false)

    var currentSecretCards: List<SecretChallenge>
        get() = savedStateHandle?.get<List<SecretChallenge>>("secret_current_cards") ?: _currentSecretCards
        private set(value) {
            _currentSecretCards = value
            savedStateHandle?.set("secret_current_cards", value)
        }
    private var _currentSecretCards by mutableStateOf<List<SecretChallenge>>(emptyList())

    var selectedCardIndex: Int?
        get() = savedStateHandle?.get<Int>("secret_selected_index") ?: _selectedCardIndex
        private set(value) {
            _selectedCardIndex = value
            savedStateHandle?.set("secret_selected_index", value)
        }
    private var _selectedCardIndex by mutableStateOf<Int?>(null)

    val selectedSecretChallenge: SecretChallenge?
        get() = selectedCardIndex?.let { currentSecretCards.getOrNull(it) }

    private var turnsCompletedCount: Int
        get() = savedStateHandle?.get<Int>("secret_turns_completed") ?: _turnsCompletedCount
        set(value) {
            _turnsCompletedCount = value
            savedStateHandle?.set("secret_turns_completed", value)
        }
    private var _turnsCompletedCount by mutableIntStateOf(0)

    private var nextTargetTurns: Int
        get() = savedStateHandle?.get<Int>("secret_next_target") ?: _nextTargetTurns
        set(value) {
            _nextTargetTurns = value
            savedStateHandle?.set("secret_next_target", value)
        }
    private var _nextTargetTurns by mutableIntStateOf(Random.nextInt(3, 7))

    fun onNormalTurnCompleted(): Boolean {
        if (isSecretRoundActive) return false

        turnsCompletedCount += 1
        if (turnsCompletedCount >= nextTargetTurns) {
            triggerSecretRound()
            return true
        }
        return false
    }

    fun triggerSecretRound() {
        currentSecretCards = SecretCardsRepository.getRandomBatch(6)
        selectedCardIndex = null
        isSecretRoundActive = true
    }

    fun selectCard(index: Int): SecretChallenge? {
        if (selectedCardIndex != null || index !in currentSecretCards.indices) return null
        selectedCardIndex = index
        return currentSecretCards.getOrNull(index)
    }

    fun finishSecretRound() {
        isSecretRoundActive = false
        selectedCardIndex = null
        turnsCompletedCount = 0
        nextTargetTurns = Random.nextInt(3, 7)
    }

    fun reset() {
        isSecretRoundActive = false
        selectedCardIndex = null
        turnsCompletedCount = 0
        nextTargetTurns = Random.nextInt(3, 7)
    }
}
