package com.example.smartdailyplanner.activities

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartdailyplanner.R
import com.example.smartdailyplanner.adapters.TaskAdapter
import com.example.smartdailyplanner.databinding.ActivityMainBinding
import com.example.smartdailyplanner.models.Task
import com.example.smartdailyplanner.models.TaskCategory
import com.example.smartdailyplanner.utils.NotificationHelper
import com.example.smartdailyplanner.utils.TaskManager
import com.example.smartdailyplanner.utils.ThemeManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var taskManager: TaskManager
    private lateinit var notificationHelper: NotificationHelper
    private lateinit var themeManager: ThemeManager
    private lateinit var taskAdapter: TaskAdapter
    private var tasks = mutableListOf<Task>()
    private var allTasks = mutableListOf<Task>()
    private var currentFilter: TaskCategory? = null

    companion object {
        const val REQUEST_ADD_TASK = 1
        const val REQUEST_EDIT_TASK = 2
        const val PREFS_THEME = "theme_prefs"
        const val KEY_THEME_COLOR = "theme_color"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeComponents()
        applyTheme()
        setupRecyclerView()
        setupClickListeners()
        loadTasks()
        requestNotificationPermission()
    }

    private fun initializeComponents() {
        taskManager = TaskManager.getInstance(this)
        notificationHelper = NotificationHelper(this)
        themeManager = ThemeManager.getInstance(this)
    }

    private fun applyTheme() {
        val themeColor = themeManager.getThemeColor(this)
        binding.root.setBackgroundColor(themeColor)
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            tasks = tasks,
            onTaskClick = { task -> editTask(task) },
            onTaskLongClick = { task ->
                showDeleteDialog(task)
                true
            },
            onCheckboxClick = { task, isChecked -> toggleTaskCompletion(task, isChecked) },
            onEditClick = { task -> editTask(task) },
            onDeleteClick = { task -> showDeleteDialog(task) }
        )

        binding.recyclerViewTasks.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }
    }


    private fun setupClickListeners() {
        binding.fabAddTask.setOnClickListener {
            val intent = Intent(this, AddEditTaskActivity::class.java)
            startActivityForResult(intent, REQUEST_ADD_TASK)
        }

        binding.btnFocusTimer.setOnClickListener {
            val intent = Intent(this, FocusTimerActivity::class.java)
            startActivity(intent)
        }

        binding.btnSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }

        // Category filters
        binding.chipAll.setOnClickListener {
            currentFilter = null
            filterTasks()
        }

        binding.chipWork.setOnClickListener {
            currentFilter = TaskCategory.WORK
            filterTasks()
        }

        binding.chipStudy.setOnClickListener {
            currentFilter = TaskCategory.STUDY
            filterTasks()
        }
    }

    private fun loadTasks() {
        allTasks.clear()
        allTasks.addAll(taskManager.getAllTasks())
        filterTasks()
    }

    private fun filterTasks() {
        tasks.clear()
        if (currentFilter == null) {
            tasks.addAll(allTasks)
        } else {
            tasks.addAll(allTasks.filter { it.category == currentFilter })
        }
        taskAdapter.notifyDataSetChanged()
        updateEmptyState()
    }

    private fun updateEmptyState() {
        if (tasks.isEmpty()) {
            binding.emptyStateLayout.visibility = View.VISIBLE
            binding.recyclerViewTasks.visibility = View.GONE
        } else {
            binding.emptyStateLayout.visibility = View.GONE
            binding.recyclerViewTasks.visibility = View.VISIBLE
        }
    }

    private fun toggleTaskCompletion(task: Task, isChecked: Boolean) {
        task.isCompleted = isChecked
        task.completedAt = if (isChecked) System.currentTimeMillis() else 0L
        taskManager.updateTask(task)

        val message = if (isChecked) {
            getString(R.string.task_completed)
        } else {
            getString(R.string.task_uncompleted)
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

        // Immediate refresh
        loadTasks()

        // Force update adapter to show changes immediately
        taskAdapter.notifyDataSetChanged()
    }

    private fun editTask(task: Task) {
        val intent = Intent(this, AddEditTaskActivity::class.java).apply {
            putExtra("task", task)
            putExtra("is_edit", true)
        }
        startActivityForResult(intent, REQUEST_EDIT_TASK)
    }

    private fun showDeleteDialog(task: Task) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete_task))
            .setMessage(getString(R.string.delete_confirmation))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                deleteTask(task)
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }

    private fun deleteTask(task: Task) {
        if (task.hasReminder) {
            notificationHelper.cancelTaskReminder(task.id)
        }

        taskManager.deleteTask(task.id)
        Toast.makeText(this, getString(R.string.task_deleted), Toast.LENGTH_SHORT).show()
        loadTasks()
    }

    private fun requestNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            androidx.core.app.ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                100
            )
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            when (requestCode) {
                REQUEST_ADD_TASK, REQUEST_EDIT_TASK -> {
                    loadTasks()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        applyTheme()
        loadTasks()
    }
}