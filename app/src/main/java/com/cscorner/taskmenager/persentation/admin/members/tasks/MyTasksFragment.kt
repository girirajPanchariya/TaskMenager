package com.cscorner.taskmenager.persentation.admin.members.tasks

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.cscorner.taskmenager.data.local.entity.Task
import com.cscorner.taskmenager.data.reposetory.TaskRepository
import com.cscorner.taskmenager.databinding.FragmentMyTasksBinding
import com.cscorner.teamtask.data.local.AppDatabase

import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MyTasksFragment : Fragment() {

    private var _binding:
            FragmentMyTasksBinding? = null

    private val binding
        get() = _binding!!

    private lateinit var adapter:
            MyTaskAdapter

    private var allTasks:
            List<Task> = emptyList()

    private var currentFilter =
        "ALL"

    private val viewModel:
            MemberTaskViewModel by viewModels {

        val database =
            AppDatabase.getDatabase(
                requireContext()
            )

        val repository =
            TaskRepository(
                database.TaskDao()
            )

        MemberTaskViewModelFactory(
            repository
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding =
            FragmentMyTasksBinding.inflate(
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

        super.onViewCreated(
            view,
            savedInstanceState
        )

        setupRecyclerView()

        setupFilters()

        /*
         * TEMPORARY USER ID
         *
         * Later SessionManager से
         * actual logged-in user ID लेंगे.
         */
        val userId = 2

        observeTasks(userId)
    }

    private fun setupRecyclerView() {

        adapter = MyTaskAdapter(

            onStatusChange = {
                    task,
                    status ->

                viewModel.updateStatus(
                    task.id,
                    status
                )

                Toast.makeText(
                    requireContext(),
                    "Status updated",
                    Toast.LENGTH_SHORT
                ).show()
            },

            onTaskClick = { task ->

                // Later Task Details
                Toast.makeText(
                    requireContext(),
                    task.title,
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        binding.recyclerTasks.layoutManager =
            LinearLayoutManager(
                requireContext()
            )

        binding.recyclerTasks.adapter =
            adapter
    }

    private fun setupFilters() {

        binding.btnAll.setOnClickListener {
            currentFilter = "ALL"
            applyFilter()
        }

        binding.btnToday.setOnClickListener {
            currentFilter = "TODAY"
            applyFilter()
        }

        binding.btnWeek.setOnClickListener {
            currentFilter = "WEEK"
            applyFilter()
        }

        binding.btnMonth.setOnClickListener {
            currentFilter = "MONTH"
            applyFilter()
        }

        binding.btnCompleted.setOnClickListener {
            currentFilter = "COMPLETED"
            applyFilter()
        }
    }

    private fun observeTasks(
        userId: Int
    ) {

        viewLifecycleOwner
            .lifecycleScope
            .launch {

                viewModel
                    .getMyTasks(userId)
                    .collectLatest { tasks ->

                        allTasks = tasks

                        applyFilter()
                    }
            }
    }

    private fun applyFilter() {

        val filteredTasks =
            when (currentFilter) {

                "COMPLETED" -> {
                    allTasks.filter {
                        it.status ==
                                "COMPLETED"
                    }
                }

                else -> allTasks
            }

        adapter.submitList(
            filteredTasks
        )

        if (filteredTasks.isEmpty()) {

            binding.tvEmpty.visibility =
                View.VISIBLE

            binding.recyclerTasks.visibility =
                View.GONE

        } else {

            binding.tvEmpty.visibility =
                View.GONE

            binding.recyclerTasks.visibility =
                View.VISIBLE
        }
    }

    override fun onDestroyView() {

        super.onDestroyView()

        _binding = null
    }
}