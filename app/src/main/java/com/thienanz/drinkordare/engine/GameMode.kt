package com.thienanz.drinkordare.engine

import androidx.compose.ui.graphics.Color
import com.thienanz.drinkordare.data.AppLanguage
import com.thienanz.drinkordare.model.ChallengeCard
import com.thienanz.drinkordare.model.DeckType
import com.thienanz.drinkordare.model.DifficultyLevel

interface GameMode {
    val id: String
    val badgeSymbol: String
    val themeColor: Color
    val minPlayers: Int
    val maxPlayers: Int
    val defaultTimeLimitSeconds: Int?
    val defaultDecks: Set<DeckType>

    fun getTitle(language: AppLanguage): String
    fun getSubtitle(language: AppLanguage): String
    fun getDescription(language: AppLanguage): String

    fun filterCards(
        allCards: List<ChallengeCard>,
        selectedDecks: Set<DeckType>,
        maxDifficulty: DifficultyLevel
    ): List<ChallengeCard>

    fun calculatePoints(card: ChallengeCard, isTimeAttack: Boolean): Int {
        return card.points
    }
}
