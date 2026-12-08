package com.thienanz.drinkordare.analytics

import android.content.Context
import android.util.Log

/**
 * Lightweight, privacy-first analytics tracker (collects zero PII).
 * Ready to connect FirebaseAnalytics via [setSink] once google-services.json is configured.
 */
interface AnalyticsSink {
    fun logEvent(name: String, params: Map<String, Any>)
}

object AnalyticsTracker {
    private const val TAG = "DrinkOrDareAnalytics"
    private const val PREFS_NAME = "drink_or_dare_analytics_prefs"
    private const val KEY_FIRST_OPEN_LOGGED = "first_open_logged"
    private const val KEY_TOTAL_SESSIONS = "total_sessions"

    private var sink: AnalyticsSink? = null
    private var sessionStartTimeMs: Long = 0L

    fun setSink(customSink: AnalyticsSink?) {
        sink = customSink
    }

    fun initAndTrackAppStart(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_FIRST_OPEN_LOGGED, false)) {
            prefs.edit().putBoolean(KEY_FIRST_OPEN_LOGGED, true).apply()
            log("first_open")
        }
        val sessions = prefs.getInt(KEY_TOTAL_SESSIONS, 0) + 1
        prefs.edit().putInt(KEY_TOTAL_SESSIONS, sessions).apply()
        sessionStartTimeMs = System.currentTimeMillis()
        log("session_start", mapOf("session_number" to sessions))
    }

    fun trackSessionEnd() {
        if (sessionStartTimeMs <= 0L) return
        val durationSec = ((System.currentTimeMillis() - sessionStartTimeMs) / 1000L).coerceAtLeast(0L)
        log("session_end", mapOf("duration_sec" to durationSec))
        sessionStartTimeMs = 0L
    }

    fun trackGameModeSelected(modeId: String) {
        log("game_mode_selected", mapOf("mode_id" to modeId))
    }

    fun trackGameStart(modeId: String, playerCount: Int, totalRounds: Int, timeAttack: Boolean) {
        log(
            "game_start",
            mapOf(
                "mode_id" to modeId,
                "player_count" to playerCount,
                "total_rounds" to totalRounds,
                "time_attack" to timeAttack
            )
        )
    }

    fun trackChallengeCompleted(modeId: String, deckType: String, roundNumber: Int, earnedPoints: Int) {
        log(
            "challenge_completed",
            mapOf(
                "mode_id" to modeId,
                "deck_type" to deckType,
                "round_number" to roundNumber,
                "earned_points" to earnedPoints
            )
        )
    }

    fun trackSecretRoundTriggered(roundNumber: Int) {
        log("secret_round_triggered", mapOf("round_number" to roundNumber))
    }

    fun trackDeathWheelUsed(playerCount: Int, roundNumber: Int) {
        log("death_wheel_used", mapOf("player_count" to playerCount, "round_number" to roundNumber))
    }

    fun trackRewardedAdAvailable(placement: String) {
        log("rewarded_ad_available", mapOf("placement" to placement))
    }

    fun trackRewardedAdStarted(placement: String) {
        log("rewarded_ad_started", mapOf("placement" to placement))
    }

    fun trackRewardedAdCompleted(placement: String) {
        log("rewarded_ad_completed", mapOf("placement" to placement))
    }

    fun trackInterstitialAdShown(completedRounds: Int, sessionCount: Int) {
        log(
            "interstitial_ad_shown",
            mapOf(
                "completed_rounds" to completedRounds,
                "session_impressions" to sessionCount
            )
        )
    }

    private fun log(name: String, params: Map<String, Any> = emptyMap()) {
        try {
            sink?.logEvent(name, params)
            Log.d(TAG, "event=$name params=$params")
        } catch (e: Exception) {
            Log.w(TAG, "Analytics logging failed for $name", e)
        }
    }
}
