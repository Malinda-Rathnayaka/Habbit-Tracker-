package com.example.habbittracker_03

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CalendarView
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.time.LocalDate

import com.example.habbittracker_03.feeling_page

class feeling_history : AppCompatActivity() {

    private lateinit var prefsHelper: SharedPreferencesHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var allMoods: MutableList<Mood>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feeling_history)

        // Initialize components
        prefsHelper = SharedPreferencesHelper(this)
        recyclerView = findViewById(R.id.moodsRecyclerView)
        val calendarView: CalendarView = findViewById(R.id.calendarView)
        val backButton: ImageButton = findViewById(R.id.backButton)
        val viewAllButton: Button = findViewById(R.id.viewAllButton)
        val moodChartButton: Button = findViewById(R.id.moodChartButton)
        // 🚨 NEW: Initialize the bottom back button
        val bottomBackButton: Button = findViewById(R.id.bottomBackButton)

        // 1. Load all moods on startup
        allMoods = prefsHelper.getMoods().sortedByDescending { it.date }.toMutableList()

        // Set up the RecyclerView to show ALL moods by default
        recyclerView.layoutManager = LinearLayoutManager(this)
        displayMoods(allMoods)

        // 2. Top Back Button logic
        backButton.setOnClickListener {
            val intent = Intent(this, feeling_page::class.java)
            startActivity(intent)
            finish()
        }

        // 🚨 NEW: Bottom Back Button logic
        bottomBackButton.setOnClickListener {
            val intent = Intent(this, feeling_page::class.java)
            startActivity(intent)
            finish()
        }

        // 3. View All Moods Button logic
        viewAllButton.setOnClickListener {
            displayMoods(allMoods)
            Toast.makeText(this, "Showing all mood history.", Toast.LENGTH_SHORT).show()
        }

        // 4. Mood Chart Button logic
        moodChartButton.setOnClickListener {
            val intent = Intent(this, MoodChartActivity::class.java)
            startActivity(intent)
        }

        // 4. Calendar View Filtering Logic
        calendarView.setOnDateChangeListener { view, year, month, dayOfMonth ->
            val selectedDate = LocalDate.of(year, month + 1, dayOfMonth)

            val filteredMoods = allMoods.filter { it.date == selectedDate }

            displayMoods(filteredMoods)
        }
    }

    /**
     * Helper function to update the RecyclerView's data set.
     */
    private fun displayMoods(moodList: List<Mood>) {
        recyclerView.adapter = MoodAdapter(moodList) { moodToDelete ->
            deleteMood(moodToDelete)
        }
    }

    /**
     * Deletes a mood from the list and updates the display.
     */
    private fun deleteMood(moodToDelete: Mood) {
        // Remove from the allMoods list
        allMoods.removeAll { it.timestamp == moodToDelete.timestamp }
        
        // Save the updated list to SharedPreferences
        prefsHelper.saveMoods(allMoods)
        
        // Update the display
        displayMoods(allMoods)
        
        // Show confirmation message
        Toast.makeText(this, "Mood deleted successfully", Toast.LENGTH_SHORT).show()
    }
}