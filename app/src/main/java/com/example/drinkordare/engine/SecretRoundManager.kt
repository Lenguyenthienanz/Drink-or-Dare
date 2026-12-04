package com.example.drinkordare.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.drinkordare.data.SecretCardsRepository
import com.example.drinkordare.model.SecretChallenge
import kotlin.random.Random

class SecretRoundManager {

    var isSecretRoundActive by mutableStateOf(false)
        private set

    var currentSecretCards by mutableStateOf<List<SecretChallenge>>(emptyList())
        private set

    var selectedCardIndex by mutableStateOf<Int?>(null)
        private set

    val selectedSecretChallenge: SecretChallenge?
        get() = selectedCardIndex?.let { currentSecretCards.getOrNull(it) }

    private var turnsCompletedCount by mutableIntStateOf(0)
    private var nextTargetTurns by mutableIntStateOf(Random.nextInt(3, 7))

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
