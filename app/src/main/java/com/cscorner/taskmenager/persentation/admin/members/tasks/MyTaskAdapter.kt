package com.cscorner.taskmenager.persentation.admin.members.tasks


import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cscorner.taskmenager.data.local.entity.Task
import com.cscorner.taskmenager.databinding.ItemMyTaskBinding

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MyTaskAdapter(
    private val onStatusChange: (
        Task,
        String
    ) -> Unit,

    private val onTaskClick: (
        Task
    ) -> Unit
) : RecyclerView.Adapter<MyTaskAdapter.TaskViewHolder>() {

    private val tasks =
        mutableListOf<Task>()

    fun submitList(
        newTasks: List<Task>
    ) {

        tasks.clear()

        tasks.addAll(newTasks)

        notifyDataSetChanged()
    }

    inner class TaskViewHolder(
        private val binding: ItemMyTaskBinding
    ) : RecyclerView.ViewHolder(
        binding.root
    ) {

        fun bind(task: Task) {

            binding.tvTitle.text =
                task.title

            binding.tvDescription.text =
                if (task.description.isBlank()) {
                    "No description"
                } else {
                    task.description
                }

            binding.tvPriority.text =
                "Priority: ${task.priority}"

            binding.tvFrequency.text =
                task.frequency.replace(
                    "_",
                    " "
                )

            binding.tvDueDate.text =
                if (task.dueDate != null) {

                    val format =
                        SimpleDateFormat(
                            "dd MMM yyyy",
                            Locale.getDefault()
                        )

                    "Due: ${
                        format.format(
                            Date(task.dueDate)
                        )
                    }"

                } else {
                    "No due date"
                }

            setupStatusSpinner(task)

            binding.root.setOnClickListener {

                onTaskClick(task)
            }
        }

        private fun setupStatusSpinner(
            task: Task
        ) {

            val statuses = listOf(
                "TODO",
                "IN_PROGRESS",
                "COMPLETED"
            )

            val spinnerAdapter =
                ArrayAdapter(
                    binding.root.context,
                    android.R.layout
                        .simple_spinner_dropdown_item,
                    statuses
                )

            binding.spinnerStatus.onItemSelectedListener = null

            binding.spinnerStatus.adapter =
                spinnerAdapter

            val position =
                statuses.indexOf(task.status).coerceAtLeast(0)

            binding.spinnerStatus
                .setSelection(position, false)

            binding.spinnerStatus
                .setOnItemSelectedListener(
                    object :
                        android.widget.AdapterView
                        .OnItemSelectedListener {

                        override fun onItemSelected(
                            parent:
                            android.widget.AdapterView<*>?,
                            view: android.view.View?,
                            selectedPos: Int,
                            id: Long
                        ) {
                            val newStatus =
                                statuses[selectedPos]

                            if (
                                newStatus !=
                                task.status
                            ) {

                                onStatusChange(
                                    task,
                                    newStatus
                                )
                            }
                        }

                        override fun onNothingSelected(
                            parent:
                            android.widget.AdapterView<*>?
                        ) {
                        }
                    }
                )
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {

        val binding =
            ItemMyTaskBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ),
                parent,
                false
            )

        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int
    ) {

        holder.bind(
            tasks[position]
        )
    }

    override fun getItemCount(): Int {
        return tasks.size
    }
}