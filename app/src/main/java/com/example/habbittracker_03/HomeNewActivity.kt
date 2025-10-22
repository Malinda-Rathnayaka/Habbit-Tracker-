// src/main/java/com/example/habbittracker_03/HomeNewActivity.kt

package com.example.habbittracker_03

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.sundeepk.compactcalendarview.CompactCalendarView
import com.github.sundeepk.compactcalendarview.domain.Event
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.*

// NOTE: You must ensure you have a separate file for TaskStorageHelper, Task,
// and HabitWidgetProvider for this code to compile fully.

class HomeNewActivity : AppCompatActivity() {

    private lateinit var tasksAdapter: TasksAdapter
    private val tasks: MutableList<Task> = mutableListOf()
    private lateinit var recycler: RecyclerView
    private lateinit var taskStorageHelper: TaskStorageHelper
    private lateinit var textDoneCount: TextView
    private lateinit var textPendingCount: TextView
    private lateinit var progressTasks: android.widget.ProgressBar
    private lateinit var textEncouragement: TextView

    private lateinit var compactCalendarViewStatic: CompactCalendarView
    private lateinit var dateSelectorButton: TextView
    private lateinit var btnShowAllTasks: Button

    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    private val displayMonthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    private var selectedDate: Date = Date()

    private lateinit var addEditTaskLauncher: ActivityResultLauncher<Intent>

