package com.example.habbittracker_03

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class TaskStorageHelper(context: Context) {
    // Stores task data in a file named "TaskData"
    private val prefs = context.getSharedPreferences("TaskData", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val TASK_LIST_KEY = "task_list"

    /**
     * Saves the list of Task objects to SharedPreferences by converting it to a JSON string.
     */
    fun saveTasks(tasks: List<Task>) {
        val json = gson.toJson(tasks)
        prefs.edit().putString(TASK_LIST_KEY, json).apply()
    }

    /**
     * Retrieves the list of Task objects from SharedPreferences by converting the JSON string back.
     */
    fun getTasks(): MutableList<Task> {
        // Retrieve the JSON string, returning null if the key doesn't exist
        val json = prefs.getString(TASK_LIST_KEY, null)

        // Convert the JSON string back to a list of Task objects
        return if (json != null) {
            val type = object : TypeToken<MutableList<Task>>() {}.type
            gson.fromJson(json, type)
        } else {
            // Return an empty list if no data is found
            mutableListOf()
        }
    }
}
