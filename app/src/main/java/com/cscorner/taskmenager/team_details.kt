
package com.cscorner.teamtask.presentation.admin.teams

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController

import com.cscorner.taskmenager.R
import com.cscorner.taskmenager.data.reposetory.TeamRepositroy
import com.cscorner.taskmenager.databinding.FragmentTeamDetailsBinding
import com.cscorner.taskmenager.persentation.admin.teams.TeamViewModel
import com.cscorner.taskmenager.persentation.admin.teams.TeamViewModelFactory
import com.cscorner.teamtask.data.local.AppDatabase

import kotlinx.coroutines.launch

class TeamDetailsFragment : Fragment(R.layout.fragment_team_details) {

    private var _binding: FragmentTeamDetailsBinding? = null

    private val binding
        get() = _binding!!

    private val viewModel: TeamViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = TeamRepositroy(database.teamDao())
        TeamViewModelFactory(repository)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentTeamDetailsBinding.bind(view)

        val teamId = arguments?.getInt("teamId", -1) ?: -1

        if (teamId == -1) return

        loadTeam(teamId)

        binding.btnAssignTask.setOnClickListener {

            val bundle = Bundle().apply {
                putInt("teamId", teamId)
            }

            findNavController().navigate(
                R.id.createTaskFragment,
                bundle
            )
        }
    }

    private fun loadTeam(teamId: Int) {

        viewLifecycleOwner.lifecycleScope.launch {

            val team = viewModel.getTeamById(teamId)

            if (team != null) {

                binding.tvTeamName.text = team.teamName

                binding.tvDescription.text = team.teamDescription

                binding.tvMemberCount.text =
                    "Members will be shown here"

            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
