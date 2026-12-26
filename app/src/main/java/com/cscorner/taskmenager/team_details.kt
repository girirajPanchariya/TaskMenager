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
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TeamDetailsFragment : Fragment(R.layout.fragment_team_details) {

    private var _binding: FragmentTeamDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TeamViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = TeamRepositroy(database.teamDao())
        TeamViewModelFactory(repository)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentTeamDetailsBinding.bind(view)

        val teamId = arguments?.getInt("teamId", -1) ?: -1
        if (teamId == -1) return

        loadTeam(teamId)
        observeMemberCount(teamId)

        val teamBundle = Bundle().apply {
            putInt("teamId", teamId)
        }

        binding.cardMembers.setOnClickListener {
            findNavController().navigate(R.id.memberListFragment, teamBundle)
        }

        binding.btnAddMember.setOnClickListener {
            findNavController().navigate(R.id.addMemberFragment, teamBundle)
        }

        binding.btnAssignTask.setOnClickListener {
            findNavController().navigate(R.id.createTaskFragment, teamBundle)
        }

        binding.btnViewTasks.setOnClickListener {
            findNavController().navigate(R.id.taskListFragment, teamBundle)
        }
    }

    private fun loadTeam(teamId: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            val team = viewModel.getTeamById(teamId)
            if (team != null) {
                binding.tvTeamName.text = team.teamName
                binding.tvDescription.text = team.teamDescription
            }
        }
    }

    private fun observeMemberCount(teamId: Int) {
        val database = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            database.TeamMemberDao().getTeamUsers(teamId).collectLatest { members ->
                val label = if (members.size == 1) "1 Member" else "${members.size} Members"
                binding.tvMemberCount.text = "$label (Tap to manage)"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
