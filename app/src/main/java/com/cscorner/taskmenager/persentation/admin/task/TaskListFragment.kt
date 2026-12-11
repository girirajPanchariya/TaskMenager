package com.cscorner.taskmenager.persentation.admin.task

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.cscorner.taskmenager.data.reposetory.TaskRepository
import com.cscorner.taskmenager.databinding.FragmentTaskListBinding
import com.cscorner.teamtask.data.local.AppDatabase

import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TaskListFragment : Fragment() {

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: TaskAdapter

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

        _binding = FragmentTaskListBinding.inflate(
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

        setupRecyclerView()

        val teamId =
            arguments?.getInt("teamId", -1) ?: -1

        if (teamId == -1) {
            Toast.makeText(
                requireContext(),
                "Team not found",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        observeTasks(teamId)
    }

    private fun setupRecyclerView() {

        adapter = TaskAdapter(

            onTaskClick = { task ->

                val bundle = Bundle()

                bundle.putInt(
                    "taskId",
                    task.id
                )

                // Next step:
                // findNavController()
                //     .navigate(
                //         R.id.taskDetailsFragment,
                //         bundle
                //     )
            },

            onDeleteClick = { task ->

                showDeleteDialog(task.id)
            }
        )

        binding.recyclerTasks.layoutManager =
            LinearLayoutManager(requireContext())

        binding.recyclerTasks.adapter =
            adapter
    }

    private fun observeTasks(teamId: Int) {

        viewLifecycleOwner.lifecycleScope.launch {

            viewModel
                .getTeamTasks(teamId)
                .collectLatest { tasks ->

                    adapter.submitList(tasks)

                    binding.tvTaskCount.text =
                        "${tasks.size} Tasks"

                    if (tasks.isEmpty()) {

                        binding.tvEmptyTasks.visibility =
                            View.VISIBLE

                        binding.recyclerTasks.visibility =
                            View.GONE

                    } else {

                        binding.tvEmptyTasks.visibility =
                            View.GONE

                        binding.recyclerTasks.visibility =
                            View.VISIBLE
                    }
                }
        }
    }

    private fun showDeleteDialog(taskId: Int) {

        AlertDialog.Builder(requireContext())
            .setTitle("Delete Task")
            .setMessage(
                "Are you sure you want to delete this task?"
            )
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->

                viewModel.deleteTask(taskId)

                Toast.makeText(
                    requireContext(),
                    "Task deleted",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    override fun onDestroyView() {

        super.onDestroyView()

        _binding = null
    }
}