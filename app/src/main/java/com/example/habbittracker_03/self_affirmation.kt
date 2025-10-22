package com.example.habbittracker_03

import android.content.Intent // 1. Import Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton

class self_affirmation : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_self_affirmation)

        val btnBack: FloatingActionButton = findViewById(R.id.btnBack)

        // Set the click listener to navigate to the Home Page
        btnBack.setOnClickListener {
            // Create an Intent to start the HomeNewActivity
            val intent = Intent(this, process::class.java)

            // Add flags to clear all activities above the Home activity in the stack.
            // FLAG_ACTIVITY_CLEAR_TOP: If the activity being launched is already running,
            // all activities on top of it will be closed.
            // FLAG_ACTIVITY_SINGLE_TOP: The activity won't be launched if it's already at the top.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)

            startActivity(intent)

            // Optional: Call finish() to ensure this affirmation activity is closed immediately
            finish()
        }

        // Apply edge-to-edge insets for system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.background_view)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            // Set padding (or handle insets)
            v.setPadding(systemBars.left, 0, systemBars.right, 0)

            // Note: If you have a dimens.xml file with fab_top_margin_initial,
            // re-implement the margin adjustment here if needed for clean edge-to-edge design.

            insets
        }
    }
}