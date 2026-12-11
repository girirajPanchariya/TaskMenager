package com.cscorner.taskmenager.persentation.admin.members

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.cscorner.taskmenager.R
import com.cscorner.taskmenager.data.local.entity.User
import com.cscorner.taskmenager.data.reposetory.MemberReposotory
import com.cscorner.taskmenager.databinding.FragmentMemberListBinding
import com.cscorner.teamtask.data.local.AppDatabase

import kotlinx.coroutines.launch

class MemberListFragment : Fragment() {

    private var _binding:
            FragmentMemberListBinding? = null

    private val binding
        get() = _binding!!


    private lateinit var adapter:
            MemberAdapter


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
            FragmentMemberListBinding.inflate(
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

            Toast.makeText(
                requireContext(),
                "Invalid team",
                Toast.LENGTH_SHORT
            ).show()

            return
        }


        setupRecyclerView(
            teamId
        )

        setupAddButton(
            teamId
        )

        observeMembers(
            teamId
        )
    }


    private fun setupRecyclerView(
        teamId: Int
    ) {

        adapter = MemberAdapter(

            onMemberClick = { user ->

                val bundle =
                    Bundle()

                bundle.putInt(
                    "teamId",
                    teamId
                )

                bundle.putInt(
                    "userId",
                    user.id
                )

                findNavController()
                    .navigate(
                        R.id.memberDetailsFragment,
                        bundle
                    )
            },


            onMoreClick = { user ->

                showMemberMenu(
                    teamId,
                    user
                )
            }
        )


        binding.recyclerMembers.layoutManager =
            LinearLayoutManager(
                requireContext()
            )


        binding.recyclerMembers.adapter =
            adapter
    }


    private fun setupAddButton(
        teamId: Int
    ) {

        binding.btnAddMember
            .setOnClickListener {

                val bundle =
                    Bundle()

                bundle.putInt(
                    "teamId",
                    teamId
                )

                findNavController()
                    .navigate(
                        R.id.addMemberFragment,
                        bundle
                    )
            }
    }


    private fun observeMembers(
        teamId: Int
    ) {

        viewLifecycleOwner
            .lifecycleScope
            .launch {

                viewModel
                    .getTeamMember(
                        teamId
                    )
                    .collect { members ->

                        adapter.submitList(
                            members
                        )


                        if (members.isEmpty()) {

                            binding.tvEmpty.visibility =
                                View.VISIBLE

                            binding.recyclerMembers.visibility =
                                View.GONE

                        } else {

                            binding.tvEmpty.visibility =
                                View.GONE

                            binding.recyclerMembers.visibility =
                                View.VISIBLE
                        }
                    }
            }
    }


    private fun showMemberMenu(
        teamId: Int,
        user: User
    ) {

        val popup =
            PopupMenu(
                requireContext(),
                binding.root
            )


        popup.menu.add(
            "Remove Member"
        )


        popup.setOnMenuItemClickListener {

            viewModel.removeMember(
                teamId = teamId,
                userId = user.id
            )

            Toast.makeText(
                requireContext(),
                "${user.name} removed",
                Toast.LENGTH_SHORT
            ).show()

            true
        }


        popup.show()
    }


    override fun onDestroyView() {

        super.onDestroyView()

        _binding = null
    }
}