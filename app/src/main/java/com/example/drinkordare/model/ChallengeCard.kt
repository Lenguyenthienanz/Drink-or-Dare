package com.example.drinkordare.model

data class ChallengeCard(
    val id: String,
    val content: String,
    val deckType: DeckType,
    val difficulty: DifficultyLevel,
    val points: Int = 10
)