// src/main/java/com/example/habbittracker_03/AddEditTaskActivity.kt

package com.example.habbittracker_03

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText // REQUIRED for your XML views
import java.text.SimpleDateFormat
import java.util.*

class AddEditTaskActivity : AppCompatActivity() {

    // Declared as TextInputEditText to match the XML and resolve the reference error
    private lateinit var editTitle: TextInputEditText
    private lateinit var editCategory: TextInputEditText

    private lateinit var dateSelector: TextView
    private lateinit var timeSelector: TextView
    private lateinit var btnSave: Button
    private lateinit var textScreenTitle: TextView

    private var currentTask: Task? = null
    // Calendar holds the current date/time being selected by the user
    private var selectedCalendar: Calendar = Calendar.getInstance()

    // Formatters
    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

    companion object {
        const val EXTRA_TASK = "extra_task"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_task)

        // Initialize Views (Resolution should now work with TextInputEditText)
        editTitle = findViewById(R.id.editTitle)
        editCategory = findViewById(R.id.editCategory)
        dateSelector = findViewById(R.id.dateSelector)
        timeSelector = findViewById(R.id.timeSelector)
        btnSave = findViewById(R.id.btnSave)
        textScreenTitle = findViewById(R.id.textScreenTitle)

        // 1. Check for incoming Task (Editing Mode)
        @Suppress("DEPRECATION")
        currentTask = intent.getSerializableExtra(EXTRA_TASK) as Task?

        if (currentTask != null) {
            // EDITING MODE: Pre-fill UI with existing task data
            textScreenTitle.text = "Edit Task"
            btnSave.text = "Update Task"
            editTitle.setText(currentTask!!.title)
            editCategory.setText(currentTask!!.category)

            // Set calendar to current task's date/time
            try {
                // Parse the task's dateTime string and set the Calendar
                selectedCalendar.time = dateTimeFormat.parse(currentTask!!.dateTime) ?: Date()
            } catch (e: Exception) {
                // Keep current time as a fallback if parsing fails
            }
        } else {
            // ADDING MODE: Default setup
            textScreenTitle.text = "Add New Task"
            btnSave.text = "Save New Task"
            editCategory.setText("General")
            // Keep selectedCalendar set to the current time for new tasks
        }

        // 2. Initialize UI with current date/time
        updateDateTimeDisplay()

        // 3. Setup Listeners
        dateSelector.setOnClickListener { showDatePicker() }
        timeSelector.setOnClickListener { showTimePicker() }
        btnSave.setOnClickListener { saveTask() }
    }

    private fun updateDateTimeDisplay() {
        dateSelector.text = dateFormat.format(selectedCalendar.time)
        timeSelector.text = timeFormat.format(selectedCalendar.time)
    }

    private fun showDatePicker() {
        val listener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            // Update the selected date component of the Calendar
            selectedCalendar.set(year, month, dayOfMonth)
            updateDateTimeDisplay()
        }
        DatePickerDialog(
            this, listener,
            selectedCalendar.get(Calendar.YEAR),
            selectedCalendar.get(Calendar.MONTH),
            selectedCalendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        val listener = TimePickerDialog.OnTimeSetListener { _, hour, minute ->
            // Update the selected time component of the Calendar
            selectedCalendar.set(Calendar.HOUR_OF_DAY, hour)
            selectedCalendar.set(Calendar.MINUTE, minute)
            updateDateTimeDisplay()
        }
        TimePickerDialog(
            this, listener,
            selectedCalendar.get(Calendar.HOUR_OF_DAY),
            selectedCalendar.get(Calendar.MINUTE),
            false // Set to false for 24-hour time format
        ).show()
    }

    private fun saveTask() {
        val newTitle = editTitle.text.toString().trim()
        val newCategory = editCategory.text.toString().trim()

        if (newTitle.isEmpty() || newCategory.isEmpty()) {
            Toast.makeText(this, "Title and Category cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }

        val newDateTimeString = dateTimeFormat.format(selectedCalendar.time)
        // Simple logic to set a default icon based on category
        val newIcon = if (newCategory.equals("hydration", true)) "💧" else "📝"

        // Determine if we are updating an existing task or creating a new one
        val finalTask = if (currentTask != null) {
            // EDITING: Create a NEW Task object using the old ID.
            // This is safer than modifying mutable properties if the date/time changes.
            Task(
                icon = newIcon,
                dateTime = newDateTimeString, // Updated date/time string
                title = newTitle,             // Updated title
                isDone = currentTask!!.isDone, // Preserve completion state
                id = currentTask!!.id,         // Preserve original ID
                category = newCategory        // Updated category
            )
        } else {
            // ADDING: Create a brand new task
            Task(
                icon = newIcon,
                dateTime = newDateTimeString,
                title = newTitle,
                category = newCategory
            )
        }

        // Return the modified/new task object to HomeNewActivity
        val resultIntent = Intent().apply {
            putExtra(EXTRA_TASK, finalTask)
        }
        setResult(RESULT_OK, resultIntent)
        finish()
    }
}