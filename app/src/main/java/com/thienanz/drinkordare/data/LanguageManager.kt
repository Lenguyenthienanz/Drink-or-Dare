package com.thienanz.drinkordare.data

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val flagEmoji: String
) {
    VIETNAMESE("vi", "Tiếng Việt", "🇻🇳"),
    ENGLISH("en", "English", "🇬🇧");

    fun toLocale(): Locale = Locale.forLanguageTag(code)

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.find { it.code.equals(code, ignoreCase = true) } ?: VIETNAMESE
        }
    }
}

class LocalizedContextWrapper(
    base: Context,
    private val localizedResources: Resources
) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedResources
}

object LanguageManager {
    private const val PREFS_NAME = "drink_or_dare_prefs"
    private const val KEY_LANGUAGE = "selected_language"

    var currentLanguage by mutableStateOf(AppLanguage.VIETNAMESE)
        private set

    fun init(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedCode = prefs.getString(KEY_LANGUAGE, AppLanguage.VIETNAMESE.code) ?: AppLanguage.VIETNAMESE.code
        currentLanguage = AppLanguage.fromCode(savedCode)
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        currentLanguage = language
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun toggleLanguage(context: Context) {
        val next = if (currentLanguage == AppLanguage.VIETNAMESE) AppLanguage.ENGLISH else AppLanguage.VIETNAMESE
        setLanguage(context, next)
    }

    fun createLocalizedConfiguration(baseConfig: Configuration, language: AppLanguage): Configuration {
        val locale = language.toLocale()
        return Configuration(baseConfig).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }

    fun wrapContext(base: Context, language: AppLanguage): Context {
        val config = createLocalizedConfiguration(base.resources.configuration, language)
        val localizedContext = base.createConfigurationContext(config)
        return LocalizedContextWrapper(base, localizedContext.resources)
    }
}
