package com.cscorner.taskmenager.persentation.admin.task

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cscorner.taskmenager.data.local.entity.Task
import com.cscorner.taskmenager.databinding.ItemTaskBinding

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onDeleteClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private val tasks = mutableListOf<Task>()

    fun submitList(newTasks: List<Task>) {
        tasks.clear()
        tasks.addAll(newTasks)
        notifyDataSetChanged()
    }

    inner class TaskViewHolder(
        private val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {

            binding.tvTaskTitle.text = task.title

            binding.tvDescription.text =
                if (task.description.isBlank()) {
                    "No description"
                } else {
                    task.description
                }

            binding.tvAssignedMember.text =
                "User ID: ${task.assignedTo}"

            binding.tvPriority.text =
                task.priority

            binding.tvFrequency.text =
                task.frequency.replace("_", " ")

            binding.tvStatus.text =
                task.status

            binding.tvDueDate.text =
                if (task.dueDate != null) {
                    val dateFormat =
                        SimpleDateFormat(
                            "dd MMM yyyy",
                            Locale.getDefault()
                        )

                    "Due: ${dateFormat.format(Date(task.dueDate))}"
                } else {
                    "No due date"
                }

            binding.root.setOnClickListener {
                onTaskClick(task)
            }

            // Long click = Delete
            binding.root.setOnLongClickListener {
                onDeleteClick(task)
                true
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {

        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int
    ) {
        holder.bind(tasks[position])
    }

    override fun getItemCount(): Int {
        return tasks.size
    }
}