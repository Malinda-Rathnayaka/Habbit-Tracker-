// src/main/java/com/example/habbittracker_03/TasksAdapter.kt

package com.example.habbittracker_03

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class TasksAdapter(
    // 1. Rename to 'dataSet' for clarity, keeping it private internally
    private var dataSet: MutableList<Task>,

    // 2. CRITICAL CHANGE: Replace onDeleteTask with onEditTask
    private val onEditTask: (Task) -> Unit,

    private val onToggleTask: (Task) -> Unit = {}
) : RecyclerView.Adapter<TasksAdapter.TaskViewHolder>() {

    // 3. CRITICAL ADDITION: Public getter for HomeNewActivity to access the list (for swipe-to-delete)
    val tasks: MutableList<Task>
        get() = dataSet

    // Date formatters (unchanged)
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val fullDateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())


    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val iconText: TextView = itemView.findViewById(R.id.textIcon)
        val dateTimeText: TextView = itemView.findViewById(R.id.textDateTime)
        val titleText: TextView = itemView.findViewById(R.id.textTitle)
        val checkBox: CheckBox = itemView.findViewById(R.id.checkBoxDone)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.task_item, parent, false) // Ensure R.layout.task_item is correct
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = dataSet[position] // Use dataSet internally

        // 1. Display Icon and Time (unchanged)
        holder.iconText.text = task.icon

        val displayTime = try {
            val date = fullDateTimeFormat.parse(task.dateTime)
            timeFormat.format(date)
        } catch (e: Exception) {
            task.dateTime
        }
        holder.dateTimeText.text = displayTime

        // 2. Title and Completion State (unchanged)
        holder.titleText.text = task.title
        holder.checkBox.isChecked = task.isDone

        // Apply strikethrough state manually to avoid recycling issues
        if (task.isDone) {
            holder.titleText.paintFlags = holder.titleText.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            // Must clear the flag if task is not done
            holder.titleText.paintFlags = holder.titleText.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        // Ensure listener is cleared before setting to prevent double triggers/recycling bugs
        holder.checkBox.setOnCheckedChangeListener(null)

        // 3. Checkbox Listener (Toggling completion)
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            task.isDone = isChecked

            // Apply visual change immediately
            if (isChecked) {
                holder.titleText.paintFlags =
                    holder.titleText.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                holder.titleText.paintFlags =
                    holder.titleText.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            // Notify parent activity
            onToggleTask(task)
        }

        // 4. CRITICAL: Item click listener for EDITING
        holder.itemView.setOnClickListener {
            onEditTask(task)
        }
    }

    override fun getItemCount(): Int = dataSet.size

    // ------------------------------------------------------------------
    // Public Methods for HomeNewActivity
    // ------------------------------------------------------------------

    /**
     * Replaces the adapter's data set with a new list of tasks.
     */
    fun updateTasks(newTasks: MutableList<Task>) {
        this.dataSet = newTasks
        notifyDataSetChanged()
    }

    /**
     * Removes a task from the adapter (The onDeleteTask callback is removed as
     * HomeNewActivity now handles the persistence/saving post-swipe).
     */
    fun deleteTask(task: Task) {
        val position = dataSet.indexOfFirst { it.id == task.id }
        if (position != -1) {
            dataSet.removeAt(position)
            notifyItemRemoved(position)
            // Removed onDeleteTask(task) here, as HomeNewActivity logic should 
            // handle the actual deletion from the main list.
        }
    }
}