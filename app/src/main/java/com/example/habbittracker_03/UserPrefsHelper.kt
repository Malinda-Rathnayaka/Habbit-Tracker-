package com.example.habbittracker_03

import android.content.Context
import com.google.gson.Gson // ⬅️ NEW IMPORT: Required for JSON serialization
import com.google.gson.reflect.TypeToken // ⬅️ NEW IMPORT: Required for JSON deserialization

// File: UserPrefsHelper.kt
class UserPrefsHelper(context: Context) {
    // 1. Storage for simple Credentials (Email/Password)
    private val credsPrefs = context.getSharedPreferences("UserCredentials", Context.MODE_PRIVATE)

    // 2. Storage for complex Profile Data (The UserProfile object)
    private val profilePrefs = context.getSharedPreferences("UserProfiles", Context.MODE_PRIVATE)

    // Gson instance for JSON serialization/deserialization
    private val gson = Gson()

    // --------------------------------------------------------
    // Credentials (Your original methods, slightly renamed to reflect the separate SharedPreferences file)
    // --------------------------------------------------------

    /**
     * Saves the user's email and password hash.
     * The email is used as the key to look up the password.
     */
    fun saveUser(email: String, passwordHash: String) {
        credsPrefs.edit()
            .putString(email, passwordHash)
            .apply()
    }

    /**
     * Retrieves the password hash associated with a given email.
     * Returns null if the email is not found.
     */
    fun getPasswordHash(email: String): String? {
        return credsPrefs.getString(email, null)
    }

    // --------------------------------------------------------
    // User Profile (Methods for the complex UserProfile object)
    // --------------------------------------------------------

    /**
     * Saves the complete UserProfile object as a JSON string.
     * The profile's email is used as the key.
     */
    fun saveUserProfile(profile: UserProfile) {
        val json = gson.toJson(profile)
        profilePrefs.edit() // Use the separate profilePrefs
            .putString(profile.email, json)
            .apply()
    }

    /**
     * Retrieves the complete UserProfile object.
     * Returns a new default UserProfile if none is found.
     */
    fun getUserProfile(email: String): UserProfile {
        val json = profilePrefs.getString(email, null) // Use the separate profilePrefs
        return if (json != null) {
            val type = object : TypeToken<UserProfile>() {}.type
            gson.fromJson(json, type)
        } else {
            // Return a default profile if not found
            UserProfile(email = email)
        }
    }
}