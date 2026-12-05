package com.example.drinkordare.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.drinkordare.data.AppLanguage
import com.example.drinkordare.data.DefaultCardsRepository
import com.example.drinkordare.data.LanguageManager
import com.example.drinkordare.model.ChallengeCard
import com.example.drinkordare.model.DeckType
import com.example.drinkordare.model.DifficultyLevel
import com.example.drinkordare.model.Player
import kotlin.random.Random

import androidx.lifecycle.SavedStateHandle

class GameEngine(private val savedStateHandle: SavedStateHandle? = null) {

    @set:JvmName("setPlayersInternal")
    var players: List<Player>
        get() = savedStateHandle?.get<List<Player>>("engine_players") ?: _players
        private set(value) {
            _players = value
            savedStateHandle?.set("engine_players", value)
        }
    private var _players by mutableStateOf<List<Player>>(emptyList())

    val secretRoundManager = SecretRoundManager(savedStateHandle)

    var currentGameMode: GameMode
        get() = savedStateHandle?.get<String>("engine_game_mode")?.let { GameModes.getById(it) } ?: _currentGameMode
        private set(value) {
            _currentGameMode = value
            savedStateHandle?.set("engine_game_mode", value.id)
        }
    private var _currentGameMode by mutableStateOf<GameMode>(GameModes.PARTY_CLASSIC)

    var currentPlayerIndex: Int
        get() = savedStateHandle?.get<Int>("engine_current_player_index") ?: _currentPlayerIndex
        private set(value) {
            _currentPlayerIndex = value
            savedStateHandle?.set("engine_current_player_index", value)
        }
    private var _currentPlayerIndex by mutableIntStateOf(0)

    var currentCard: ChallengeCard?
        get() = savedStateHandle?.get<ChallengeCard>("engine_current_card") ?: _currentCard
        private set(value) {
            _currentCard = value
            savedStateHandle?.set("engine_current_card", value)
        }
    private var _currentCard by mutableStateOf<ChallengeCard?>(null)

    var selectedDecks: Set<DeckType>
        get() = savedStateHandle?.get<List<DeckType>>("engine_selected_decks")?.toSet() ?: _selectedDecks
        private set(value) {
            _selectedDecks = value
            savedStateHandle?.set("engine_selected_decks", value.toList())
        }
    private var _selectedDecks by mutableStateOf(setOf(DeckType.TRUTH, DeckType.DARE))

    var selectedDifficulty: DifficultyLevel
        get() = savedStateHandle?.get<DifficultyLevel>("engine_selected_difficulty") ?: _selectedDifficulty
        private set(value) {
            _selectedDifficulty = value
            savedStateHandle?.set("engine_selected_difficulty", value)
        }
    private var _selectedDifficulty by mutableStateOf(DifficultyLevel.NORMAL)

    var isTimeAttackEnabled: Boolean
        get() = savedStateHandle?.get<Boolean>("engine_is_time_attack_enabled") ?: _isTimeAttackEnabled
        private set(value) {
            _isTimeAttackEnabled = value
            savedStateHandle?.set("engine_is_time_attack_enabled", value)
        }
    private var _isTimeAttackEnabled by mutableStateOf(false)

    var timeAttackSeconds: Int
        get() = savedStateHandle?.get<Int>("engine_time_attack_seconds") ?: _timeAttackSeconds
        private set(value) {
            _timeAttackSeconds = value
            savedStateHandle?.set("engine_time_attack_seconds", value)
        }
    private var _timeAttackSeconds by mutableIntStateOf(20)

    var totalRounds: Int
        get() = savedStateHandle?.get<Int>("engine_total_rounds") ?: _totalRounds
        private set(value) {
            _totalRounds = value
            savedStateHandle?.set("engine_total_rounds", value)
        }
    private var _totalRounds by mutableIntStateOf(15) // -1 for Unlimited

    var isGameOver: Boolean
        get() = savedStateHandle?.get<Boolean>("engine_is_game_over") ?: _isGameOver
        private set(value) {
            _isGameOver = value
            savedStateHandle?.set("engine_is_game_over", value)
        }
    private var _isGameOver by mutableStateOf(false)

    var statusMessage by mutableStateOf<String?>(null)
        private set

    var roundCount by mutableIntStateOf(0)
        private set

    var completedRoundsCount by mutableIntStateOf(0)
        private set

    fun shouldShowInterstitial(): Boolean = completedRoundsCount > 0 && completedRoundsCount % 5 == 0

