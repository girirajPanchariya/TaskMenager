package com.cscorner.taskmenager.persentation.admin.members

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.cscorner.taskmenager.data.reposetory.MemberReposotory
import com.cscorner.taskmenager.databinding.FragmentMemberDetailsBinding
import com.cscorner.teamtask.data.local.AppDatabase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MemberDetailsFragment : Fragment() {

    private var _binding:
            FragmentMemberDetailsBinding? = null

    private val binding
        get() = _binding!!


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
            FragmentMemberDetailsBinding.inflate(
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

        val userId =
            arguments?.getInt(
                "userId"
            ) ?: -1


        if (
            teamId == -1 ||
            userId == -1
        ) {

            Toast.makeText(
                requireContext(),
                "Invalid member",
                Toast.LENGTH_SHORT
            ).show()

            return
        }


        loadMember(
            teamId,
            userId
        )
    }


    private fun loadMember(
        teamId: Int,
        userId: Int
    ) {

        viewLifecycleOwner.lifecycleScope
            .launch {

                val members =
                    viewModel
                        .getTeamMember(teamId)
                        .first()


                val user =
                    members.find {
                        it.id == userId
                    }


                user?.let {

                    binding.tvName.text =
                        it.name

                    binding.tvEmail.text =
                        it.email

                    binding.tvRole.text =
                        it.role

                    binding.tvAvatar.text =
                        it.name
                            .firstOrNull()
                            ?.uppercase()
                            ?: "U"
                }
            }
    }


    override fun onDestroyView() {

        super.onDestroyView()

        _binding = null
    }
}