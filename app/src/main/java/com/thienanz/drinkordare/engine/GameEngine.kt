package com.thienanz.drinkordare.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import com.thienanz.drinkordare.data.AppLanguage
import com.thienanz.drinkordare.data.DefaultCardsRepository
import com.thienanz.drinkordare.data.LanguageManager
import com.thienanz.drinkordare.model.CardEffect
import com.thienanz.drinkordare.model.ChallengeCard
import com.thienanz.drinkordare.model.DeckType
import com.thienanz.drinkordare.model.DifficultyLevel
import com.thienanz.drinkordare.model.Player
import kotlin.random.Random

class GameEngine(private val savedStateHandle: SavedStateHandle? = null) {

    companion object {
        private const val KEY_PLAYERS = "engine_players"
        private const val KEY_GAME_MODE = "engine_game_mode"
        private const val KEY_CURRENT_PLAYER_INDEX = "engine_current_player_index"
        private const val KEY_CURRENT_CARD = "engine_current_card"
        private const val KEY_SELECTED_DECKS = "engine_selected_decks"
        private const val KEY_SELECTED_DIFFICULTY = "engine_selected_difficulty"
        private const val KEY_IS_TIME_ATTACK = "engine_is_time_attack_enabled"
        private const val KEY_TIME_ATTACK_SECONDS = "engine_time_attack_seconds"
        private const val KEY_TOTAL_ROUNDS = "engine_total_rounds"
        private const val KEY_IS_GAME_OVER = "engine_is_game_over"
        private const val KEY_ROUND_COUNT = "engine_round_count"
        private const val KEY_COMPLETED_ROUNDS = "engine_completed_rounds"
        private const val KEY_USED_CARD_IDS = "engine_used_card_ids"
        private const val KEY_RECENT_CARD_IDS = "engine_recent_card_ids"
        private const val KEY_PENDING_BONUS_SKIPS = "engine_pending_bonus_skips"
        private const val KEY_PENDING_BONUS_REPLACES = "engine_pending_bonus_replaces"
        private const val KEY_LAST_CUSTOM_CHALLENGE = "engine_last_custom_challenge"
        private const val KEY_LAST_CUSTOM_POINTS = "engine_last_custom_points"

        const val DEFAULT_SKIPS = 2
        const val DEFAULT_REPLACES = 2
        const val STREAK_THRESHOLD = 3
        const val STREAK_BONUS_POINTS = 5
        private const val RECENT_COOLDOWN_WINDOW = 8
    }

    val secretRoundManager = SecretRoundManager(savedStateHandle)

    private var _players by mutableStateOf<List<Player>>(
        savedStateHandle?.get<ArrayList<Player>>(KEY_PLAYERS)?.toList() ?: emptyList()
    )
    @set:JvmName("setPlayersInternal")
    var players: List<Player>
        get() = _players
        private set(value) {
            _players = value
            savedStateHandle?.set(KEY_PLAYERS, ArrayList(value))
        }

    private var _currentGameMode by mutableStateOf<GameMode>(
        savedStateHandle?.get<String>(KEY_GAME_MODE)?.let { GameModes.getById(it) }
            ?: GameModes.PARTY_CLASSIC
    )
    var currentGameMode: GameMode
        get() = _currentGameMode
        private set(value) {
            _currentGameMode = value
            savedStateHandle?.set(KEY_GAME_MODE, value.id)
        }

    private var _currentPlayerIndex by mutableIntStateOf(
        savedStateHandle?.get<Int>(KEY_CURRENT_PLAYER_INDEX) ?: 0
    )
    var currentPlayerIndex: Int
        get() = _currentPlayerIndex
        private set(value) {
            _currentPlayerIndex = value
            savedStateHandle?.set(KEY_CURRENT_PLAYER_INDEX, value)
        }

    private var _currentCard by mutableStateOf(
        savedStateHandle?.get<ChallengeCard>(KEY_CURRENT_CARD)
    )
    var currentCard: ChallengeCard?
        get() = _currentCard
        private set(value) {
            _currentCard = value
            savedStateHandle?.set(KEY_CURRENT_CARD, value)
        }

