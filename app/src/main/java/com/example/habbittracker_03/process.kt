package com.example.habbittracker_03

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import android.widget.ImageView
import android.net.Uri
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.bottomnavigation.BottomNavigationView
// NOTE: Make sure your PremiumPromptDialog.kt file exists and is in the correct package
// import com.example.habbittracker_03.PremiumPromptDialog // Assuming the file is named PremiumPromptDialog.kt

class process : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private lateinit var btnPause: FloatingActionButton
    private lateinit var workoutImageView: ImageView

    // Define the destination activities (Assuming they exist)
    private val HOME_ACTIVITY = HomeNewActivity::class.java
    private val PROGRESS_ACTIVITY = process::class.java
    private val PROFILE_ACTIVITY = profile::class.java
    private val SELF_AFFIRMATION_ACTIVITY = self_affirmation::class.java

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_process)

        // Find views
        val mainLayout = findViewById<View>(R.id.main)
        val selfCard = findViewById<LinearLayout>(R.id.selfCard)
        val feelCard = findViewById<LinearLayout>(R.id.feelCard)
        val anxietyCard = findViewById<LinearLayout>(R.id.cardAnxietyRelease)
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        btnPause = findViewById(R.id.btnPause)
        btnPause.visibility = View.GONE

        // Initialize the ImageView for workout
        workoutImageView = findViewById(R.id.workoutId)

        // Handle edge-to-edge insets
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Ensure the current item in the bottom navigation is set to 'Progress'
        bottomNavigation.selectedItemId = R.id.nav_progress

        // ===============================================
        // BOTTOM NAVIGATION ITEM SELECTION LISTENER
        // ===============================================
        bottomNavigation.setOnItemSelectedListener { item ->
            var destinationActivity: Class<*>? = null

            when (item.itemId) {
                R.id.nav_home -> destinationActivity = HOME_ACTIVITY
                R.id.nav_progress -> destinationActivity = null
                R.id.nav_profile -> destinationActivity = PROFILE_ACTIVITY
            }

            if (destinationActivity != null) {
                mediaPlayer?.release()
                mediaPlayer = null

                val intent = Intent(this, destinationActivity).apply {
                    addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                }
                startActivity(intent)
            }
            true
        }
        // ===============================================


        // 1. Click Listener for FEEL CARD to show Premium Dialog 💳 (🌟 IMPLEMENTED)
        feelCard.setOnClickListener {
            // This assumes you have a Fragment class named PremiumPromptDialog
            // which extends DialogFragment or similar.
            PremiumPromptDialog().show(supportFragmentManager, "PremiumPrompt")
        }

        // 2. Click Listener for selfCard to navigate to self_affirmation
        selfCard.setOnClickListener {
            mediaPlayer?.release()
            mediaPlayer = null

            val intent = Intent(this, SELF_AFFIRMATION_ACTIVITY).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
            finish()
        }

        // 3. Click listener for Anxiety Release card (Media playback)
        anxietyCard.setOnClickListener {
            if (mediaPlayer == null || mediaPlayer?.isPlaying == false) {
                playMeditationClip()
            }
        }

        // Workout ImageView Click Listener to launch YouTube with failure/success toast
        workoutImageView.setOnClickListener {
            val youtubeUrl = "http://www.youtube.com/watch?v=W2Bm9dfQjbk"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl))

            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                Toast.makeText(this, "No application available to open the link", Toast.LENGTH_LONG).show()
            }
        }

        // Click listener for pause button
        btnPause.setOnClickListener {
            pauseMeditationClip()
        }
    }

    private fun playMeditationClip() {
        if (mediaPlayer != null) {
            mediaPlayer?.release()
        }
        // NOTE: R.raw.relax_sound must exist
        mediaPlayer = MediaPlayer.create(this, R.raw.relax_sound)
        mediaPlayer?.start()
        btnPause.visibility = View.VISIBLE
        btnPause.setImageResource(android.R.drawable.ic_media_pause)

        mediaPlayer?.setOnCompletionListener {
            btnPause.visibility = View.GONE
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    private fun pauseMeditationClip() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                btnPause.setImageResource(android.R.drawable.ic_media_play)
            } else {
                it.start()
                btnPause.setImageResource(android.R.drawable.ic_media_pause)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}