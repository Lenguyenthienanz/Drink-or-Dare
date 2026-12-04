package com.example.drinkordare.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val flagEmoji: String
) {
    VIETNAMESE("vi", "Tiếng Việt", "🇻🇳"),
    ENGLISH("en", "English", "🇬🇧");

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.find { it.code.equals(code, ignoreCase = true) } ?: VIETNAMESE
        }
    }
}

object LanguageManager {
    private const val PREFS_NAME = "drink_or_dare_prefs"
    private const val KEY_LANGUAGE = "selected_language"

    var currentLanguage by mutableStateOf(AppLanguage.VIETNAMESE)
        private set

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedCode = prefs.getString(KEY_LANGUAGE, AppLanguage.VIETNAMESE.code) ?: AppLanguage.VIETNAMESE.code
        currentLanguage = AppLanguage.fromCode(savedCode)
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        currentLanguage = language
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun toggleLanguage(context: Context) {
        val next = if (currentLanguage == AppLanguage.VIETNAMESE) AppLanguage.ENGLISH else AppLanguage.VIETNAMESE
        setLanguage(context, next)
    }
}
