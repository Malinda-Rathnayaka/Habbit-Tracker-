package com.example.habbittracker_03

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

class SettingsManager(context: Context) {
    private val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)

    // Key for storing the appearance mode
    private val KEY_APPEARANCE_MODE = "appearance_mode"

    // Default to following the system's setting
    private val DEFAULT_MODE = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM

    /**
     * Retrieves the stored night mode integer value.
     */
    fun getAppearanceMode(): Int {
        return prefs.getInt(KEY_APPEARANCE_MODE, DEFAULT_MODE)
    }

    /**
     * Saves the night mode integer value.
     */
    fun saveAppearanceMode(mode: Int) {
        prefs.edit().putInt(KEY_APPEARANCE_MODE, mode).apply()
    }
}