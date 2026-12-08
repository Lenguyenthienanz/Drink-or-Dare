package com.thienanz.drinkordare.data

import android.content.Context
import com.thienanz.drinkordare.model.Player

object PlayerStorage {
    private const val PREFS_NAME = "drink_or_dare_prefs"
    private const val KEY_SAVED_PLAYER_NAMES = "saved_player_names_v1"
    private const val SEPARATOR = "\u001F"

    fun loadSavedPlayers(context: Context): List<Player> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_SAVED_PLAYER_NAMES, null) ?: return emptyList()
        return raw.split(SEPARATOR)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .take(12)
            .map { Player(name = it) }
    }

    fun savePlayerNames(context: Context, players: List<Player>) {
        val names = players.map { it.name.trim() }.filter { it.isNotEmpty() }.take(12)
        if (names.isEmpty()) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_SAVED_PLAYER_NAMES, names.joinToString(SEPARATOR)).apply()
    }
}
