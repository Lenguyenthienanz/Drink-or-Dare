package com.thienanz.drinkordare.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import com.thienanz.drinkordare.data.SecretCardsRepository
import com.thienanz.drinkordare.model.SecretChallenge
import kotlin.random.Random

class SecretRoundManager(private val savedStateHandle: SavedStateHandle? = null) {

    companion object {
        private const val KEY_ACTIVE = "secret_round_active"
        private const val KEY_CARDS = "secret_current_cards"
        private const val KEY_SELECTED_INDEX = "secret_selected_index"
        private const val KEY_TURNS_COMPLETED = "secret_turns_completed"
        private const val KEY_NEXT_TARGET = "secret_next_target"
        private const val KEY_USED_IDS = "secret_used_ids"
        private const val KEY_TRIGGERED_COUNT = "secret_triggered_count"

        const val FIRST_MIN_TURNS = 5
        const val FIRST_MAX_TURNS_EXCLUSIVE = 8   // 5..7 turns
        const val NEXT_MIN_TURNS = 6
        const val NEXT_MAX_TURNS_EXCLUSIVE = 10   // 6..9 turns
    }

    private var _isSecretRoundActive by mutableStateOf(
        savedStateHandle?.get<Boolean>(KEY_ACTIVE) ?: false
    )
    var isSecretRoundActive: Boolean
        get() = _isSecretRoundActive
        private set(value) {
            _isSecretRoundActive = value
            savedStateHandle?.set(KEY_ACTIVE, value)
        }

    private var _currentSecretCards by mutableStateOf<List<SecretChallenge>>(
        savedStateHandle?.get<ArrayList<SecretChallenge>>(KEY_CARDS)?.toList() ?: emptyList()
    )
    var currentSecretCards: List<SecretChallenge>
        get() = _currentSecretCards
        private set(value) {
            _currentSecretCards = value
            savedStateHandle?.set(KEY_CARDS, ArrayList(value))
        }

    private var _selectedCardIndex by mutableStateOf(
        savedStateHandle?.get<Int>(KEY_SELECTED_INDEX)
    )
    var selectedCardIndex: Int?
        get() = _selectedCardIndex
        private set(value) {
            _selectedCardIndex = value
            savedStateHandle?.set(KEY_SELECTED_INDEX, value)
        }

    val selectedSecretChallenge: SecretChallenge?
        get() = selectedCardIndex?.let { currentSecretCards.getOrNull(it) }

    private var _turnsCompletedCount by mutableIntStateOf(
        savedStateHandle?.get<Int>(KEY_TURNS_COMPLETED) ?: 0
    )
    private var turnsCompletedCount: Int
        get() = _turnsCompletedCount
        set(value) {
            _turnsCompletedCount = value
            savedStateHandle?.set(KEY_TURNS_COMPLETED, value)
        }

    private var _nextTargetTurns by mutableIntStateOf(
        savedStateHandle?.get<Int>(KEY_NEXT_TARGET)
            ?: Random.nextInt(FIRST_MIN_TURNS, FIRST_MAX_TURNS_EXCLUSIVE)
    )
    internal var nextTargetTurns: Int
        get() = _nextTargetTurns
        private set(value) {
            _nextTargetTurns = value
            savedStateHandle?.set(KEY_NEXT_TARGET, value)
        }

    private var _triggeredCount by mutableIntStateOf(
        savedStateHandle?.get<Int>(KEY_TRIGGERED_COUNT) ?: 0
    )
    val triggeredCount: Int
        get() = _triggeredCount

    private val usedSecretCardIds: MutableSet<String> =
        savedStateHandle?.get<ArrayList<String>>(KEY_USED_IDS)?.toMutableSet() ?: mutableSetOf()

    fun onNormalTurnCompleted(allowTrigger: Boolean = true): Boolean {
        if (isSecretRoundActive) return false

        turnsCompletedCount += 1
        if (allowTrigger && turnsCompletedCount >= nextTargetTurns) {
            triggerSecretRound()
            return true
        }
        return false
    }

    fun triggerSecretRound() {
        val batch = SecretCardsRepository.getRandomBatch(
            count = 6,
            excludeIds = usedSecretCardIds
        )
        if (batch.size < 6) {
            usedSecretCardIds.clear()
        }
        val finalBatch = if (batch.size >= 6) batch else SecretCardsRepository.getRandomBatch(6)
        currentSecretCards = finalBatch
        selectedCardIndex = null
        _triggeredCount += 1
        savedStateHandle?.set(KEY_TRIGGERED_COUNT, _triggeredCount)
        isSecretRoundActive = true
    }

    fun selectCard(index: Int): SecretChallenge? {
        if (selectedCardIndex != null || index !in currentSecretCards.indices) return null
        selectedCardIndex = index
        val selected = currentSecretCards.getOrNull(index)
        if (selected != null) {
            usedSecretCardIds.add(selected.id)
            savedStateHandle?.set(KEY_USED_IDS, ArrayList(usedSecretCardIds))
        }
        return selected
    }

    fun finishSecretRound() {
        isSecretRoundActive = false
        selectedCardIndex = null
        turnsCompletedCount = 0
        nextTargetTurns = Random.nextInt(NEXT_MIN_TURNS, NEXT_MAX_TURNS_EXCLUSIVE)
    }

    fun reset() {
        isSecretRoundActive = false
        currentSecretCards = emptyList()
        selectedCardIndex = null
        turnsCompletedCount = 0
        _triggeredCount = 0
        savedStateHandle?.set(KEY_TRIGGERED_COUNT, 0)
        usedSecretCardIds.clear()
        savedStateHandle?.set(KEY_USED_IDS, ArrayList<String>())
        nextTargetTurns = Random.nextInt(FIRST_MIN_TURNS, FIRST_MAX_TURNS_EXCLUSIVE)
    }
}