    private var _selectedDecks by mutableStateOf(
        savedStateHandle?.get<ArrayList<String>>(KEY_SELECTED_DECKS)
            ?.mapNotNull { name -> DeckType.entries.find { it.name == name } }
            ?.toSet()
            ?.ifEmpty { null }
            ?: setOf(DeckType.TRUTH, DeckType.DARE)
    )
    var selectedDecks: Set<DeckType>
        get() = _selectedDecks
        private set(value) {
            _selectedDecks = value
            savedStateHandle?.set(KEY_SELECTED_DECKS, ArrayList(value.map { it.name }))
        }

    private var _selectedDifficulty by mutableStateOf(
        savedStateHandle?.get<String>(KEY_SELECTED_DIFFICULTY)
            ?.let { name -> DifficultyLevel.entries.find { it.name == name } }
            ?: DifficultyLevel.NORMAL
    )
    var selectedDifficulty: DifficultyLevel
        get() = _selectedDifficulty
        private set(value) {
            _selectedDifficulty = value
            savedStateHandle?.set(KEY_SELECTED_DIFFICULTY, value.name)
        }

    private var _isTimeAttackEnabled by mutableStateOf(
        savedStateHandle?.get<Boolean>(KEY_IS_TIME_ATTACK) ?: false
    )
    var isTimeAttackEnabled: Boolean
        get() = _isTimeAttackEnabled
        private set(value) {
            _isTimeAttackEnabled = value
            savedStateHandle?.set(KEY_IS_TIME_ATTACK, value)
        }

    private var _timeAttackSeconds by mutableIntStateOf(
        savedStateHandle?.get<Int>(KEY_TIME_ATTACK_SECONDS) ?: 20
    )
    var timeAttackSeconds: Int
        get() = _timeAttackSeconds
        private set(value) {
            _timeAttackSeconds = value
            savedStateHandle?.set(KEY_TIME_ATTACK_SECONDS, value)
        }

    private var _totalRounds by mutableIntStateOf(
        savedStateHandle?.get<Int>(KEY_TOTAL_ROUNDS) ?: 15 // -1 for Unlimited
    )
    var totalRounds: Int
        get() = _totalRounds
        private set(value) {
            _totalRounds = value
            savedStateHandle?.set(KEY_TOTAL_ROUNDS, value)
        }

    private var _isGameOver by mutableStateOf(
        savedStateHandle?.get<Boolean>(KEY_IS_GAME_OVER) ?: false
    )
    var isGameOver: Boolean
        get() = _isGameOver
        private set(value) {
            _isGameOver = value
            savedStateHandle?.set(KEY_IS_GAME_OVER, value)
        }

    var statusMessage by mutableStateOf<String?>(null)
        private set

    private var _roundCount by mutableIntStateOf(
        savedStateHandle?.get<Int>(KEY_ROUND_COUNT) ?: 0
    )
    var roundCount: Int
        get() = _roundCount
        private set(value) {
            _roundCount = value
            savedStateHandle?.set(KEY_ROUND_COUNT, value)
        }

    private var _completedRoundsCount by mutableIntStateOf(
        savedStateHandle?.get<Int>(KEY_COMPLETED_ROUNDS) ?: 0
    )
    var completedRoundsCount: Int
        get() = _completedRoundsCount
        private set(value) {
            _completedRoundsCount = value
            savedStateHandle?.set(KEY_COMPLETED_ROUNDS, value)
        }

    private var _pendingBonusSkips by mutableIntStateOf(
        savedStateHandle?.get<Int>(KEY_PENDING_BONUS_SKIPS) ?: 0
    )
    val pendingBonusSkips: Int get() = _pendingBonusSkips

    private var _pendingBonusReplaces by mutableIntStateOf(
        savedStateHandle?.get<Int>(KEY_PENDING_BONUS_REPLACES) ?: 0
    )
    val pendingBonusReplaces: Int get() = _pendingBonusReplaces

    private var _lastCustomChallengeText by mutableStateOf(
        savedStateHandle?.get<String>(KEY_LAST_CUSTOM_CHALLENGE) ?: ""
    )
    val lastCustomChallengeText: String get() = _lastCustomChallengeText