    // 🌟 Notification Constants
    private val CHANNEL_ID = "task_creation_channel"
    private val NOTIFICATION_ID = 101 // Unique ID for the new task notification

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home_new)

        taskStorageHelper = TaskStorageHelper(this)
        setupActivityResultLauncher()

        // 🌟 Create the notification channel right after setting the content view
        createNotificationChannel()

        // --- View Initialization ---
        dateSelectorButton = findViewById(R.id.dateSelectorButton)
        recycler = findViewById(R.id.recyclerTasks)
        btnShowAllTasks = findViewById(R.id.btnShowAllTasks)
        compactCalendarViewStatic = findViewById(R.id.compactCalendarViewStatic)
        textDoneCount = findViewById(R.id.textDoneCount)
        textPendingCount = findViewById(R.id.textPendingCount)
        progressTasks = findViewById(R.id.progressTasks)
        textEncouragement = findViewById(R.id.textEncouragement)


        // --- Calendar Setup ---
        dateSelectorButton.text = displayMonthFormat.format(selectedDate)
        loadSavedTasks()
        addEventsToCalendar(compactCalendarViewStatic)


        compactCalendarViewStatic.setListener(object : CompactCalendarView.CompactCalendarViewListener {
            override fun onDayClick(dateClicked: Date) {
                selectedDate = dateClicked
                filterTasksForSelectedDate()
                dateSelectorButton.text = displayMonthFormat.format(dateClicked)
            }

            override fun onMonthScroll(firstDayOfNewMonth: Date) {
                dateSelectorButton.text = displayMonthFormat.format(firstDayOfNewMonth)
            }
        })


        // --- RecyclerView setup ---
        recycler.layoutManager = LinearLayoutManager(this)

        tasksAdapter = TasksAdapter(
            tasks,
            onEditTask = { taskToEdit ->
                launchAddEditActivity(taskToEdit)
            },
            onToggleTask = { toggledTask ->
                saveTasks()
                updateTaskCounters()
                if (toggledTask.isDone) {
                    Toast.makeText(this, "Great job! You completed a task 🎉", Toast.LENGTH_SHORT).show()
                }
            }
        )
        recycler.adapter = tasksAdapter

        setupSwipeToDelete()

        // ------------------------------------------------------------------
        // --- Bottom Navigation Implementation (With Toast, now working) ---
        // ------------------------------------------------------------------
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    Toast.makeText(this, "You are on the Home screen", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_progress -> {
                    Toast.makeText(this, "Navigating to Progress...", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, process::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_profile -> {
                    Toast.makeText(this, "Navigating to Profile...", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, profile::class.java)
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }
        bottomNav.selectedItemId = R.id.nav_home


        // --- Button Listeners ---
        btnShowAllTasks.setOnClickListener {
            showAllTasks()
        }

        findViewById<FloatingActionButton>(R.id.fabAddTask).setOnClickListener {
            launchAddEditActivity(null)
        }

        findViewById<Button>(R.id.btnHydration).setOnClickListener {
             startActivity(Intent(this, HydrationReminderActivity::class.java))
        }

        filterTasksForSelectedDate()
        updateTaskCounters()
    }

    // -------------------------------------------------------------------------
    // --- NOTIFICATION IMPLEMENTATION ---
    // -------------------------------------------------------------------------

    private fun createNotificationChannel() {
        // Required for Android 8.0 (API 26) and higher
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val name = "Task Alerts"
            val descriptionText = "Notifications for when a new task is created."
            val importance = NotificationManager.IMPORTANCE_HIGH // Use HIGH for visibility

            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }

            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showTaskCreatedNotification(taskTitle: String, taskTime: String) {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_task_alert) // ⚠️ Use your actual small icon ID here
            .setContentTitle("Task Added Successfully! 🎉")
            .setContentText("Your task '$taskTitle' is scheduled for $taskTime.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        // Send the notification to the system tray
        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }

    // -------------------------------------------------------------------------
    // --- TASK ADD/EDIT LOGIC (UPDATED WITH CORRECTED DATE FORMAT) ---
    // -------------------------------------------------------------------------

    private fun setupActivityResultLauncher() {
        addEditTaskLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val returnedTask = result.data?.getSerializableExtra(AddEditTaskActivity.EXTRA_TASK) as Task?
                returnedTask?.let { task ->
                    val index = tasks.indexOfFirst { it.id == task.id }

                    if (index != -1) {
                        // EDIT MODE
                        tasks[index] = task
                        Toast.makeText(this, "Task updated successfully!", Toast.LENGTH_SHORT).show()
                    } else {
                        // ADD MODE: Task not found, add it to the list
                        tasks.add(task)
                        Toast.makeText(this, "Task added successfully!", Toast.LENGTH_SHORT).show()

                        // 🌟 CRITICAL FIX: Escaped 'on' with single quotes to prevent crash.
                        val displayTime = SimpleDateFormat("h:mm a 'on' EEE, MMM d", Locale.getDefault())
                            .format(parseDate(task.dateTime))
                        showTaskCreatedNotification(task.title, displayTime)
                    }

                    saveTasks()
                    selectedDate = parseDate(task.dateTime)
                    compactCalendarViewStatic.setCurrentDate(selectedDate)
                    addEventsToCalendar(compactCalendarViewStatic)
                    filterTasksForSelectedDate()
                }
            }
        }
    }

    private fun launchAddEditActivity(task: Task?) {
        val intent = Intent(this, AddEditTaskActivity::class.java)
        if (task != null) {
            intent.putExtra(AddEditTaskActivity.EXTRA_TASK, task)
        }
        addEditTaskLauncher.launch(intent)
    }

    // -------------------------------------------------------------------------
    // --- TASK FILTERING AND DISPLAY LOGIC (UNCHANGED) ---
    // -------------------------------------------------------------------------

    private fun filterTasksForSelectedDate() {
        val calendar = Calendar.getInstance().apply { time = selectedDate }

        val filteredTasks = tasks.filter {
            val taskDate = parseDate(it.dateTime)

            val taskCalendar = Calendar.getInstance().apply { time = taskDate }
            taskCalendar.get(Calendar.YEAR) == calendar.get(Calendar.YEAR) &&
                    taskCalendar.get(Calendar.MONTH) == calendar.get(Calendar.MONTH) &&
                    taskCalendar.get(Calendar.DAY_OF_MONTH) == calendar.get(Calendar.DAY_OF_MONTH)
        }

        tasksAdapter.updateTasks(filteredTasks.toMutableList())
    }

    private fun showAllTasks() {
        dateSelectorButton.text = "All Tasks"
        tasksAdapter.updateTasks(tasks.toMutableList())
        updateTaskCounters()
    }


    private fun addEventsToCalendar(calendarView: CompactCalendarView) {
        calendarView.removeAllEvents()
        val eventColor = Color.parseColor("#FF4081")

        for (task in tasks) {
            val date = parseDate(task.dateTime)
            calendarView.addEvent(Event(eventColor, date.time, task.title))
        }
        updateTaskCounters()
    }

    private fun parseDate(dateTime: String): Date {
        return try {
            dateTimeFormat.parse(dateTime) ?: Date()
        } catch (e: Exception) {
            Date()
        }
    }

    // -------------------------------------------------------------------------
    // --- TASK STORAGE AND DELETE LOGIC (UNCHANGED) ---
    // -------------------------------------------------------------------------

    private fun loadSavedTasks() {
        val savedTasks = taskStorageHelper.getTasks()
        if (savedTasks.isEmpty()) {
            addSampleTasks()
        } else {
            tasks.clear()
            tasks.addAll(savedTasks)
        }
    }

    private fun saveTasks() {
        taskStorageHelper.saveTasks(tasks)
        // updateWidget()
        updateTaskCounters()
    }

    private fun updateWidget() {
        /* (Widget code skipped for brevity) */
    }

    private fun deleteTask(taskToDelete: Task) {
        tasks.removeAll { it.id == taskToDelete.id }
        saveTasks()
        addEventsToCalendar(compactCalendarViewStatic)
        filterTasksForSelectedDate()
        Toast.makeText(this, "Task deleted successfully", Toast.LENGTH_SHORT).show()
    }

    private fun updateTaskCounters() {
        if (!this::textDoneCount.isInitialized ||
            !this::textPendingCount.isInitialized ||
            !this::progressTasks.isInitialized ||
            !this::textEncouragement.isInitialized) {
            return
        }
        val total = tasks.size
        val done = tasks.count { it.isDone }
        val pending = total - done
        textDoneCount.text = "Done: $done"
        textPendingCount.text = "Pending: $pending"
        val percent = if (total == 0) 0 else ((done.toFloat() / total.toFloat()) * 100).toInt()
        progressTasks.progress = percent
        textEncouragement.text = when {
            total == 0 -> "Add your first task to get started!"
            done == 0 -> "Let's get things done!"
            done == total -> "All tasks completed! Amazing work! 🏆"
            percent >= 60 -> "You're on a roll! Keep it up 💪"
            else -> "Good progress — you got this! ✨"
        }
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val task = tasksAdapter.tasks[position]
                tasksAdapter.deleteTask(task)
                deleteTask(task)
            }
        })
        itemTouchHelper.attachToRecyclerView(recycler)
    }

    // --- Sample tasks (UNCHANGED) ---
    private fun addSampleTasks() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        val sample = listOf(
            Task("🎓", "$today 06:00", "Get ready and go to university", category = "Education"),
            Task("🚰", "$today 12:00", "Drink water", category = "Hydration"),
            Task("📚", "$today 19:00", "Study", category = "Education"),
            Task("🍽️", "$today 21:00", "Dinner and small rest", category = "General"),
            Task("💻", "$today 22:00", "Night study", category = "Education")
        )
        tasks.addAll(sample)
        saveTasks()
    }
}