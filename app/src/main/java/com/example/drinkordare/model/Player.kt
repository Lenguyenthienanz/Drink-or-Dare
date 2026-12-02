package com.example.drinkordare.model

import java.util.UUID

data class Player(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val score: Int = 0,
    val skipsRemaining: Int = 2,
    val replacesRemaining: Int = 2
)