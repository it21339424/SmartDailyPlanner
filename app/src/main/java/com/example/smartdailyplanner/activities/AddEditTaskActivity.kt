package com.example.smartdailyplanner.activities

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartdailyplanner.R
import com.example.smartdailyplanner.databinding.ActivityAddEditTaskBinding
import com.example.smartdailyplanner.models.Task
import com.example.smartdailyplanner.utils.NotificationHelper
import com.example.smartdailyplanner.utils.TaskManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddEditTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditTaskBinding
    private lateinit var taskManager: TaskManager
    private lateinit var notificationHelper: NotificationHelper

    private var isEditMode = false
    private var currentTask: Task? = null
    private var selectedDateTime: Calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeComponents()
        loadTaskData()
        setupClickListeners()
    }

    private fun initializeComponents() {
        taskManager = TaskManager.getInstance(this)
        notificationHelper = NotificationHelper(this)

        // Check if in edit mode
        isEditMode = intent.getBooleanExtra("is_edit", false)
        currentTask = intent.getSerializableExtra("task") as? Task

        // Set title
        title = if (isEditMode) {
            getString(R.string.edit_task)
        } else {
            getString(R.string.add_task)
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun loadTaskData() {
        currentTask?.let { task ->
            binding.etTaskTitle.setText(task.title)
            binding.etTaskDescription.setText(task.description)

            // Set category
            when(task.category) {
                com.example.smartdailyplanner.models.TaskCategory.WORK ->
                    binding.radioWork.isChecked = true
                com.example.smartdailyplanner.models.TaskCategory.STUDY ->
                    binding.radioStudy.isChecked = true
            }

            if (task.hasReminder && task.dueTime > 0) {
                binding.switchReminder.isChecked = true
                selectedDateTime.timeInMillis = task.dueTime
                updateDateTimeDisplay()
            }
        }
    }

    private fun setupClickListeners() {
        binding.switchReminder.setOnCheckedChangeListener { _, isChecked ->
            binding.dateTimeLayout.visibility = if (isChecked) View.VISIBLE else View.GONE
            if (isChecked && selectedDateTime.timeInMillis <= System.currentTimeMillis()) {
                // Set default time to 1 hour from now
                selectedDateTime = Calendar.getInstance()
                selectedDateTime.add(Calendar.HOUR_OF_DAY, 1)
            }
        }

        binding.btnSelectDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnSelectTime.setOnClickListener {
            showTimePicker()
        }

        binding.btnSave.setOnClickListener {
            saveTask()
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun showDatePicker() {
        val calendar = selectedDateTime

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                updateDateTimeDisplay()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        val calendar = selectedDateTime

        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE, minute)
                calendar.set(Calendar.SECOND, 0)
                updateDateTimeDisplay()
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun updateDateTimeDisplay() {
        val sdf = SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault())
        val dateTimeText = "Reminder: ${sdf.format(Date(selectedDateTime.timeInMillis))}"
        binding.tvSelectedDateTime.text = dateTimeText
        binding.tvSelectedDateTime.visibility = View.VISIBLE
    }

    private fun saveTask() {
        val title = binding.etTaskTitle.text.toString().trim()
        val description = binding.etTaskDescription.text.toString().trim()
        val hasReminder = binding.switchReminder.isChecked

        // Get selected category
        val category = if (binding.radioWork.isChecked) {
            com.example.smartdailyplanner.models.TaskCategory.WORK
        } else {
            com.example.smartdailyplanner.models.TaskCategory.STUDY
        }

        // Validation
        if (title.isEmpty()) {
            binding.tilTaskTitle.error = getString(R.string.error_empty_title)
            return
        }

        if (hasReminder && selectedDateTime.timeInMillis <= System.currentTimeMillis()) {
            Toast.makeText(this, getString(R.string.error_invalid_time), Toast.LENGTH_SHORT).show()
            return
        }

        // Create or update task
        val task = if (isEditMode && currentTask != null) {
            currentTask!!.apply {
                this.title = title
                this.description = description
                this.hasReminder = hasReminder
                this.dueTime = if (hasReminder) selectedDateTime.timeInMillis else 0L
                this.category = category
            }
        } else {
            Task(
                title = title,
                description = description,
                hasReminder = hasReminder,
                dueTime = if (hasReminder) selectedDateTime.timeInMillis else 0L,
                category = category
            )
        }

        // Save to storage
        if (isEditMode) {
            taskManager.updateTask(task)
            // Cancel old reminder and schedule new one if needed
            notificationHelper.cancelTaskReminder(task.id)
        } else {
            taskManager.addTask(task)
        }

        // Schedule reminder if enabled
        if (task.hasReminder && task.dueTime > System.currentTimeMillis()) {
            notificationHelper.scheduleTaskReminder(task)
        }

        Toast.makeText(this, getString(R.string.task_saved), Toast.LENGTH_SHORT).show()
        setResult(RESULT_OK)
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}