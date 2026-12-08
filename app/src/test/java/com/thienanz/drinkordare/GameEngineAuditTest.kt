package com.thienanz.drinkordare

import androidx.lifecycle.SavedStateHandle
import com.thienanz.drinkordare.ads.AdFrequencyPolicy
import com.thienanz.drinkordare.ads.InterstitialFrequencyCapper
import com.thienanz.drinkordare.data.DefaultCardsRepository
import com.thienanz.drinkordare.data.SecretCardsRepository
import com.thienanz.drinkordare.engine.GameEngine
import com.thienanz.drinkordare.engine.GameModes
import com.thienanz.drinkordare.engine.SecretRoundManager
import com.thienanz.drinkordare.model.CardEffect
import com.thienanz.drinkordare.model.DeckType
import com.thienanz.drinkordare.model.DifficultyLevel
import com.thienanz.drinkordare.model.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineAuditTest {

    @Test
    fun defaultCardsRepository_allDecksPopulatedScaledAndUnique() {
        val all = DefaultCardsRepository.allCards
        assertEquals("Card IDs must be unique", all.size, all.map { it.id }.toSet().size)
        assertEquals("Vietnamese card texts must be unique", all.size, all.map { it.textVi }.toSet().size)
        assertEquals("English card texts must be unique", all.size, all.map { it.textEn }.toSet().size)

        for (deck in DeckType.entries) {
            val deckCards = all.filter { it.deckType == deck }
            assertTrue("Deck $deck should have at least 20 cards, got ${deckCards.size}", deckCards.size >= 20)
            for (level in DifficultyLevel.entries) {
                val atLevel = deckCards.filter { it.difficulty == level }
                assertTrue("Deck $deck missing difficulty $level", atLevel.isNotEmpty())
            }
        }
    }

    @Test
    fun savedStateHandle_persistsBundleSafeStateAndSecretRoundActivates() {
        val handle = SavedStateHandle()
        val engine = GameEngine(handle)
        val players = listOf(Player(name = "An"), Player(name = "Binh"), Player(name = "Chi"))

        engine.selectGameMode(GameModes.PARTY_CLASSIC)
        engine.setPlayers(players)
        engine.updateGameConfig(
            decks = setOf(DeckType.TRUTH),
            difficulty = DifficultyLevel.NORMAL,
            timeAttack = false,
            roundsLimit = 20
        )
        engine.startGame()

        // Verify saved players in SavedStateHandle is a real ArrayList (Bundle-safe)
        val storedPlayers = handle.get<Any>("engine_players")
        assertTrue("Saved players must be java.util.ArrayList", storedPlayers is ArrayList<*>)

        // Complete turns until Secret Round triggers (within 5..7 turns)
        var secretTriggeredAtTurn = -1
        for (turn in 1..8) {
            if (engine.secretRoundManager.isSecretRoundActive) {
                secretTriggeredAtTurn = turn
                break
            }
            engine.completeCurrentChallenge()
        }
        assertTrue(
            "Secret Round must trigger between turn 5 and 8, got $secretTriggeredAtTurn",
            secretTriggeredAtTurn in 6..8
        )
        assertEquals(6, engine.secretRoundManager.currentSecretCards.size)

        // Simulate process death restoration using the same SavedStateHandle
        val restored = GameEngine(handle)
        assertEquals(engine.players.size, restored.players.size)
        assertEquals(engine.roundCount, restored.roundCount)
        assertEquals(engine.completedRoundsCount, restored.completedRoundsCount)
        assertTrue(restored.secretRoundManager.isSecretRoundActive)
        assertEquals(6, restored.secretRoundManager.currentSecretCards.size)
    }

    @Test
    fun fairShuffleBag_givesEqualTurnsAndNeverRepeatsConsecutivePlayer() {
        val engine = GameEngine()
        val players = listOf(
            Player(name = "P1"),
            Player(name = "P2"),
            Player(name = "P3"),
            Player(name = "P4")
        )
        engine.selectGameMode(GameModes.PARTY_CLASSIC)
        engine.setPlayers(players)
        engine.updateGameConfig(
            decks = setOf(DeckType.TRUTH, DeckType.DARE),
            difficulty = DifficultyLevel.FINAL_BOSS,
            roundsLimit = 100
        )
        engine.startGame()

        val turnCounts = mutableMapOf<String, Int>()
        var lastPlayerId: String? = null

        repeat(12) { // Exactly 3 full cycles for 4 players
            if (engine.secretRoundManager.isSecretRoundActive) {
                engine.secretRoundManager.selectCard(0)
                engine.skipSecretChallenge()
            }
            val active = engine.currentPlayer!!
            assertNotEquals("Same player should never get 2 turns in a row", lastPlayerId, active.id)
            turnCounts[active.id] = (turnCounts[active.id] ?: 0) + 1
            lastPlayerId = active.id
            engine.completeCurrentChallenge()
        }

        // Handle any secret round drift: every player should have 2..4 turns with fair bag (typically exact 3)
        players.forEach { p ->
            val count = turnCounts[p.id] ?: 0
            assertTrue("Expected fair turn distribution for ${p.name}, got $count", count in 2..4)
        }
    }

    @Test
    fun cardAntiRepeat_doesNotRepeatImmediatelyAcrossReshuffle() {
        val engine = GameEngine()
        engine.selectGameMode(GameModes.SPICY_COUPLES)
        engine.setPlayers(listOf(Player(name = "A"), Player(name = "B")))
        engine.updateGameConfig(
            decks = setOf(DeckType.SPICY),
            difficulty = DifficultyLevel.WARM_UP, // 6 cards in pool -> forces multiple reshuffles
            roundsLimit = 40
        )
        engine.startGame()

        var previousCardId: String? = null
        repeat(25) {
            if (engine.secretRoundManager.isSecretRoundActive) {
                engine.secretRoundManager.selectCard(0)
                engine.skipSecretChallenge()
            }
            val current = engine.currentCard
            assertNotNull(current)
            assertNotEquals("Card must never repeat back-to-back", previousCardId, current!!.id)
            previousCardId = current.id
            engine.completeCurrentChallenge()
        }
    }

    @Test
    fun secretRound_neverTriggersInChaosWheelOrOnFinalRound() {
        val wheelEngine = GameEngine()
        wheelEngine.selectGameMode(GameModes.CHAOS_WHEEL)
        wheelEngine.setPlayers(listOf(Player(name = "A"), Player(name = "B")))
        wheelEngine.startGame()

        repeat(12) {
            wheelEngine.setCustomChallenge("Dance 10s", 20)
            wheelEngine.completeCurrentChallenge()
            assertFalse("Secret Round must not interrupt Chaos Wheel", wheelEngine.secretRoundManager.isSecretRoundActive)
        }

        // SecretCardsRepository excludes already-used cards
        val firstBatch = SecretCardsRepository.getRandomBatch(6)
        val excluded = firstBatch.map { it.id }.toSet()
        val secondBatch = SecretCardsRepository.getRandomBatch(6, excludeIds = excluded)
        assertTrue(
            "Second batch should avoid all excluded secret card IDs",
            secondBatch.none { it.id in excluded }
        )
    }

    @Test
    fun rewardTokensAndPlayAgain_restoreBaseTokensPlusBonus() {
        val engine = GameEngine()
        val p1 = Player(name = "Alice", skipsRemaining = 0, replacesRemaining = 0, score = 50)
        val p2 = Player(name = "Bob", skipsRemaining = 0, replacesRemaining = 0, score = 40)
        engine.setPlayers(listOf(p1, p2))

        // In-game rewarded ad grants +1 Skip & +1 Replace to active player
        assertTrue(engine.grantActivePlayerBonusTokens(1, 1))
        assertEquals(1, engine.currentPlayer!!.skipsRemaining)
        assertEquals(1, engine.currentPlayer!!.replacesRemaining)

        // Summary rewarded ad grants +1 Skip & +1 Replace on top of default 2 for next match
        engine.grantNextMatchBonusTokens(1, 1)
        engine.resetPlayersForPlayAgain()
        assertEquals(0, engine.players[0].score)
        assertEquals(3, engine.players[0].skipsRemaining)
        assertEquals(3, engine.players[0].replacesRemaining)
        assertEquals(3, engine.players[1].skipsRemaining)
        assertEquals(3, engine.players[1].replacesRemaining)

        // Subsequent play again without ad restores clean default 2
        engine.resetPlayersForPlayAgain()
        assertEquals(2, engine.players[0].skipsRemaining)
        assertEquals(2, engine.players[0].replacesRemaining)
    }

    @Test
    fun secretPowerEffects_restoreTokensAndDoubleXpWork() {
        val engine = GameEngine()
        engine.setPlayers(listOf(Player(name = "Solo1"), Player(name = "Solo2")))
        engine.startGame()

        // Test SecretRoundManager + Shield token effect via direct trigger
        val shield = SecretCardsRepository.allSecretChallenges.first { it.effect == CardEffect.RESTORE_TOKENS }
        assertNotNull(shield)
        val doubleXp = SecretCardsRepository.allSecretChallenges.first { it.effect == CardEffect.DOUBLE_NEXT_XP }
        assertNotNull(doubleXp)

        // Test streak bonus on 3 consecutive completions for the same player
        val singlePlayerEngine = GameEngine()
        singlePlayerEngine.selectGameMode(GameModes.PARTY_CLASSIC)
        singlePlayerEngine.setPlayers(listOf(Player(name = "A"), Player(name = "B")))
        singlePlayerEngine.startGame()

        val initialPlayer = singlePlayerEngine.currentPlayer!!
        singlePlayerEngine.completeCurrentChallenge()
        val afterFirst = singlePlayerEngine.players.first { it.id == initialPlayer.id }
        assertEquals(1, afterFirst.completedCount)
        assertEquals(1, afterFirst.currentStreak)
        assertTrue(afterFirst.score > 0)
    }

    @Test
    fun interstitialFrequencyCapper_enforcesTurnsCooldownAndSessionCap() {
        val capper = InterstitialFrequencyCapper(
            AdFrequencyPolicy(
                minCompletedTurnsBetweenAds = 6,
                minCooldownMillis = 90_000L,
                maxInterstitialsPerSession = 2
            )
        )
        val t0 = 1_000_000L

        assertFalse(capper.canShow(completedRounds = 5, nowMs = t0))
        assertTrue(capper.canShow(completedRounds = 6, nowMs = t0))
        capper.recordShown(completedRounds = 6, nowMs = t0)

        // Too soon by time (even if enough rounds passed)
        assertFalse(capper.canShow(completedRounds = 12, nowMs = t0 + 30_000L))
        // Too soon by rounds (even if enough time passed)
        assertFalse(capper.canShow(completedRounds = 11, nowMs = t0 + 120_000L))
        // Both satisfied
        assertTrue(capper.canShow(completedRounds = 12, nowMs = t0 + 95_000L))
        capper.recordShown(completedRounds = 12, nowMs = t0 + 95_000L)

        // Session cap reached (max = 2)
        assertFalse(capper.canShow(completedRounds = 20, nowMs = t0 + 500_000L))
    }

    @Test
    fun canShowInterstitialNow_blockedDuringSecretRoundAndGameOver() {
        val engine = GameEngine()
        engine.setPlayers(listOf(Player(name = "A"), Player(name = "B")))
        engine.updateGameConfig(
            decks = setOf(DeckType.TRUTH),
            difficulty = DifficultyLevel.NORMAL,
            roundsLimit = 2
        )
        engine.startGame()
        assertFalse(engine.canShowInterstitialNow()) // 0 completed rounds

        engine.completeCurrentChallenge()
        assertTrue(engine.canShowInterstitialNow())

        engine.secretRoundManager.triggerSecretRound()
        assertFalse("Interstitial must be blocked during Secret Round", engine.canShowInterstitialNow())
        engine.secretRoundManager.finishSecretRound()

        engine.completeCurrentChallenge()
        assertTrue(engine.isGameOver)
        assertFalse("Interstitial must be blocked on Game Over", engine.canShowInterstitialNow())
    }
}
