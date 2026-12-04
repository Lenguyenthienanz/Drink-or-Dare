package com.example.drinkordare.model

import androidx.compose.ui.graphics.Color
import com.example.drinkordare.data.AppLanguage
import com.example.drinkordare.ui.theme.DeckAmber
import com.example.drinkordare.ui.theme.DeckBlue
import com.example.drinkordare.ui.theme.DeckCoral
import com.example.drinkordare.ui.theme.DeckGreen
import com.example.drinkordare.ui.theme.DeckViolet

enum class DeckType(
    val displayNameVi: String,
    val displayNameEn: String,
    val subtitleVi: String,
    val subtitleEn: String,
    val badgeSymbol: String,
    val accentColor: Color
) {
    TRUTH(
        displayNameVi = "Truth",
        displayNameEn = "Truth",
        subtitleVi = "Thật lòng",
        subtitleEn = "Honest Truths",
        badgeSymbol = "💬",
        accentColor = DeckGreen
    ),
    DARE(
        displayNameVi = "Dare",
        displayNameEn = "Dare",
        subtitleVi = "Thử thách",
        subtitleEn = "Wild Dares",
        badgeSymbol = "⚡",
        accentColor = DeckAmber
    ),
    SPICY(
        displayNameVi = "Spicy",
        displayNameEn = "Spicy",
        subtitleVi = "Táo bạo",
        subtitleEn = "Spicy Couples",
        badgeSymbol = "🌶️",
        accentColor = DeckCoral
    ),
    CHAOS(
        displayNameVi = "Chaos",
        displayNameEn = "Chaos",
        subtitleVi = "Hỗn loạn",
        subtitleEn = "Chaos Mode",
        badgeSymbol = "🎲",
        accentColor = DeckBlue
    ),
    MYSTERY(
        displayNameVi = "Mystery",
        displayNameEn = "Mystery",
        subtitleVi = "Bí ẩn",
        subtitleEn = "Mystery Deck",
        badgeSymbol = "🔮",
        accentColor = DeckViolet
    );

    val displayName: String get() = displayNameEn
    val subtitle: String get() = subtitleVi

    fun getDisplayName(language: AppLanguage): String {
        return if (language == AppLanguage.ENGLISH) displayNameEn else displayNameVi
    }

    fun getSubtitle(language: AppLanguage): String {
        return if (language == AppLanguage.ENGLISH) subtitleEn else subtitleVi
    }
}

enum class DifficultyLevel(
    val displayNameVi: String,
    val displayNameEn: String,
    val levelOrder: Int
) {
    WARM_UP("Khởi động", "Warm Up", 1),
    NORMAL("Bình thường", "Normal", 2),
    HARD("Thách thức", "Hard", 3),
    FINAL_BOSS("Trùm cuối", "Final Boss", 4);

    val displayName: String get() = displayNameEn

    fun getDisplayName(language: AppLanguage): String {
        return if (language == AppLanguage.ENGLISH) displayNameEn else displayNameVi
    }
}
