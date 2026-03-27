package com.example.weatherapp.ui.search

import android.content.Context

class SearchHistoryStorage(context: Context) {

    private val prefs = context.getSharedPreferences("weather_search_history", Context.MODE_PRIVATE)

    fun getHistory(): List<String> {
        val raw = prefs.getString("history", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("|").filter { it.isNotBlank() }
    }

    fun saveHistory(history: List<String>) {
        prefs.edit()
            .putString("history", history.joinToString("|"))
            .apply()
    }

    fun clearHistory() {
        prefs.edit()
            .remove("history")
            .apply()
    }
}