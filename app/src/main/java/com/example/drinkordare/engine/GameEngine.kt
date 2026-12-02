package com.example.drinkordare.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.drinkordare.data.DefaultCardsRepository
import com.example.drinkordare.model.ChallengeCard
import com.example.drinkordare.model.DeckType
import com.example.drinkordare.model.DifficultyLevel
import com.example.drinkordare.model.Player
import kotlin.random.Random

class GameEngine {

    @set:JvmName("setPlayersInternal")
    var players by mutableStateOf<List<Player>>(emptyList())
        private set

    var currentPlayerIndex by mutableIntStateOf(0)
        private set

    var currentCard by mutableStateOf<ChallengeCard?>(null)
        private set

    var selectedDecks by mutableStateOf(setOf(DeckType.TRUTH, DeckType.DARE))
        private set

    var selectedDifficulty by mutableStateOf(DifficultyLevel.NORMAL)
        private set

    var isTimeAttackEnabled by mutableStateOf(false)
        private set

    var timeAttackSeconds by mutableIntStateOf(20)
        private set

    var statusMessage by mutableStateOf<String?>(null)
        private set

    var roundCount by mutableIntStateOf(0)
        private set

    private var availableCards: MutableList<ChallengeCard> = mutableListOf()
    private val usedCardIds: MutableSet<String> = mutableSetOf()

    val currentPlayer: Player?
        get() = players.getOrNull(currentPlayerIndex)

    fun setPlayers(newPlayers: List<Player>) {
        players = newPlayers
        currentPlayerIndex = 0
        roundCount = 0
        statusMessage = null
    }

    fun updateGameConfig(
        decks: Set<DeckType>,
        difficulty: DifficultyLevel,
        timeAttack: Boolean = isTimeAttackEnabled,
        secondsPerTurn: Int = timeAttackSeconds
    ) {
        selectedDecks = if (decks.isEmpty()) setOf(DeckType.TRUTH) else decks
        selectedDifficulty = difficulty
        isTimeAttackEnabled = timeAttack
        timeAttackSeconds = secondsPerTurn.coerceIn(10, 60)
    }

    fun startGame() {
        if (players.size < 2) {
            statusMessage = "Cần ít nhất 2 người chơi để bắt đầu!"
            return
        }

        val filtered = DefaultCardsRepository.getCardsByFilter(
            selectedDecks = selectedDecks,
            maxDifficulty = selectedDifficulty
        )

        availableCards = (if (filtered.isNotEmpty()) filtered else DefaultCardsRepository.allCards)
            .shuffled(Random.Default)
            .toMutableList()
        usedCardIds.clear()
        roundCount = 1
        statusMessage = null

        pickNextPlayer(avoidSamePlayer = false)
        drawNextCard()
    }

    fun completeCurrentChallenge() {
        val activePlayer = currentPlayer ?: return
        val card = currentCard ?: return

        players = players.mapIndexed { index, player ->
            if (index == currentPlayerIndex) {
                player.copy(score = player.score + card.points)
            } else {
                player
            }
        }

        statusMessage = "${activePlayer.name} hoàn thành (+${card.points} điểm)!"
        moveToNextTurn()
    }

    fun skipCurrentChallenge(): Boolean {
        val activePlayer = currentPlayer ?: return false
        if (activePlayer.skipsRemaining <= 0) {
            statusMessage = "${activePlayer.name} đã hết lượt Skip!"
            return false
        }

        players = players.mapIndexed { index, player ->
            if (index == currentPlayerIndex) {
                player.copy(skipsRemaining = player.skipsRemaining - 1)
            } else {
                player
            }
        }

        statusMessage = "${activePlayer.name} đã bỏ qua lượt (còn ${activePlayer.skipsRemaining - 1} Skip)."
        moveToNextTurn()
        return true
    }

    fun replaceCurrentCard(): Boolean {
        val activePlayer = currentPlayer ?: return false
        if (activePlayer.replacesRemaining <= 0) {
            statusMessage = "${activePlayer.name} đã hết lượt Replace!"
            return false
        }

        players = players.mapIndexed { index, player ->
            if (index == currentPlayerIndex) {
                player.copy(replacesRemaining = player.replacesRemaining - 1)
            } else {
                player
            }
        }

        statusMessage = "${activePlayer.name} đã đổi thẻ mới!"
        drawNextCard()
        return true
    }

    fun onTimeExpired() {
        val activePlayer = currentPlayer ?: return
        statusMessage = "Hết giờ của ${activePlayer.name}! Chuyển lượt tiếp theo."
        moveToNextTurn()
    }

    private fun moveToNextTurn() {
        roundCount += 1
        pickNextPlayer(avoidSamePlayer = true)
        drawNextCard()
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
            val filtered = DefaultCardsRepository.getCardsByFilter(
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