    private var availableCards: MutableList<ChallengeCard> = mutableListOf()
    private val usedCardIds: MutableSet<String> = mutableSetOf()

    val currentPlayer: Player?
        get() = players.getOrNull(currentPlayerIndex)

    fun setPlayers(newPlayers: List<Player>) {
        players = newPlayers
        currentPlayerIndex = 0
        roundCount = 0
        completedRoundsCount = 0
        isGameOver = false
        statusMessage = null
        secretRoundManager.reset()
    }

    private fun isEnglish(): Boolean = LanguageManager.currentLanguage == AppLanguage.ENGLISH

    fun selectPlayer(player: Player) {
        val idx = players.indexOfFirst { it.id == player.id }
        if (idx >= 0) {
            currentPlayerIndex = idx
            statusMessage = null
        }
    }

    fun clearStatusMessage() {
        statusMessage = null
    }

    fun selectGameMode(mode: GameMode) {
        currentGameMode = mode
        selectedDecks = mode.defaultDecks
        mode.defaultTimeLimitSeconds?.let {
            isTimeAttackEnabled = true
            timeAttackSeconds = it
        } ?: run {
            isTimeAttackEnabled = false
        }
    }

    fun updateGameConfig(
        decks: Set<DeckType>,
        difficulty: DifficultyLevel,
        timeAttack: Boolean = isTimeAttackEnabled,
        secondsPerTurn: Int = timeAttackSeconds,
        roundsLimit: Int = totalRounds,
        mode: GameMode = currentGameMode
    ) {
        currentGameMode = mode
        selectedDecks = if (decks.isEmpty()) mode.defaultDecks else decks
        selectedDifficulty = difficulty
        isTimeAttackEnabled = timeAttack
        timeAttackSeconds = secondsPerTurn.coerceIn(10, 60)
        totalRounds = roundsLimit
    }

    fun startGame() {
        if (players.size < currentGameMode.minPlayers) {
            statusMessage = if (isEnglish()) {
                "Need at least ${currentGameMode.minPlayers} players for this mode!"
            } else {
                "Cần ít nhất ${currentGameMode.minPlayers} người chơi cho chế độ này!"
            }
            return
        }

        val filtered = currentGameMode.filterCards(
            allCards = DefaultCardsRepository.allCards,
            selectedDecks = selectedDecks,
            maxDifficulty = selectedDifficulty
        )

        availableCards = (if (filtered.isNotEmpty()) filtered else DefaultCardsRepository.allCards)
            .shuffled(Random.Default)
            .toMutableList()
        usedCardIds.clear()
        roundCount = 1
        completedRoundsCount = 0
        isGameOver = false
        statusMessage = null
        secretRoundManager.reset()

        pickNextPlayer(avoidSamePlayer = false)
        if (currentGameMode.id == GameModes.CHAOS_WHEEL.id) {
            currentCard = null
        } else {
            drawNextCard()
        }
    }

