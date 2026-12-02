package com.example.drinkordare.model

import androidx.compose.ui.graphics.Color
import com.example.drinkordare.ui.theme.DeckAmber
import com.example.drinkordare.ui.theme.DeckBlue
import com.example.drinkordare.ui.theme.DeckCoral
import com.example.drinkordare.ui.theme.DeckGreen
import com.example.drinkordare.ui.theme.DeckViolet

enum class DeckType(
    val displayName: String,
    val subtitle: String,
    val badgeSymbol: String,
    val accentColor: Color
) {
    TRUTH(
        displayName = "Truth",
        subtitle = "Thật lòng",
        badgeSymbol = "💬",
        accentColor = DeckGreen
    ),
    DARE(
        displayName = "Dare",
        subtitle = "Thử thách",
        badgeSymbol = "⚡",
        accentColor = DeckAmber
    ),
    SPICY(
        displayName = "Spicy",
        subtitle = "Táo bạo",
        badgeSymbol = "🌶️",
        accentColor = DeckCoral
    ),
    CHAOS(
        displayName = "Chaos",
        subtitle = "Hỗn loạn",
        badgeSymbol = "🎲",
        accentColor = DeckBlue
    ),
    MYSTERY(
        displayName = "Mystery",
        subtitle = "Bí ẩn",
        badgeSymbol = "🔮",
        accentColor = DeckViolet
    )
}

enum class DifficultyLevel(
    val displayName: String,
    val levelOrder: Int
) {
    WARM_UP("Warm Up", 1),
    NORMAL("Normal", 2),
    HARD("Hard", 3),
    FINAL_BOSS("Final Boss", 4)
}