package com.example.smartdailyplanner.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.smartdailyplanner.R
import com.example.smartdailyplanner.utils.NotificationHelper
import com.example.smartdailyplanner.utils.TaskManager


class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            "com.example.smartdailyplanner.TASK_REMINDER" -> {
                handleTaskReminder(context, intent)
            }
            Intent.ACTION_BOOT_COMPLETED -> {
                rescheduleAlarms(context)
            }
        }
    }


    private fun handleTaskReminder(context: Context, intent: Intent) {
        val taskId = intent.getStringExtra("task_id") ?: return
        val taskTitle = intent.getStringExtra("task_title") ?: context.getString(R.string.reminder_title)
        val taskDescription = intent.getStringExtra("task_description") ?: ""

        val notificationHelper = NotificationHelper(context)
        notificationHelper.showTaskNotification(taskId, taskTitle, taskDescription)
    }


    private fun rescheduleAlarms(context: Context) {
        val taskManager = TaskManager.getInstance(context)
        val notificationHelper = NotificationHelper(context)

        // Get all tasks with upcoming reminders
        val upcomingTasks = taskManager.getUpcomingTasksWithReminders()

        // Reschedule each task
        upcomingTasks.forEach { task ->
            notificationHelper.scheduleTaskReminder(task)
        }
    }
}