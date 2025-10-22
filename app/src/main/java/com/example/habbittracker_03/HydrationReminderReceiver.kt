package com.example.habbittracker_03

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat

class HydrationReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == HydrationReminderActivity.ACTION_HYDRATION_REMINDER) {
            showNotification(context)
        }
    }

    private fun showNotification(context: Context) {
        val channelId = "hydration_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Hydration Reminders", NotificationManager.IMPORTANCE_HIGH)
            channel.description = "Reminds you to drink water"
            channel.enableLights(true)
            channel.lightColor = Color.CYAN
            channel.enableVibration(true)
            notificationManager.createNotificationChannel(channel)
        }

        val tapIntent = Intent(context, HomeNewActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Time to Hydrate 💧")
            .setContentText("Take a moment to drink some water.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        notificationManager.notify(9001, builder.build())
    }
}


