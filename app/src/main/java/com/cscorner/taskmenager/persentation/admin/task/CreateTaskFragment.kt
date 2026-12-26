package com.cscorner.taskmenager.persentation.admin.task

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.cscorner.teamtask.data.local.AppDatabase
import androidx.lifecycle.lifecycleScope
import com.cscorner.taskmenager.data.reposetory.MemberReposotory
import com.cscorner.taskmenager.data.reposetory.TaskRepository
import com.cscorner.taskmenager.databinding.FragmentCreateTaskBinding
import com.cscorner.taskmenager.perference.SessionManager
import kotlinx.coroutines.launch

class CreateTaskFragment : Fragment() {

    private var _binding:
            FragmentCreateTaskBinding? = null

    private val binding
        get() = _binding!!


    private lateinit var memberAdapter:
            TaskMemberAdapter


    private val selectedMembers =
        mutableSetOf<Int>()


    private val viewModel:
            TaskViewModel by viewModels {

        val database =
            AppDatabase.getDatabase(
                requireContext()
            )

        val repository =
            TaskRepository(
                database.TaskDao()
            )

        TaskViewModelFactory(
            repository
        )
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding =
            FragmentCreateTaskBinding.inflate(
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

        val teamId =
            arguments?.getInt(
                "teamId"
            ) ?: -1


        if (teamId == -1) {
            return
        }


        val database = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            val team = database.teamDao().getTeamById(teamId)
            binding.tvTeamName.text = team?.teamName ?: "Team #$teamId"
        }

        setupMemberList(
            teamId
        )


        setupCreateButton(
            teamId
        )


        observeCreateResult()
    }


    private fun setupMemberList(
        teamId: Int
    ) {

        memberAdapter =
            TaskMemberAdapter { user, checked ->

                if (checked) {

                    selectedMembers.add(
                        user.id
                    )

                } else {

                    selectedMembers.remove(
                        user.id
                    )
                }
            }


        binding.recyclerMembers.layoutManager =
            LinearLayoutManager(
                requireContext()
            )


        binding.recyclerMembers.adapter =
            memberAdapter


        viewLifecycleOwner.lifecycleScope
            .launch {

                val database =
                    AppDatabase.getDatabase(
                        requireContext()
                    )

                val repository =
                    MemberReposotory(
                        database.TeamMemberDao()
                    )


                repository
                    .getTeamMember(teamId)
                    .collect { users ->

                        memberAdapter
                            .submitList(users)
                    }
            }
    }


    private fun setupCreateButton(
        teamId: Int
    ) {

        binding.btnCreateTask
            .setOnClickListener {

                createTask(
                    teamId
                )
            }
    }


    private fun createTask(
        teamId: Int
    ) {

        val title =
            binding.etTaskTitle
                .text
                ?.toString()
                ?.trim()
                ?: ""


        val description =
            binding.etDescription
                .text
                ?.toString()
                ?.trim()
                ?: ""


        if (title.isEmpty()) {

            binding.etTaskTitle.error =
                "Enter task title"

            return
        }


        if (selectedMembers.isEmpty()) {

            Toast.makeText(
                requireContext(),
                "Select at least one member",
                Toast.LENGTH_SHORT
            ).show()

            return
        }


        val priority =
            when {

                binding.radioLow.isChecked ->
                    "LOW"

                binding.radioHigh.isChecked ->
                    "HIGH"

                else ->
                    "MEDIUM"
            }


        val frequency =
            binding.spinnerFrequency
                .selectedItem
                .toString()
                .replace(
                    " ",
                    "_"
                )


        val sessionManager = SessionManager(requireContext())
        val adminId = sessionManager.getUserId()

        if (adminId == -1) {
            Toast.makeText(
                requireContext(),
                "Session expired. Please login again.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        binding.btnCreateTask.isEnabled = false

        viewModel.createTask(

            teamId = teamId,

            title = title,

            description = description,

            memberIds =
                selectedMembers.toList(),

            createdBy = adminId,

            priority = priority,

            frequency = frequency,

            dueDate = null
        )
    }


    private fun observeCreateResult() {

        viewModel.createTaskResult
            .observe(
                viewLifecycleOwner
            ) { result ->

                binding.btnCreateTask.isEnabled = true

                result.onSuccess {

                    Toast.makeText(
                        requireContext(),
                        "Task assigned successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    findNavController()
                        .popBackStack()
                }


                result.onFailure { error ->

                    Toast.makeText(
                        requireContext(),
                        error.message
                            ?: "Task creation failed",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }


    override fun onDestroyView() {

        super.onDestroyView()

        _binding = null
    }
}