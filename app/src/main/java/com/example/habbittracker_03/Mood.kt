package com.example.habbittracker_03

// Mood.kt



import java.time.LocalDate

data class Mood(
    val date: LocalDate,
    val feeling: String,
    val timestamp: Long = System.currentTimeMillis()
)