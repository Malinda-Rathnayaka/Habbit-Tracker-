package com.example.habbittracker_03

import android.os.Bundle
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.button.MaterialButton

class profile_settings : AppCompatActivity() {

    private lateinit var settingsManager: SettingsManager

    // UI elements
    private lateinit var radioAppearance: RadioGroup
    private lateinit var radioLight: RadioButton
    private lateinit var radioDark: RadioButton
    private lateinit var radioSystem: RadioButton
    private lateinit var btnBack: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must apply the stored theme BEFORE calling setContentView
        settingsManager = SettingsManager(this)
        AppCompatDelegate.setDefaultNightMode(settingsManager.getAppearanceMode())

        super.onCreate(savedInstanceState)
        // Ensure you use the correct name for your XML layout file
        setContentView(R.layout.activity_profile_settings)

        // 1. Initialize Appearance Views
        radioAppearance = findViewById(R.id.radioAppearance)
        radioLight = findViewById(R.id.radioLight)
        radioDark = findViewById(R.id.radioDark)
        radioSystem = findViewById(R.id.radioSystem)
        btnBack = findViewById(R.id.btnBack)

        // 🚨 IMPORTANT: The other RadioGroups (TextSize, Language) and the Switch (DataSaving)
        // are omitted here for brevity but should be initialized if needed.

        // 2. Set initial state of Appearance Radio Buttons
        setInitialAppearanceState()

        // 3. Set RadioGroup Change Listener
        radioAppearance.setOnCheckedChangeListener { group, checkedId ->
            handleAppearanceChange(checkedId)
        }

        // 4. Set Back Button Listener
        btnBack.setOnClickListener {
            onBackPressed()
        }
    }

    /**
     * Determines which radio button should be checked based on the stored preference.
     */
    private fun setInitialAppearanceState() {
        when (settingsManager.getAppearanceMode()) {
            AppCompatDelegate.MODE_NIGHT_NO -> radioLight.isChecked = true
            AppCompatDelegate.MODE_NIGHT_YES -> radioDark.isChecked = true
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM -> radioSystem.isChecked = true
            else -> radioSystem.isChecked = true
        }
    }

    /**
     * Saves the new theme preference and applies it immediately.
     */
    private fun handleAppearanceChange(checkedId: Int) {
        val newMode = when (checkedId) {
            R.id.radioLight -> AppCompatDelegate.MODE_NIGHT_NO
            R.id.radioDark -> AppCompatDelegate.MODE_NIGHT_YES
            R.id.radioSystem -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }

        // Save the new mode
        settingsManager.saveAppearanceMode(newMode)

        // Apply the new mode immediately to change the theme
        AppCompatDelegate.setDefaultNightMode(newMode)

        // Note: The Activity will automatically refresh/recreate to apply the new theme.
        // If the change doesn't apply instantly, you might need to call recreate() here,
        // but typically setDefaultNightMode is sufficient when a theme change occurs.
    }
}