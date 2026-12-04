package com.example.drinkordare.model

import com.example.drinkordare.data.AppLanguage

enum class SecretChallengeType(
    val titleVi: String,
    val titleEn: String,
    val badgeSymbol: String
) {
    PERSONAL("Thử thách Cá nhân", "Personal Challenge", "👤"),
    COUPLE("Thử thách Cặp đôi", "Couple Challenge", "👩‍❤️‍👨"),
    GROUP("Thử thách Nhóm", "Group Challenge", "👥"),
    LUCKY("Thẻ May Mắn", "Lucky Card", "🍀"),
    DOUBLE_TROUBLE("Thử thách Nhân đôi", "Double Trouble", "⚡"),
    REVERSE("Thẻ Đảo Ngược", "Reverse Card", "🔄"),
    MYSTERY_PUNISHMENT("Hình phạt Bí ẩn", "Mystery Punishment", "💀");

    fun getTitle(language: AppLanguage): String {
        return if (language == AppLanguage.ENGLISH) titleEn else titleVi
    }
}

data class SecretChallenge(
    val id: String,
    val type: SecretChallengeType,
    val textVi: String,
    val textEn: String,
    val points: Int = 20
) {
    fun getText(language: AppLanguage): String {
        return if (language == AppLanguage.ENGLISH) textEn else textVi
    }
}
