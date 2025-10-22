package com.example.habbittracker_03

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton // Import MaterialButton

class profile : AppCompatActivity() {

    // Assume your main home or previous screen is HomeNewActivity or similar
    // private val HOME_ACTIVITY = HomeNewActivity::class.java

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        // Find the interactive elements
        val btnLogout: MaterialButton = findViewById(R.id.btnLogout)
        val btnBack: MaterialButton = findViewById(R.id.btnBack)
        val btnMyProfile: MaterialButton = findViewById(R.id.btnMyProfile)
        val btnSettings: MaterialButton = findViewById(R.id.btnSettings)
        val btnNotification: MaterialButton = findViewById(R.id.btnNotification)
        val btnAnalyze: MaterialButton = findViewById(R.id.btnAnalyze)

        // ===============================================
        // Button Click Listeners
        // ===============================================

        // Back Button: Navigates to the previous screen (standard back behavior)
        btnBack.setOnClickListener {
            // Option 1: Standard back behavior
            onBackPressedDispatcher.onBackPressed()

             //Option 2: Navigate to a specific Home activity (uncomment and replace XXXXX with your actual Home class)
             val intent = Intent(this, HomeNewActivity::class.java)
             intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
             startActivity(intent)
             finish()
        }

        // Logout Button: Clears user data and typically navigates to a Login screen
        btnLogout.setOnClickListener {
            Toast.makeText(this, "Logging out... (Replace with actual logout logic)", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, login_page::class.java)

            // 2. Start the new Activity
            startActivity(intent)

        }

        // Other Profile Options (Placeholder functionality)
        btnMyProfile.setOnClickListener {
            // 1. Create an Intent to open the target Activity (SettingsActivity.kt)
            val intent = Intent(this, Profile_cus::class.java)

            // 2. Start the new Activity
            startActivity(intent)

            // Optional: Add a simple Toast for immediate feedback (you can remove this)
            Toast.makeText(this, "Navigating to Profile...", Toast.LENGTH_SHORT).show()
        }

        btnSettings.setOnClickListener {
            // 1. Create an Intent to open the target Activity (SettingsActivity.kt)
            val intent = Intent(this, profile_settings::class.java)

            // 2. Start the new Activity
            startActivity(intent)

            // Optional: Add a simple Toast for immediate feedback (you can remove this)
            Toast.makeText(this, "Navigating to Settings...", Toast.LENGTH_SHORT).show()
        }

        btnNotification.setOnClickListener {
            val intent = Intent(this, Notifications::class.java)

            // 2. Start the new Activity
            startActivity(intent)
            Toast.makeText(this, "Opening Notification settings...", Toast.LENGTH_SHORT).show()
        }

        btnAnalyze.setOnClickListener {
            val intent = Intent(this, TaskAnalysisActivity::class.java)
            startActivity(intent)
        }


        // ===============================================
        // Edge-to-Edge Insets Handling
        // ===============================================
        // The main content is inside a ScrollView, so handling insets on the root FrameLayout is best.
        // Assuming the FrameLayout's root ID is 'main' for edge-to-edge compatibility.
        val root = findViewById<View>(R.id.main)
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }
    }
}