    fun setCustomChallenge(text: String, points: Int = 20) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        currentCard = ChallengeCard(
            id = "custom_${roundCount}_${System.nanoTime()}",
            textVi = trimmed,
            textEn = trimmed,
            deckType = DeckType.CHAOS,
            difficulty = DifficultyLevel.NORMAL,
            points = points
        )
        statusMessage = null
    }

    fun drawSuggestionText(language: AppLanguage = LanguageManager.currentLanguage): String {
        val pool = DefaultCardsRepository.allCards.filter {
            it.deckType == DeckType.DARE || it.deckType == DeckType.CHAOS || it.deckType == DeckType.TRUTH
        }.ifEmpty { DefaultCardsRepository.allCards }
        return pool.random(Random.Default).getText(language)
    }

    fun completeCurrentChallenge() {
        val activePlayer = currentPlayer ?: return
        val card = currentCard ?: return

        val earnedPoints = currentGameMode.calculatePoints(card, isTimeAttackEnabled)
        completedRoundsCount++

        players = players.mapIndexed { index, player ->
            if (index == currentPlayerIndex) {
                player.copy(score = player.score + earnedPoints)
            } else {
                player
            }
        }

        statusMessage = if (isEnglish()) {
            "${activePlayer.name} completed (+$earnedPoints pts)!"
        } else {
            "${activePlayer.name} hoàn thành (+$earnedPoints điểm)!"
        }
        moveToNextTurn()
    }

    fun skipCurrentChallenge(): Boolean {
        val activePlayer = currentPlayer ?: return false
        if (activePlayer.skipsRemaining <= 0) {
            statusMessage = if (isEnglish()) {
                "${activePlayer.name} has no Skips left!"
            } else {
                "${activePlayer.name} đã hết lượt Skip!"
            }
            return false
        }

        players = players.mapIndexed { index, player ->
            if (index == currentPlayerIndex) {
                player.copy(skipsRemaining = player.skipsRemaining - 1)
            } else {
                player
            }
        }

        statusMessage = if (isEnglish()) {
            "${activePlayer.name} skipped (${activePlayer.skipsRemaining - 1} Skips left)."
        } else {
            "${activePlayer.name} đã bỏ qua lượt (còn ${activePlayer.skipsRemaining - 1} Skip)."
        }
        moveToNextTurn()
        return true
    }

    fun replaceCurrentCard(): Boolean {
        val activePlayer = currentPlayer ?: return false
        if (activePlayer.replacesRemaining <= 0) {
            statusMessage = if (isEnglish()) {
                "${activePlayer.name} has no Replaces left!"
            } else {
                "${activePlayer.name} đã hết lượt Replace!"
            }
            return false
        }

        players = players.mapIndexed { index, player ->
            if (index == currentPlayerIndex) {
                player.copy(replacesRemaining = player.replacesRemaining - 1)
            } else {
                player
            }
        }

        statusMessage = if (isEnglish()) {
            "${activePlayer.name} drew a replacement card!"
        } else {
            "${activePlayer.name} đã đổi thẻ mới!"
        }
        drawNextCard()
        return true
    }

    fun completeSecretChallenge(earnedPoints: Int) {
        val activePlayer = currentPlayer ?: return
        completedRoundsCount++
        players = players.mapIndexed { index, player ->
            if (index == currentPlayerIndex) {
                player.copy(score = player.score + earnedPoints)
            } else {
                player
            }
        }
        statusMessage = if (isEnglish()) {
            "Secret Challenge completed (+$earnedPoints pts)!"
        } else {
            "Hoàn thành Thử thách Bí mật (+$earnedPoints điểm)!"
        }
        secretRoundManager.finishSecretRound()
        moveToNextTurn()
    }

    fun skipSecretChallenge() {
        statusMessage = if (isEnglish()) {
            "Secret Challenge skipped."
        } else {
            "Đã bỏ qua Thử thách Bí mật."
        }
        secretRoundManager.finishSecretRound()
        moveToNextTurn()
    }

    fun onTimeExpired() {
        val activePlayer = currentPlayer ?: return
        statusMessage = if (isEnglish()) {
            "Time's up for ${activePlayer.name}! Moving to next turn."
        } else {
            "Hết giờ của ${activePlayer.name}! Chuyển lượt tiếp theo."
        }
        moveToNextTurn()
    }

    private fun moveToNextTurn() {
        if (totalRounds > 0 && roundCount >= totalRounds) {
            isGameOver = true
            return
        }

        roundCount += 1
        pickNextPlayer(avoidSamePlayer = true)

        if (!secretRoundManager.onNormalTurnCompleted()) {
            if (currentGameMode.id == GameModes.CHAOS_WHEEL.id) {
                currentCard = null
            } else {
                drawNextCard()
            }
        }
    }

    private fun pickNextPlayer(avoidSamePlayer: Boolean) {
        if (players.isEmpty()) return
        if (players.size == 1 || !avoidSamePlayer) {
            currentPlayerIndex = Random.nextInt(players.size)
            return
        }

        val candidateIndices = players.indices.filter { it != currentPlayerIndex }
        currentPlayerIndex = candidateIndices.random(Random.Default)
    }

    private fun drawNextCard() {
        if (availableCards.isEmpty()) {
            val filtered = currentGameMode.filterCards(
                allCards = DefaultCardsRepository.allCards,
                selectedDecks = selectedDecks,
                maxDifficulty = selectedDifficulty
            )
            val pool = if (filtered.isNotEmpty()) filtered else DefaultCardsRepository.allCards
            availableCards = pool
                .filterNot { it.id in usedCardIds }
                .ifEmpty { pool }
                .shuffled(Random.Default)
                .toMutableList()

            if (availableCards.size == pool.size) {
                usedCardIds.clear()
            }
        }

        val nextCard = availableCards.removeFirstOrNull()
        if (nextCard != null) {
            usedCardIds.add(nextCard.id)
            currentCard = nextCard
        }
    }
}
