package com.example.smartdailyplanner.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.smartdailyplanner.R
import com.example.smartdailyplanner.utils.TaskManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TaskWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Update each widget instance
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Called when the first widget is created
        super.onEnabled(context)
    }

    override fun onDisabled(context: Context) {
        // Called when the last widget is removed
        super.onDisabled(context)
    }

    companion object {

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val taskManager = TaskManager.getInstance(context)

            // Get upcoming tasks with reminders
            val upcomingTasks = taskManager.getUpcomingTasksWithReminders()
                .take(5) // Show max 5 tasks

            // Create RemoteViews
            val views = RemoteViews(context.packageName, R.layout.widget_task)

            if (upcomingTasks.isEmpty()) {
                views.setTextViewText(
                    R.id.widgetTaskList,
                    context.getString(R.string.widget_no_tasks)
                )
            } else {
                // Build task list text
                val taskListText = buildTaskListText(upcomingTasks, context)
                views.setTextViewText(R.id.widgetTaskList, taskListText)
            }

            // Update the widget immediately
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }


        private fun buildTaskListText(
            tasks: List<com.example.smartdailyplanner.models.Task>,
            context: Context
        ): String {
            val sdf = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
            val builder = StringBuilder()

            tasks.forEachIndexed { index, task ->
                if (index > 0) builder.append("\n\n")

                // Category icon
                val categoryIcon = when(task.category) {
                    com.example.smartdailyplanner.models.TaskCategory.WORK -> "💼"
                    com.example.smartdailyplanner.models.TaskCategory.STUDY -> "📚"
                }

                // Task number and title with category
                builder.append("$categoryIcon ${index + 1}. ${task.title}\n")

                // Due time
                val dueTimeText = sdf.format(Date(task.dueTime))
                builder.append("📅 $dueTimeText")
            }

            return builder.toString()
        }


        fun requestUpdate(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val widgetIds = appWidgetManager.getAppWidgetIds(
                android.content.ComponentName(context, TaskWidgetProvider::class.java)
            )

            // Update all widget instances immediately
            for (widgetId in widgetIds) {
                updateAppWidget(context, appWidgetManager, widgetId)
            }

            // Also send broadcast to ensure update
            val intent = android.content.Intent(context, TaskWidgetProvider::class.java)
            intent.action = android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE
            intent.putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_IDS, widgetIds)
            context.sendBroadcast(intent)
        }
    }
}