package com.example.habbittracker_03

// File: UserProfile.kt
data class UserProfile(
    val email: String,
    val gender: String = "Not set",
    val heightCm: Float = 0f, // Height in centimeters
    val weightKg: Float = 0f, // Weight in kilograms
    val activityLevel: String = "Sedentary", // e.g., Sedentary, Moderate, Active
    val bmi: Float = 0f,
    val profilePictureUri: String? = null, // URI for the profile image
    val birthday: String? = null // Birth date in YYYYMMDD format
)