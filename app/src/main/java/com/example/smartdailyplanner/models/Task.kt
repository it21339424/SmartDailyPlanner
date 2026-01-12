package com.example.smartdailyplanner.models

import java.io.Serializable
import java.util.UUID


data class Task(
    val id: String = UUID.randomUUID().toString(),
    var title: String,
    var description: String = "",
    var dueTime: Long = 0L,
    var isCompleted: Boolean = false,
    var hasReminder: Boolean = false,
    var createdAt: Long = System.currentTimeMillis(),
    var completedAt: Long = 0L,
    var category: TaskCategory = TaskCategory.WORK // NEW: Added category
) : Serializable {


    fun isOverdue(): Boolean {
        return if (!isCompleted && dueTime > 0) {
            dueTime < System.currentTimeMillis()
        } else {
            false
        }
    }


    fun getFormattedDueTime(): String {
        return if (dueTime > 0) {
            val sdf = java.text.SimpleDateFormat("MMM dd, yyyy hh:mm a", java.util.Locale.getDefault())
            sdf.format(java.util.Date(dueTime))
        } else {
            "No due time set"
        }
    }


    fun toggleCompletion() {
        isCompleted = !isCompleted
        completedAt = if (isCompleted) {
            System.currentTimeMillis()
        } else {
            0L
        }
    }


    fun hasUpcomingReminder(): Boolean {
        return hasReminder && dueTime > System.currentTimeMillis()
    }

    companion object {

        fun createSampleTask(): Task {
            return Task(
                title = "Sample Task",
                description = "This is a sample task description",
                dueTime = System.currentTimeMillis() + (60 * 60 * 1000),
                hasReminder = true,
                category = TaskCategory.WORK
            )
        }
    }
}


enum class TaskCategory(val displayName: String, val colorResId: Int) {
    WORK("Work", android.R.color.holo_blue_light),
    STUDY("Study", android.R.color.holo_green_light);

    companion object {
        fun fromString(value: String): TaskCategory {
            return values().find { it.name == value } ?: WORK
        }
    }
}