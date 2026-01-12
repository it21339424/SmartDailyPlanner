package com.example.smartdailyplanner.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.smartdailyplanner.models.Task
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken


class TaskManager(private val context: Context) {


    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val gson = Gson()

    companion object {
        private const val PREFS_NAME = "smart_daily_planner_prefs"
        private const val KEY_TASKS = "tasks"

        @Volatile
        private var instance: TaskManager? = null

        fun getInstance(context: Context): TaskManager {
            return instance ?: synchronized(this) {
                instance ?: TaskManager(context.applicationContext).also { instance = it }
            }
        }
    }


    private fun saveTasks(tasks: List<Task>) {
        val json = gson.toJson(tasks)
        sharedPreferences.edit().putString(KEY_TASKS, json).apply()

        // Immediately update widget
        updateWidget()
    }


    private fun updateWidget() {
        try {
            val appWidgetManager = android.appwidget.AppWidgetManager.getInstance(context)
            val widgetIds = appWidgetManager.getAppWidgetIds(
                android.content.ComponentName(
                    context,
                    com.example.smartdailyplanner.widgets.TaskWidgetProvider::class.java
                )
            )

            if (widgetIds.isNotEmpty()) {
                com.example.smartdailyplanner.widgets.TaskWidgetProvider().onUpdate(
                    context,
                    appWidgetManager,
                    widgetIds
                )
            }
        } catch (e: Exception) {
            // Widget not added or error updating
            e.printStackTrace()
        }
    }


    fun getAllTasks(): MutableList<Task> {
        val json = sharedPreferences.getString(KEY_TASKS, null)
        return if (json != null) {
            val type = object : TypeToken<MutableList<Task>>() {}.type
            gson.fromJson(json, type)
        } else {
            mutableListOf()
        }
    }


    fun addTask(task: Task) {
        val tasks = getAllTasks()
        tasks.add(task)
        saveTasks(tasks)
    }


    fun updateTask(updatedTask: Task) {
        val tasks = getAllTasks()
        val index = tasks.indexOfFirst { it.id == updatedTask.id }
        if (index != -1) {
            tasks[index] = updatedTask
            saveTasks(tasks)
        }
    }


    fun deleteTask(taskId: String) {
        val tasks = getAllTasks()
        tasks.removeAll { it.id == taskId }
        saveTasks(tasks)
    }


    fun getTaskById(taskId: String): Task? {
        return getAllTasks().find { it.id == taskId }
    }


    fun getPendingTasks(): List<Task> {
        return getAllTasks().filter { !it.isCompleted }
    }


    fun getCompletedTasks(): List<Task> {
        return getAllTasks().filter { it.isCompleted }
    }


    fun getTasksSortedByDueTime(): List<Task> {
        return getAllTasks().sortedBy { it.dueTime }
    }


    fun getUpcomingTasksWithReminders(): List<Task> {
        val currentTime = System.currentTimeMillis()
        return getAllTasks()
            .filter { it.hasReminder && it.dueTime > currentTime && !it.isCompleted }
            .sortedBy { it.dueTime }
    }


    fun markTaskAsCompleted(taskId: String, completed: Boolean) {
        val task = getTaskById(taskId)
        task?.let {
            it.isCompleted = completed
            it.completedAt = if (completed) System.currentTimeMillis() else 0L
            updateTask(it)
        }
    }


    fun clearAllTasks() {
        sharedPreferences.edit().remove(KEY_TASKS).apply()
    }


    fun getTaskCount(): Int {
        return getAllTasks().size
    }


    fun getPendingTaskCount(): Int {
        return getPendingTasks().size
    }
}