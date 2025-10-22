package com.example.habbittracker_03



import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SharedPreferencesHelper(context: Context) {
    // Stores data in a file named "MoodData"
    private val prefs = context.getSharedPreferences("MoodData", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val MOOD_LIST_KEY = "mood_list"

    /**
     * Saves the list of Mood objects to SharedPreferences by converting it to a JSON string.
     */
    fun saveMoods(moods: List<Mood>) {
        val json = gson.toJson(moods)
        prefs.edit().putString(MOOD_LIST_KEY, json).apply()
    }

    /**
     * Retrieves the list of Mood objects from SharedPreferences by converting the JSON string back.
     */
    fun getMoods(): MutableList<Mood> {
        // Retrieve the JSON string, returning null if the key doesn't exist
        val json = prefs.getString(MOOD_LIST_KEY, null)

        // Convert the JSON string back to a list of Mood objects
        return if (json != null) {
            val type = object : TypeToken<MutableList<Mood>>() {}.type
            gson.fromJson(json, type)
        } else {
            // Return an empty list if no data is found
            mutableListOf()
        }
    }
}