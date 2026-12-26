package com.cscorner.taskmenager.persentation.admin.members.tasks

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.cscorner.taskmenager.R
import com.cscorner.taskmenager.data.local.entity.Task
import com.cscorner.taskmenager.data.reposetory.TaskRepository
import com.cscorner.taskmenager.databinding.FragmentMyTasksBinding
import com.cscorner.taskmenager.perference.SessionManager
import com.cscorner.teamtask.data.local.AppDatabase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar

class MyTasksFragment : Fragment() {

    private var _binding: FragmentMyTasksBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: MyTaskAdapter
    private lateinit var sessionManager: SessionManager

    private var allTasks: List<Task> = emptyList()
    private var currentFilter = "ALL"

    private val viewModel: MemberTaskViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = TaskRepository(database.TaskDao())
        MemberTaskViewModelFactory(repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyTasksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        currentFilter = arguments?.getString("filter") ?: "ALL"

        setupRecyclerView()
        setupFilters()

        val userId = sessionManager.getUserId()
        if (userId == -1) {
            Toast.makeText(
                requireContext(),
                "Session expired. Please login again.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        observeTasks(userId)
    }

    private fun setupRecyclerView() {
        adapter = MyTaskAdapter(
            onStatusChange = { task, status ->
                viewModel.updateStatus(task.id, status)
                Toast.makeText(requireContext(), "Status updated", Toast.LENGTH_SHORT).show()
            },
            onTaskClick = { task ->
                val bundle = Bundle().apply {
                    putInt("taskId", task.id)
                }
                findNavController().navigate(R.id.taskDetailsFragment, bundle)
            }
        )

        binding.recyclerTasks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerTasks.adapter = adapter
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

    private fun observeTasks(userId: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.getMyTasks(userId).collectLatest { tasks ->
                allTasks = tasks
                applyFilter()
            }
        }
    }

    private fun applyFilter() {
        val now = Calendar.getInstance()
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val endOfDay = startOfDay + 24L * 60L * 60L * 1000L

        val filteredTasks = when (currentFilter.uppercase()) {
            "COMPLETED" -> allTasks.filter { it.status == "COMPLETED" }
            "TODAY" -> allTasks.filter { task ->
                task.frequency.equals("DAILY", ignoreCase = true) ||
                    (task.dueDate != null && task.dueDate in startOfDay until endOfDay) ||
                    (task.dueDate == null && task.createdAt in startOfDay until endOfDay)
            }
            "WEEK" -> {
                val weekAgo = now.timeInMillis - 7L * 24L * 60L * 60L * 1000L
                val weekAhead = now.timeInMillis + 7L * 24L * 60L * 60L * 1000L
                allTasks.filter { task ->
                    task.frequency.equals("WEEKLY", ignoreCase = true) ||
                        task.frequency.equals("DAILY", ignoreCase = true) ||
                        (task.dueDate != null && task.dueDate in weekAgo..weekAhead) ||
                        (task.dueDate == null && task.createdAt >= weekAgo)
                }
            }
            "MONTH" -> {
                val monthAgo = now.timeInMillis - 30L * 24L * 60L * 60L * 1000L
                val monthAhead = now.timeInMillis + 30L * 24L * 60L * 60L * 1000L
                allTasks.filter { task ->
                    task.frequency.equals("MONTHLY", ignoreCase = true) ||
                        task.frequency.equals("WEEKLY", ignoreCase = true) ||
                        task.frequency.equals("DAILY", ignoreCase = true) ||
                        (task.dueDate != null && task.dueDate in monthAgo..monthAhead) ||
                        (task.dueDate == null && task.createdAt >= monthAgo)
                }
            }
            else -> allTasks
        }

        adapter.submitList(filteredTasks)

        if (filteredTasks.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.recyclerTasks.visibility = View.GONE
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.recyclerTasks.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
