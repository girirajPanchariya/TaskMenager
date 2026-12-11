package com.cscorner.taskmenager.persentation.admin.members

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.cscorner.taskmenager.data.local.entity.User
import com.cscorner.taskmenager.data.reposetory.MemberReposotory
import com.cscorner.taskmenager.databinding.FragmentAddMemberBinding
import com.cscorner.teamtask.data.local.AppDatabase


class AddMemberFragment : Fragment() {

    private var _binding:
            FragmentAddMemberBinding? = null

    private val binding
        get() = _binding!!


    private lateinit var adapter:
            AvailableUserAdapter


    private val viewModel:
            MemberViewModel by viewModels {

        val database =
            AppDatabase.getDatabase(
                requireContext()
            )

        val repository =
            MemberReposotory(
                database.TeamMemberDao()
            )

        MemberViewModelFactory(
            repository
        )
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding =
            FragmentAddMemberBinding.inflate(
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


        setupRecyclerView()

        observeUsers()

        observeAddResult()

        viewModel.getAvailableMembers(
            teamId
        )
    }


    private fun setupRecyclerView() {

        adapter =
            AvailableUserAdapter { user ->

                addUser(user)
            }


        binding.recyclerUsers.layoutManager =
            LinearLayoutManager(
                requireContext()
            )


        binding.recyclerUsers.adapter =
            adapter
    }


    private fun addUser(
        user: User
    ) {

        val teamId =
            arguments?.getInt(
                "teamId"
            ) ?: -1


        viewModel.addMember(
            teamId = teamId,
            userId = user.id
        )
    }


    private fun observeUsers() {

        viewModel.availableUsers
            .observe(
                viewLifecycleOwner
            ) { users ->

                adapter.submitList(
                    users
                )


                if (users.isEmpty()) {

                    binding.tvEmpty.visibility =
                        View.VISIBLE

                    binding.recyclerUsers.visibility =
                        View.GONE

                } else {

                    binding.tvEmpty.visibility =
                        View.GONE

                    binding.recyclerUsers.visibility =
                        View.VISIBLE
                }
            }
    }


    private fun observeAddResult() {

        viewModel.addMemberResult
            .observe(
                viewLifecycleOwner
            ) { result ->

                result.onSuccess {

                    Toast.makeText(
                        requireContext(),
                        "Member added successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    findNavController()
                        .popBackStack()
                }


                result.onFailure { error ->

                    Toast.makeText(
                        requireContext(),
                        error.message
                            ?: "Unable to add member",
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