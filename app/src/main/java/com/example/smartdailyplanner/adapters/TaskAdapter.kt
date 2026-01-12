package com.example.smartdailyplanner.adapters

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.smartdailyplanner.R
import com.example.smartdailyplanner.databinding.ItemTaskBinding
import com.example.smartdailyplanner.models.Task


class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val onTaskClick: (Task) -> Unit,
    private val onTaskLongClick: (Task) -> Boolean = { false },
    private val onCheckboxClick: (Task, Boolean) -> Unit,
    private val onEditClick: (Task) -> Unit,
    private val onDeleteClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.apply {
                // Set task details
                tvTaskTitle.text = task.title

                // Set category badge
                chipCategory.text = task.category.displayName
                val categoryColor = when(task.category) {
                    com.example.smartdailyplanner.models.TaskCategory.WORK ->
                        itemView.context.getColor(R.color.category_work)
                    com.example.smartdailyplanner.models.TaskCategory.STUDY ->
                        itemView.context.getColor(R.color.category_study)
                }
                chipCategory.setChipBackgroundColorResource(
                    if (task.category == com.example.smartdailyplanner.models.TaskCategory.WORK)
                        R.color.category_work
                    else
                        R.color.category_study
                )

                if (task.description.isNotEmpty()) {
                    tvTaskDescription.text = task.description
                    tvTaskDescription.visibility = View.VISIBLE
                } else {
                    tvTaskDescription.visibility = View.GONE
                }

                if (task.dueTime > 0) {
                    tvDueTime.text = task.getFormattedDueTime()
                    tvDueTime.visibility = View.VISIBLE

                    // Highlight overdue tasks
                    if (task.isOverdue()) {
                        cardTask.setCardBackgroundColor(
                            itemView.context.getColor(R.color.task_overdue)
                        )
                        tvDueTime.setTextColor(
                            itemView.context.getColor(R.color.error)
                        )
                    } else {
                        cardTask.setCardBackgroundColor(
                            itemView.context.getColor(R.color.task_pending)
                        )
                        tvDueTime.setTextColor(
                            itemView.context.getColor(R.color.text_hint)
                        )
                    }
                } else {
                    tvDueTime.visibility = View.GONE
                }

                // Set completion status
                checkBoxCompleted.isChecked = task.isCompleted

                // Apply strikethrough for completed tasks
                if (task.isCompleted) {
                    tvTaskTitle.paintFlags = tvTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                    tvTaskDescription.paintFlags = tvTaskDescription.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                    tvTaskTitle.alpha = 0.5f
                    tvTaskDescription.alpha = 0.5f
                    cardTask.setCardBackgroundColor(
                        itemView.context.getColor(R.color.task_completed)
                    )
                } else {
                    tvTaskTitle.paintFlags = tvTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                    tvTaskDescription.paintFlags = tvTaskDescription.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                    tvTaskTitle.alpha = 1.0f
                    tvTaskDescription.alpha = 1.0f
                }

                // Click listeners
                root.setOnClickListener { onTaskClick(task) }
                root.setOnLongClickListener { onTaskLongClick(task) }

                // Immediate checkbox response
                checkBoxCompleted.setOnClickListener {
                    val isChecked = checkBoxCompleted.isChecked
                    onCheckboxClick(task, isChecked)
                    // Update UI immediately without waiting for callback
                    updateTaskAppearance(task, isChecked)
                }

                btnEdit.setOnClickListener { onEditClick(task) }
                btnDelete.setOnClickListener { onDeleteClick(task) }
            }
        }

        private fun updateTaskAppearance(task: Task, isCompleted: Boolean) {
            binding.apply {
                if (isCompleted) {
                    tvTaskTitle.paintFlags = tvTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                    tvTaskDescription.paintFlags = tvTaskDescription.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                    tvTaskTitle.alpha = 0.5f
                    tvTaskDescription.alpha = 0.5f
                    cardTask.setCardBackgroundColor(
                        itemView.context.getColor(R.color.task_completed)
                    )
                } else {
                    tvTaskTitle.paintFlags = tvTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                    tvTaskDescription.paintFlags = tvTaskDescription.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                    tvTaskTitle.alpha = 1.0f
                    tvTaskDescription.alpha = 1.0f
                    if (task.isOverdue()) {
                        cardTask.setCardBackgroundColor(
                            itemView.context.getColor(R.color.task_overdue)
                        )
                    } else {
                        cardTask.setCardBackgroundColor(
                            itemView.context.getColor(R.color.task_pending)
                        )
                    }
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(tasks[position])
    }

    override fun getItemCount(): Int = tasks.size


    fun updateTasks(newTasks: List<Task>) {
        tasks.clear()
        tasks.addAll(newTasks)
        notifyDataSetChanged()
    }
}