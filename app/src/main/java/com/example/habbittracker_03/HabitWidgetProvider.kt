package com.example.habbittracker_03

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
import java.text.SimpleDateFormat
import java.util.*

class HabitWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            // Get habit completion data
            val completionData = getHabitCompletionData(context)
            
            // Create RemoteViews
            val views = RemoteViews(context.packageName, R.layout.widget_habit_tracker)
            
            // Update widget content
            views.setTextViewText(R.id.widget_title, "Today's Progress")
            views.setTextViewText(R.id.widget_percentage, "${completionData.percentage}%")
            views.setTextViewText(R.id.widget_completed, "${completionData.completed}/${completionData.total}")
            views.setTextViewText(R.id.widget_date, completionData.date)
            
            // Set progress bar
            views.setProgressBar(R.id.widget_progress_bar, 100, completionData.percentage, false)
            
            // Set click intent to open the app
            val intent = Intent(context, HomeNewActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)
            
            // Update the widget
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
        
        private fun getHabitCompletionData(context: Context): HabitCompletionData {
            val taskStorageHelper = TaskStorageHelper(context)
            val today = LocalDate.now()
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            
            // Get all tasks for today
            val allTasks = taskStorageHelper.getTasks()
            val todayTasks = allTasks.filter { task ->
                task.dateTime.startsWith(todayStr)
            }
            
            val completed = todayTasks.count { it.isDone }
            val total = todayTasks.size
            val percentage = if (total > 0) (completed * 100 / total) else 0
            
            return HabitCompletionData(
                completed = completed,
                total = total,
                percentage = percentage,
                date = SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date())
            )
        }
    }
}

data class HabitCompletionData(
    val completed: Int,
    val total: Int,
    val percentage: Int,
    val date: String
)
