package com.example.habbittracker_03

import android.app.TimePickerDialog
import android.content.Intent // Import Intent for navigation
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

// NOTE: Ensure you have an Activity named 'ProfileActivity' defined in your project
// and registered in AndroidManifest.xml for this navigation to work.
class Notifications : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var itemMorningCheckIn: ConstraintLayout
    private lateinit var timeMorningCheckIn: TextView
    private lateinit var itemNightlyReview: ConstraintLayout
    private lateinit var timeNightlyReview: TextView
    private lateinit var itemLogMood: ConstraintLayout
    private lateinit var timeLogMood: TextView
    private lateinit var itemStreakSaver: ConstraintLayout
    private lateinit var statusStreakSaver: TextView

    // New Buttons
    private lateinit var btnSave: MaterialButton
    private lateinit var btnBack: MaterialButton

    // SimpleDateFormat for displaying and parsing time in 12-hour format
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        // 1. Initialize Toolbar
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        // Toolbar Back Arrow listener (keeps default back behavior)
        toolbar.setNavigationOnClickListener { onBackPressed() }

        // 2. Initialize UI elements (Notification Items)
        itemMorningCheckIn = findViewById(R.id.itemMorningCheckIn)
        timeMorningCheckIn = findViewById(R.id.timeMorningCheckIn)
        itemNightlyReview = findViewById(R.id.itemNightlyReview)
        timeNightlyReview = findViewById(R.id.timeNightlyReview)
        itemLogMood = findViewById(R.id.itemLogMood)
        timeLogMood = findViewById(R.id.timeLogMood)
        itemStreakSaver = findViewById(R.id.itemStreakSaver)
        statusStreakSaver = findViewById(R.id.statusStreakSaver)

        // 3. Initialize New Bottom Buttons
        btnSave = findViewById(R.id.btnSave)
        btnBack = findViewById(R.id.btnBack)

        // 4. Load initial notification times/statuses
        loadNotificationSettings()

        // 5. Set click listeners for adjustable times
        itemMorningCheckIn.setOnClickListener {
            showTimePicker(timeMorningCheckIn) { hour, minute ->
                updateTime(timeMorningCheckIn, hour, minute, "morning_check_in_time")
            }
        }

        itemNightlyReview.setOnClickListener {
            showTimePicker(timeNightlyReview) { hour, minute ->
                updateTime(timeNightlyReview, hour, minute, "nightly_review_time")
            }
        }

        itemLogMood.setOnClickListener {
            showTimePicker(timeLogMood) { hour, minute ->
                updateTime(timeLogMood, hour, minute, "log_mood_time")
            }
        }

        // 6. Set click listener for status toggle
        itemStreakSaver.setOnClickListener {
            toggleStreakSaverStatus()
        }

        // 7. Set click listeners for bottom buttons
        btnSave.setOnClickListener {
            Toast.makeText(this, "Settings saved successfully!", Toast.LENGTH_SHORT).show()
            finish() // Close the current activity
        }

        // =========================================================
        // IMPLEMENTATION CHANGE: Navigate to ProfileActivity
        // =========================================================
        btnBack.setOnClickListener {
            val intent = Intent(this, profile::class.java)
            startActivity(intent)
            finish() // Optional: Close the NotificationsActivity
        }
    }

    /**
     * Helper to show the TimePickerDialog and return the selected time.
     */
    private fun showTimePicker(textView: TextView, onTimeSet: (hourOfDay: Int, minute: Int) -> Unit) {
        val currentTime = textView.text.toString()
        val calendar = Calendar.getInstance()

        // Attempt to parse the current time to initialize the picker
        try {
            calendar.time = timeFormat.parse(currentTime) ?: calendar.time
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(this, { _, selectedHour, selectedMinute ->
            onTimeSet(selectedHour, selectedMinute)
        }, hour, minute, false) // 'false' ensures 12-hour AM/PM format

        timePickerDialog.show()
    }

    /**
     * Helper to update the TextView and save the new time.
     */
    private fun updateTime(textView: TextView, hour: Int, minute: Int, prefKey: String) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }
        val newTime = timeFormat.format(calendar.time)
        textView.text = newTime
        saveNotificationSetting(prefKey, newTime)
        Toast.makeText(this, "$prefKey updated to $newTime", Toast.LENGTH_SHORT).show()
    }

    /**
     * Toggles the status of the Streak Saver setting.
     */
    private fun toggleStreakSaverStatus() {
        val currentStatus = statusStreakSaver.text.toString()
        val newStatus = if (currentStatus == "On") "Off" else "On"
        statusStreakSaver.text = newStatus
        saveNotificationSetting("streak_saver_status", newStatus)
        Toast.makeText(this, "Streak saver set to $newStatus", Toast.LENGTH_SHORT).show()
    }

    // --- SharedPreferences for storing settings ---
    private fun getPreferences() = getSharedPreferences("NotificationSettings", MODE_PRIVATE)

    private fun loadNotificationSettings() {
        val prefs = getPreferences()
        // Load stored values, or use defaults from the XML if none is found
        timeMorningCheckIn.text = prefs.getString("morning_check_in_time", "08:00 AM")
        timeNightlyReview.text = prefs.getString("nightly_review_time", "08:10 PM")
        timeLogMood.text = prefs.getString("log_mood_time", "03:30 PM")
        statusStreakSaver.text = prefs.getString("streak_saver_status", "On")
    }

    private fun saveNotificationSetting(key: String, value: String?) {
        getPreferences().edit().putString(key, value).apply()
    }
}