    private var _lastCustomChallengePoints by mutableIntStateOf(
        savedStateHandle?.get<Int>(KEY_LAST_CUSTOM_POINTS) ?: 20
    )
    val lastCustomChallengePoints: Int get() = _lastCustomChallengePoints

    private var availableCards: MutableList<ChallengeCard> = mutableListOf()
    private val usedCardIds: MutableSet<String> =
        savedStateHandle?.get<ArrayList<String>>(KEY_USED_CARD_IDS)?.toMutableSet() ?: mutableSetOf()
    private val recentCardIds: ArrayDeque<String> = ArrayDeque(
        savedStateHandle?.get<ArrayList<String>>(KEY_RECENT_CARD_IDS) ?: emptyList()
    )
    private val playerTurnQueue: ArrayDeque<Int> = ArrayDeque()
    private val recentSuggestionIds: ArrayDeque<String> = ArrayDeque()

    val currentPlayer: Player?
        get() = players.getOrNull(currentPlayerIndex)

    fun canShowInterstitialNow(): Boolean {
        return completedRoundsCount > 0 &&
            !isGameOver &&
            !secretRoundManager.isSecretRoundActive
    }

    fun setPlayers(newPlayers: List<Player>) {
        players = newPlayers.toList()
        currentPlayerIndex = 0
        playerTurnQueue.clear()
        roundCount = 0
        completedRoundsCount = 0
        isGameOver = false
        statusMessage = null
        secretRoundManager.reset()
    }

    fun grantNextMatchBonusTokens(extraSkips: Int = 1, extraReplaces: Int = 1) {
        _pendingBonusSkips = (_pendingBonusSkips + extraSkips).coerceAtMost(3)
        _pendingBonusReplaces = (_pendingBonusReplaces + extraReplaces).coerceAtMost(3)
        savedStateHandle?.set(KEY_PENDING_BONUS_SKIPS, _pendingBonusSkips)
        savedStateHandle?.set(KEY_PENDING_BONUS_REPLACES, _pendingBonusReplaces)
    }

    fun grantActivePlayerBonusTokens(extraSkips: Int = 1, extraReplaces: Int = 1): Boolean {
        val active = currentPlayer ?: return false
        players = players.mapIndexed { index, player ->
            if (index == currentPlayerIndex) {
                player.copy(
                    skipsRemaining = player.skipsRemaining + extraSkips,
                    replacesRemaining = player.replacesRemaining + extraReplaces
                )
            } else {
                player
            }
        }
        statusMessage = if (isEnglish()) {
            "🎁 ${active.name} received +$extraSkips Skip & +$extraReplaces Replace!"
        } else {
            "🎁 ${active.name} nhận thêm +$extraSkips Skip & +$extraReplaces Replace!"
        }
        return true
    }

    fun resetPlayersForPlayAgain() {
        val skips = DEFAULT_SKIPS + _pendingBonusSkips
        val replaces = DEFAULT_REPLACES + _pendingBonusReplaces
        _pendingBonusSkips = 0
        _pendingBonusReplaces = 0
        savedStateHandle?.set(KEY_PENDING_BONUS_SKIPS, 0)
        savedStateHandle?.set(KEY_PENDING_BONUS_REPLACES, 0)

        val reset = players.map {
            it.copy(
                score = 0,
                skipsRemaining = skips,
                replacesRemaining = replaces,
                completedCount = 0,
                skipsUsed = 0,
                replacesUsed = 0,
                currentStreak = 0,
                bestStreak = 0,
                hasDoubleXpNext = false
            )
        }
        setPlayers(reset)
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
            timeAttackSeconds = 20
        }
        if (mode.id == GameModes.CHAOS_WHEEL.id) {
            totalRounds = -1
        } else if (totalRounds <= 0) {
            totalRounds = 15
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

        val basePool = if (filtered.isNotEmpty()) filtered else DefaultCardsRepository.allCards
        availableCards = buildEscalatedDeck(basePool)
        usedCardIds.clear()
        recentCardIds.clear()
        persistCardHistory()
        playerTurnQueue.clear()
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
        val trimmed = text.trim().take(180)
        if (trimmed.isEmpty()) return
        _lastCustomChallengeText = trimmed
        _lastCustomChallengePoints = points
        savedStateHandle?.set(KEY_LAST_CUSTOM_CHALLENGE, trimmed)
        savedStateHandle?.set(KEY_LAST_CUSTOM_POINTS, points)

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

        val fresh = pool.filterNot { it.id in recentSuggestionIds }
        val chosen = (fresh.ifEmpty { pool }).random(Random.Default)
        recentSuggestionIds.addLast(chosen.id)
        if (recentSuggestionIds.size > 12) {
            recentSuggestionIds.removeFirst()
        }
        return chosen.getText(language)
    }

