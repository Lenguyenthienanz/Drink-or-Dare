package com.example.drinkordare.model

import com.example.drinkordare.data.AppLanguage

data class ChallengeCard(
    val id: String,
    val textVi: String,
    val textEn: String,
    val deckType: DeckType,
    val difficulty: DifficultyLevel,
    val points: Int = 10
) {
    fun getText(language: AppLanguage): String {
        return if (language == AppLanguage.ENGLISH) textEn else textVi
    }

    // Secondary constructor for compatibility if content is passed
    constructor(
        id: String,
        content: String,
        deckType: DeckType,
        difficulty: DifficultyLevel,
        points: Int = 10
    ) : this(
        id = id,
        textVi = content,
        textEn = content,
        deckType = deckType,
        difficulty = difficulty,
        points = points
    )
}
