// src/main/java/com/example/habbittracker_03/Task.kt

package com.example.habbittracker_03

import java.io.Serializable
import java.util.UUID

data class Task(
    // 1. Made 'icon' mutable so it can change if the category changes
    var icon: String,

    // 2. Kept 'dateTime' immutable (val). The AddEditActivity creates a NEW Task with the same ID 
    //    if the date/time changes, which is the safest approach.
    val dateTime: String,

    // 3. Made 'title' mutable for editing (although the Activity creates a new Task, 
    //    having it as 'var' can be helpful for in-memory updates or debugging).
    var title: String,

    var isDone: Boolean = false, // Correctly mutable for the Checkbox/Adapter

    // 4. Using UUID for a robust unique ID, kept immutable (val)
    val id: String = UUID.randomUUID().toString(),

    // 5. CRITICAL: Added 'category' and made it mutable ('var') for editing
    var category: String = "General"

) : Serializable // CRITICAL: Must be Serializable to pass between activities via Intent