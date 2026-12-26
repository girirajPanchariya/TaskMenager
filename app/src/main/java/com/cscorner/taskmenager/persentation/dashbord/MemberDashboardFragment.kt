package com.cscorner.taskmenager.persentation.dashbord

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.cscorner.taskmenager.R
import com.cscorner.taskmenager.databinding.FragmentMemberDashboardBinding
import com.cscorner.taskmenager.perference.SessionManager
import com.cscorner.taskmenager.persentation.auth.LoginActivity
import com.cscorner.teamtask.data.local.AppDatabase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar

class MemberDashboardFragment : Fragment() {

    private var _binding: FragmentMemberDashboardBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMemberDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        showUser()
        observeTaskCounts()
        setupClicks()
    }

    private fun showUser() {
        val name = sessionManager.getName().ifBlank { "Member" }
        binding.tvUserName.text = name
        binding.tvWelcome.text = "Good Morning 👋"
    }

    private fun observeTaskCounts() {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        val database = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            database.TaskDao().getUserTasks(userId).collectLatest { tasks ->
                val startOfDay = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                val endOfDay = startOfDay + 24L * 60L * 60L * 1000L

                val todayCount = tasks.count { task ->
                    task.frequency.equals("DAILY", ignoreCase = true) ||
                        (task.dueDate != null && task.dueDate in startOfDay until endOfDay) ||
                        (task.dueDate == null && task.createdAt in startOfDay until endOfDay)
                }
                val completedCount = tasks.count { it.status == "COMPLETED" }

                binding.tvTaskCount.text =
                    if (tasks.size == 1) "1 Task" else "${tasks.size} Tasks"
                binding.tvTodayCount.text = todayCount.toString()
                binding.tvCompletedCount.text = completedCount.toString()
            }
        }
    }

    private fun setupClicks() {
        binding.cardMyTasks.setOnClickListener {
            findNavController().navigate(R.id.myTasksFragment)
        }

        binding.cardToday.setOnClickListener {
            val bundle = Bundle().apply {
                putString("filter", "TODAY")
            }
            findNavController().navigate(R.id.myTasksFragment, bundle)
        }

        binding.cardCompleted.setOnClickListener {
            val bundle = Bundle().apply {
                putString("filter", "COMPLETED")
            }
            findNavController().navigate(R.id.myTasksFragment, bundle)
        }

        binding.logout.setOnClickListener {
            sessionManager.logout()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
