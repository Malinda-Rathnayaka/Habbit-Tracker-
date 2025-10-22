package com.example.habbittracker_03

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.CompoundButton
import android.widget.NumberPicker
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.Button
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial

import android.widget.Button



class HydrationReminderActivity : AppCompatActivity() {

    private lateinit var intervalPicker: NumberPicker
    private lateinit var intervalLabel: TextView
    private lateinit var btnStart: MaterialButton
    private lateinit var btnStop: MaterialButton
    private lateinit var switchVibrate: SwitchMaterial

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hydration_reminder)

        intervalPicker = findViewById(R.id.intervalPicker)
        intervalLabel = findViewById(R.id.intervalLabel)
        btnStart = findViewById(R.id.btnStartHydration)
        btnStop = findViewById(R.id.btnStopHydration)
        switchVibrate = findViewById(R.id.switchVibrate)

        intervalPicker.minValue = 15
        intervalPicker.maxValue = 240
        intervalPicker.value = getPrefs().getInt(KEY_INTERVAL_MINUTES, 60)
        intervalPicker.setOnValueChangedListener { _, _, newVal ->
            intervalLabel.text = "Every $newVal minutes"
        }
        intervalLabel.text = "Every ${intervalPicker.value} minutes"

        switchVibrate.isChecked = getPrefs().getBoolean(KEY_VIBRATE, true)
        switchVibrate.setOnCheckedChangeListener { _: CompoundButton, isChecked: Boolean ->
            getPrefs().edit().putBoolean(KEY_VIBRATE, isChecked).apply()
        }

        val btnBack = findViewById<Button>(R.id.btnBack)

        btnBack.setOnClickListener {
            // This command closes the current activity and navigates back
            finish()
        }




        btnStart.setOnClickListener {
            if (ensurePostNotificationsPermission()) {
                val minutes = intervalPicker.value
                getPrefs().edit()
                    .putInt(KEY_INTERVAL_MINUTES, minutes)
                    .putBoolean(KEY_ACTIVE, true)
                    .apply()
                scheduleHydrationAlarms(minutes)
                Toast.makeText(this, "Hydration reminders scheduled", Toast.LENGTH_SHORT).show()
            }
        }

        btnStop.setOnClickListener {
            cancelHydrationAlarms()
            getPrefs().edit().putBoolean(KEY_ACTIVE, false).apply()
            Toast.makeText(this, "Hydration reminders stopped", Toast.LENGTH_SHORT).show()
        }
    }

    private fun scheduleHydrationAlarms(intervalMinutes: Int) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = createPendingIntent()
        val triggerAt = System.currentTimeMillis() + intervalMinutes * 60_000L

        // Use setRepeating for simple repeating intervals
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            intervalMinutes * 60_000L,
            pendingIntent
        )
    }

    private fun cancelHydrationAlarms() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = createPendingIntent()
        alarmManager.cancel(pendingIntent)
    }

    private fun createPendingIntent(): PendingIntent {
        val intent = Intent(this, HydrationReminderReceiver::class.java)
        intent.action = ACTION_HYDRATION_REMINDER
        return PendingIntent.getBroadcast(
            this,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun ensurePostNotificationsPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 2001)
                false
            } else true
        } else true
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 2001) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                btnStart.performClick()
            } else {
                Toast.makeText(this, "Notification permission is required", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getPrefs() = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "HydrationPrefs"
        private const val KEY_INTERVAL_MINUTES = "interval_minutes"
        private const val KEY_ACTIVE = "active"
        private const val KEY_VIBRATE = "vibrate"
        const val ACTION_HYDRATION_REMINDER = "com.example.habbittracker_03.ACTION_HYDRATION_REMINDER"
    }




}


