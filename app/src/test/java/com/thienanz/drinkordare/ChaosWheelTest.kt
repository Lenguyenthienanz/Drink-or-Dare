package com.thienanz.drinkordare

import com.thienanz.drinkordare.data.AppLanguage
import com.thienanz.drinkordare.data.DefaultCardsRepository
import com.thienanz.drinkordare.engine.GameEngine
import com.thienanz.drinkordare.engine.GameModes
import com.thienanz.drinkordare.model.DeckType
import com.thienanz.drinkordare.model.DifficultyLevel
import com.thienanz.drinkordare.model.Player
import com.thienanz.drinkordare.ui.components.computeTargetWheelRotation
import com.thienanz.drinkordare.ui.components.normalizeWheelAngle
import com.thienanz.drinkordare.ui.components.sliceIndexAtNeedle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChaosWheelTest {

    @Test
    fun wheelRotation_alwaysLandsOnTargetSlice() {
        val startingAngles = listOf(0f, 47.5f, 180f, 359.9f, 1245f, -35f)
        val offsets = listOf(-0.30f, -0.15f, 0f, 0.15f, 0.30f)

        for (sliceCount in 2..12) {
            for (targetIndex in 0 until sliceCount) {
                for (startAngle in startingAngles) {
                    for (offset in offsets) {
                        val finalRotation = computeTargetWheelRotation(
                            currentRotation = startAngle,
                            targetSliceIndex = targetIndex,
                            sliceCount = sliceCount,
                            extraFullTurns = 5,
                            sliceOffsetFraction = offset
                        )

                        assertTrue(
                            "Wheel should spin forward at least 5 full turns",
                            finalRotation >= startAngle + 5f * 360f - 0.001f
                        )
                        val landedSlice = sliceIndexAtNeedle(finalRotation, sliceCount)
                        assertEquals(
                            "Expected sliceCount=$sliceCount target=$targetIndex start=$startAngle offset=$offset",
                            targetIndex,
                            landedSlice
                        )
                    }
                }
            }
        }
    }

    @Test
    fun normalizeWheelAngle_returnsAngleInZeroTo360() {
        assertEquals(0f, normalizeWheelAngle(0f), 0.001f)
        assertEquals(0f, normalizeWheelAngle(360f), 0.001f)
        assertEquals(315f, normalizeWheelAngle(-45f), 0.001f)
        assertEquals(90f, normalizeWheelAngle(810f), 0.001f)
    }

    @Test
    fun chaosWheelMode_filterCardsRespectsSelectedDecksAndDifficulty() {
        val filtered = GameModes.CHAOS_WHEEL.filterCards(
            allCards = DefaultCardsRepository.allCards,
            selectedDecks = setOf(DeckType.CHAOS),
            maxDifficulty = DifficultyLevel.NORMAL
        )

        assertTrue(filtered.isNotEmpty())
        assertTrue(filtered.all { it.deckType == DeckType.CHAOS })
        assertTrue(filtered.all { it.difficulty.levelOrder <= DifficultyLevel.NORMAL.levelOrder })
    }

    @Test
    fun gameEngine_chaosWheelCustomChallengeFlowUpdatesPlayerScoreAndTokens() {
        val engine = GameEngine()
        val alice = Player(name = "Alice")
        val bob = Player(name = "Bob")

        engine.selectGameMode(GameModes.CHAOS_WHEEL)
        engine.setPlayers(listOf(alice, bob))
        engine.startGame()

        assertEquals(1, engine.roundCount)
        assertNull(engine.currentCard)

        engine.setCustomChallenge("Do 15 pushups!", points = 30)
        assertNotNull(engine.currentCard)
        assertEquals("Do 15 pushups!", engine.currentCard?.getText(AppLanguage.ENGLISH))
        assertEquals(30, engine.currentCard?.points)

        engine.selectPlayer(bob)
        assertEquals(bob.id, engine.currentPlayer?.id)

        engine.completeCurrentChallenge()

        val updatedBob = engine.players.first { it.id == bob.id }
        assertEquals(30, updatedBob.score)
        assertEquals(2, engine.roundCount)
        assertNull(engine.currentCard)

        val suggestion = engine.drawSuggestionText(AppLanguage.VIETNAMESE)
        assertTrue(suggestion.isNotBlank())

        engine.setCustomChallenge(suggestion, points = 20)
        engine.selectPlayer(alice)
        assertTrue(engine.skipCurrentChallenge())
        assertEquals(1, engine.players.first { it.id == alice.id }.skipsRemaining)
        assertEquals(3, engine.roundCount)
        assertNull(engine.currentCard)
    }
}
