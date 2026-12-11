package com.cscorner.taskmenager.persentation.admin.task

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.cscorner.taskmenager.data.local.entity.Task
import com.cscorner.taskmenager.data.reposetory.TaskRepository
import com.cscorner.taskmenager.databinding.FragmentTaskDetailsBinding
import com.cscorner.teamtask.data.local.AppDatabase

import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TaskDetailsFragment : Fragment() {

    private var _binding: FragmentTaskDetailsBinding? = null
    private val binding get() = _binding!!

    private var task: Task? = null

    private val viewModel: TaskViewModel by viewModels {

        val database =
            AppDatabase.getDatabase(requireContext())

        val repository =
            TaskRepository(database.TaskDao())

        TaskViewModelFactory(repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding =
            FragmentTaskDetailsBinding.inflate(
                inflater,
                container,
                false
            )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        setupStatusSpinner()

        val taskId =
            arguments?.getInt("taskId", -1) ?: -1

        if (taskId == -1) {
            Toast.makeText(
                requireContext(),
                "Task not found",
                Toast.LENGTH_SHORT
            ).show()

            findNavController().popBackStack()
            return
        }

        loadTask(taskId)

        binding.btnUpdateStatus.setOnClickListener {
            updateStatus()
        }

        binding.btnDeleteTask.setOnClickListener {
            showDeleteDialog()
        }
    }

    private fun setupStatusSpinner() {

        val statuses = listOf(
            "TODO",
            "IN_PROGRESS",
            "COMPLETED"
        )

        val adapter =
            ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                statuses
            )

        binding.spinnerStatus.adapter = adapter
    }

    private fun loadTask(taskId: Int) {

        lifecycleScope.launch {

            val database =
                AppDatabase.getDatabase(requireContext())

            val repository =
                TaskRepository(database.TaskDao())

            val result =
                repository.getTask(taskId)

            if (result == null) {

                Toast.makeText(
                    requireContext(),
                    "Task not found",
                    Toast.LENGTH_SHORT
                ).show()

                findNavController().popBackStack()

                return@launch
            }

            task = result

            showTask(result)
        }
    }

    private fun showTask(task: Task) {

        binding.tvTaskTitle.text =
            task.title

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

        binding.tvDueDate.text =
            if (task.dueDate != null) {

                val format =
                    SimpleDateFormat(
                        "dd MMM yyyy",
                        Locale.getDefault()
                    )

                format.format(
                    Date(task.dueDate)
                )

            } else {
                "No due date"
            }

        val statusPosition =
            when (task.status) {
                "TODO" -> 0
                "IN_PROGRESS" -> 1
                "COMPLETED" -> 2
                else -> 0
            }

        binding.spinnerStatus.setSelection(
            statusPosition
        )
    }

    private fun updateStatus() {

        val currentTask =
            task ?: return

        val status =
            binding.spinnerStatus
                .selectedItem
                .toString()

        viewModel.updateStatus(
            currentTask.id,
            status
        )

        Toast.makeText(
            requireContext(),
            "Status updated",
            Toast.LENGTH_SHORT
        ).show()

        findNavController().popBackStack()
    }

    private fun showDeleteDialog() {

        val currentTask =
            task ?: return

        AlertDialog.Builder(requireContext())
            .setTitle("Delete Task")
            .setMessage(
                "Are you sure you want to delete this task?"
            )
            .setNegativeButton(
                "Cancel",
                null
            )
            .setPositiveButton(
                "Delete"
            ) { _, _ ->

                viewModel.deleteTask(
                    currentTask.id
                )

                Toast.makeText(
                    requireContext(),
                    "Task deleted",
                    Toast.LENGTH_SHORT
                ).show()

                findNavController().popBackStack()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}