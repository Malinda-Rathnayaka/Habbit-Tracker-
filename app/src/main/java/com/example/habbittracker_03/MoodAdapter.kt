package com.example.habbittracker_03

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.time.format.DateTimeFormatter
import java.util.Locale // ⬅️ CRITICAL: Using Locale ensures stability

class MoodAdapter(
    private val moods: List<Mood>,
    private val onDeleteClick: (Mood) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    // 🚨 FIX: Use a defined Locale with the DateTimeFormatter for maximum stability.
    // Format will be "October 19, 2025" or similar, based on device language.
    private val dateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMMM dd, yyyy", Locale.getDefault())

    // Defines what each item's view will look like
    class MoodViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val dateTextView: TextView = view.findViewById(R.id.dateTextView)
        val feelingTextView: TextView = view.findViewById(R.id.feelingTextView)
        val deleteButton: Button = view.findViewById(R.id.deleteButton)
    }

    // Creates the view holder (inflates the mood_item.xml layout)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.mood_item, parent, false)
        return MoodViewHolder(view)
    }

    // Binds the data from the Mood object to the TextViews in the layout
    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val mood = moods[position]

        // 🚨 FINAL FIX: Apply the formatter with the explicit Locale
        val formattedDateString = mood.date.format(dateFormatter)

        holder.dateTextView.text = formattedDateString
        holder.feelingTextView.text = mood.feeling
        
        // Set up delete button click listener
        holder.deleteButton.setOnClickListener {
            onDeleteClick(mood)
        }
    }

    // Returns the total number of items in the list
    override fun getItemCount() = moods.size
}