    fun previewEarnedPoints(card: ChallengeCard?, player: Player? = currentPlayer): Int {
        if (card == null) return 0
        val base = currentGameMode.calculatePoints(card, isTimeAttackEnabled)
        val multiplied = if (player?.hasDoubleXpNext == true) base * 2 else base
        val nextStreak = (player?.currentStreak ?: 0) + 1
        val streakBonus = if (nextStreak >= STREAK_THRESHOLD) STREAK_BONUS_POINTS else 0
        return multiplied + streakBonus
    }

    fun completeCurrentChallenge() {
        val activePlayer = currentPlayer ?: return
        val card = currentCard ?: return

        val basePoints = currentGameMode.calculatePoints(card, isTimeAttackEnabled)
        val wasDoubleXp = activePlayer.hasDoubleXpNext
        val multipliedPoints = if (wasDoubleXp) basePoints * 2 else basePoints
        val newStreak = activePlayer.currentStreak + 1
        val streakBonus = if (newStreak >= STREAK_THRESHOLD) STREAK_BONUS_POINTS else 0
        val earnedPoints = multipliedPoints + streakBonus

        completedRoundsCount += 1

        var extraEffectNote = ""
        val grantsTokens = card.effect == CardEffect.RESTORE_TOKENS
        val grantsNextDoubleXp = card.effect == CardEffect.DOUBLE_NEXT_XP

        players = players.mapIndexed { index, player ->
            if (index == currentPlayerIndex) {
                player.copy(
                    score = player.score + earnedPoints,
                    completedCount = player.completedCount + 1,
                    currentStreak = newStreak,
                    bestStreak = maxOf(player.bestStreak, newStreak),
                    skipsRemaining = player.skipsRemaining + if (grantsTokens) 1 else 0,
                    replacesRemaining = player.replacesRemaining + if (grantsTokens) 1 else 0,
                    hasDoubleXpNext = grantsNextDoubleXp
                )
            } else {
                player
            }
        }

        if (card.effect == CardEffect.SWAP_LEADER_TRAILER) {
            if (swapLeaderAndTrailerScores()) {
                extraEffectNote = if (isEnglish()) " • 🔄 Scores swapped!" else " • 🔄 Đã đảo điểm!"
            }
        } else if (grantsTokens) {
            extraEffectNote = if (isEnglish()) " • 🛡️ +1 Skip & +1 Replace!" else " • 🛡️ +1 Skip & +1 Replace!"
        } else if (grantsNextDoubleXp) {
            extraEffectNote = if (isEnglish()) " • ⚡ Next turn 2X!" else " • ⚡ Lượt sau X2 điểm!"
        }

        val doubleTag = if (wasDoubleXp) " (2X!)" else ""
        val streakTag = if (streakBonus > 0) " 🔥x$newStreak" else ""
        statusMessage = if (isEnglish()) {
            "${activePlayer.name} completed (+$earnedPoints pts$doubleTag$streakTag)$extraEffectNote"
        } else {
            "${activePlayer.name} hoàn thành (+$earnedPoints điểm$doubleTag$streakTag)$extraEffectNote"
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
                player.copy(
                    skipsRemaining = player.skipsRemaining - 1,
                    skipsUsed = player.skipsUsed + 1,
                    currentStreak = 0
                )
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
                player.copy(
                    replacesRemaining = player.replacesRemaining - 1,
                    replacesUsed = player.replacesUsed + 1
                )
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
        val selected = secretRoundManager.selectedSecretChallenge
        val wasDoubleXp = activePlayer.hasDoubleXpNext
        val totalEarned = if (wasDoubleXp) earnedPoints * 2 else earnedPoints
        val newStreak = activePlayer.currentStreak + 1
        val grantsTokens = selected?.effect == CardEffect.RESTORE_TOKENS
        val grantsNextDoubleXp = selected?.effect == CardEffect.DOUBLE_NEXT_XP

        completedRoundsCount += 1
        players = players.mapIndexed { index, player ->
            if (index == currentPlayerIndex) {
                player.copy(
                    score = player.score + totalEarned,
                    completedCount = player.completedCount + 1,
                    currentStreak = newStreak,
                    bestStreak = maxOf(player.bestStreak, newStreak),
                    skipsRemaining = player.skipsRemaining + if (grantsTokens) 1 else 0,
                    replacesRemaining = player.replacesRemaining + if (grantsTokens) 1 else 0,
                    hasDoubleXpNext = grantsNextDoubleXp
                )
            } else {
                player
            }
        }

        val effectNote = when {
            grantsTokens -> if (isEnglish()) " • 🛡️ +1 Skip & +1 Replace!" else " • 🛡️ +1 Skip & +1 Replace!"
            grantsNextDoubleXp -> if (isEnglish()) " • ⚡ Next turn 2X!" else " • ⚡ Lượt sau X2 điểm!"
            else -> ""
        }
        statusMessage = if (isEnglish()) {
            "Secret Challenge completed (+$totalEarned pts)$effectNote"
        } else {
            "Hoàn thành Thử thách Bí mật (+$totalEarned điểm)$effectNote"
        }
        secretRoundManager.finishSecretRound()
        moveToNextTurn(justFinishedSecret = true)
    }

    fun skipSecretChallenge() {
        statusMessage = if (isEnglish()) {
            "Secret Challenge skipped."
        } else {
            "Đã bỏ qua Thử thách Bí mật."
        }
        secretRoundManager.finishSecretRound()
        moveToNextTurn(justFinishedSecret = true)
    }

    fun onTimeExpired() {
        val activePlayer = currentPlayer ?: return
        players = players.mapIndexed { index, player ->
            if (index == currentPlayerIndex) {
                player.copy(currentStreak = 0)
            } else {
                player
            }
        }
        statusMessage = if (isEnglish()) {
            "Time's up for ${activePlayer.name}! Moving to next turn."
        } else {
            "Hết giờ của ${activePlayer.name}! Chuyển lượt tiếp theo."
        }
        moveToNextTurn()
    }

    private fun swapLeaderAndTrailerScores(): Boolean {
        if (players.size < 2) return false
        var maxIdx = 0
        var minIdx = 0
        players.forEachIndexed { idx, player ->
            if (player.score > players[maxIdx].score) maxIdx = idx
            if (player.score < players[minIdx].score) minIdx = idx
        }
        if (maxIdx == minIdx || players[maxIdx].score == players[minIdx].score) return false
        val maxScore = players[maxIdx].score
        val minScore = players[minIdx].score
        players = players.mapIndexed { idx, player ->
            when (idx) {
                maxIdx -> player.copy(score = minScore)
                minIdx -> player.copy(score = maxScore)
                else -> player
            }
        }
        return true
    }

    private fun moveToNextTurn(justFinishedSecret: Boolean = false) {
        if (totalRounds > 0 && roundCount >= totalRounds) {
            isGameOver = true
            return
        }

        roundCount += 1
        pickNextPlayer(avoidSamePlayer = true)

        val isChaosWheel = currentGameMode.id == GameModes.CHAOS_WHEEL.id
        val isLastRound = totalRounds > 0 && roundCount >= totalRounds
        val allowSecret = !isChaosWheel && !isLastRound && !justFinishedSecret

        val triggeredSecret = if (!justFinishedSecret) {
            secretRoundManager.onNormalTurnCompleted(allowTrigger = allowSecret)
        } else {
            false
        }

        if (!triggeredSecret) {
            if (isChaosWheel) {
                currentCard = null
            } else {
                drawNextCard()
            }
        }
    }

    private fun pickNextPlayer(avoidSamePlayer: Boolean) {
        if (players.isEmpty()) return
        if (players.size == 1) {
            currentPlayerIndex = 0
            return
        }

        if (playerTurnQueue.isEmpty()) {
            refillPlayerQueue(avoidFirstIndex = if (avoidSamePlayer) currentPlayerIndex else null)
        }

        var nextIdx = playerTurnQueue.removeFirst()
        if (avoidSamePlayer && nextIdx == currentPlayerIndex) {
            if (playerTurnQueue.isNotEmpty()) {
                val alternate = playerTurnQueue.removeFirst()
                playerTurnQueue.addLast(nextIdx)
                nextIdx = alternate
            } else {
                val candidates = players.indices.filter { it != currentPlayerIndex }
                nextIdx = candidates.random(Random.Default)
            }
        }
        currentPlayerIndex = nextIdx
    }

    private fun refillPlayerQueue(avoidFirstIndex: Int?) {
        val shuffled = players.indices.shuffled(Random.Default).toMutableList()
        if (avoidFirstIndex != null && shuffled.size > 1 && shuffled.first() == avoidFirstIndex) {
            val swapWith = Random.nextInt(1, shuffled.size)
            val tmp = shuffled[0]
            shuffled[0] = shuffled[swapWith]
            shuffled[swapWith] = tmp
        }
        playerTurnQueue.clear()
        shuffled.forEach { playerTurnQueue.addLast(it) }
    }

    private fun buildEscalatedDeck(pool: List<ChallengeCard>): MutableList<ChallengeCard> {
        if (pool.size <= 4) return pool.shuffled(Random.Default).toMutableList()
        val warmPool = pool.filter { it.difficulty.levelOrder <= DifficultyLevel.NORMAL.levelOrder }
        val intensePool = pool.filter { it.difficulty.levelOrder > DifficultyLevel.NORMAL.levelOrder }

        if (warmPool.isEmpty() || intensePool.isEmpty()) {
            return pool.shuffled(Random.Default).toMutableList()
        }

        // Open the first 2 turns with warm/normal cards, then mix the rest fairly
        val shuffledWarm = warmPool.shuffled(Random.Default).toMutableList()
        val openers = mutableListOf<ChallengeCard>()
        repeat(minOf(2, shuffledWarm.size)) {
            openers.add(shuffledWarm.removeFirst())
        }
        val remainder = (shuffledWarm + intensePool).shuffled(Random.Default)
        return (openers + remainder).toMutableList()
    }

    private fun drawNextCard() {
        if (availableCards.isEmpty()) {
            val filtered = currentGameMode.filterCards(
                allCards = DefaultCardsRepository.allCards,
                selectedDecks = selectedDecks,
                maxDifficulty = selectedDifficulty
            )
            val pool = if (filtered.isNotEmpty()) filtered else DefaultCardsRepository.allCards
            val unused = pool.filterNot { it.id in usedCardIds }

            availableCards = if (unused.isNotEmpty()) {
                unused.shuffled(Random.Default).toMutableList()
            } else {
                usedCardIds.clear()
                val cooledDown = pool.filterNot { it.id in recentCardIds }.shuffled(Random.Default)
                val recentShuffled = pool.filter { it.id in recentCardIds }.shuffled(Random.Default)
                (cooledDown + recentShuffled).toMutableList()
            }
        }

        // Extra guard against immediate repeat if another card exists
        val lastId = currentCard?.id
        val nextCard = if (availableCards.size > 1 && availableCards.first().id == lastId) {
            val chosen = availableCards.removeAt(1)
            chosen
        } else {
            availableCards.removeFirstOrNull()
        }

        if (nextCard != null) {
            usedCardIds.add(nextCard.id)
            recentCardIds.addLast(nextCard.id)
            while (recentCardIds.size > RECENT_COOLDOWN_WINDOW) {
                recentCardIds.removeFirst()
            }
            persistCardHistory()
            currentCard = nextCard
        }
    }

    private fun persistCardHistory() {
        savedStateHandle?.set(KEY_USED_CARD_IDS, ArrayList(usedCardIds))
        savedStateHandle?.set(KEY_RECENT_CARD_IDS, ArrayList(recentCardIds))
    }
}
