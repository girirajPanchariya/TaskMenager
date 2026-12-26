package com.cscorner.taskmenager.persentation.admin.members

import android.app.AlertDialog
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
import com.cscorner.taskmenager.data.local.entity.User
import com.cscorner.taskmenager.data.reposetory.MemberReposotory
import com.cscorner.taskmenager.databinding.FragmentMemberListBinding
import com.cscorner.teamtask.data.local.AppDatabase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MemberListFragment : Fragment() {

    private var _binding: FragmentMemberListBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: MemberAdapter

    private val viewModel: MemberViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = MemberReposotory(database.TeamMemberDao())
        MemberViewModelFactory(repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMemberListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val teamId = arguments?.getInt("teamId", -1) ?: -1

        setupRecyclerView(teamId)
        setupHeaderAndButton(teamId)
        observeMembers(teamId)
    }

    private fun setupRecyclerView(teamId: Int) {
        adapter = MemberAdapter(
            onMemberClick = { user ->
                val bundle = Bundle().apply {
                    putInt("teamId", teamId)
                    putInt("userId", user.id)
                }
                findNavController().navigate(R.id.memberDetailsFragment, bundle)
            },
            onMoreClick = { user ->
                if (teamId != -1) {
                    showRemoveDialog(teamId, user)
                } else {
                    val bundle = Bundle().apply {
                        putInt("teamId", -1)
                        putInt("userId", user.id)
                    }
                    findNavController().navigate(R.id.memberDetailsFragment, bundle)
                }
            }
        )

        binding.recyclerMembers.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerMembers.adapter = adapter
    }

    private fun setupHeaderAndButton(teamId: Int) {
        if (teamId == -1) {
            binding.tvTitle.text = "All Members"
            binding.tvTeamName.text = "Registered member accounts"
            binding.btnAddMember.visibility = View.GONE
            binding.tvEmpty.text = "No members registered yet"
        } else {
            val database = AppDatabase.getDatabase(requireContext())
            viewLifecycleOwner.lifecycleScope.launch {
                val team = database.teamDao().getTeamById(teamId)
                binding.tvTeamName.text = team?.teamName ?: "Team #$teamId"
            }
            binding.btnAddMember.visibility = View.VISIBLE
            binding.btnAddMember.setOnClickListener {
                val bundle = Bundle().apply {
                    putInt("teamId", teamId)
                }
                findNavController().navigate(R.id.addMemberFragment, bundle)
            }
        }
    }

    private fun observeMembers(teamId: Int) {
        val database = AppDatabase.getDatabase(requireContext())
        val membersFlow = if (teamId != -1) {
            viewModel.getTeamMember(teamId)
        } else {
            database.userDao().getAllMembers()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            membersFlow.collectLatest { members ->
                adapter.submitList(members)

                if (members.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.recyclerMembers.visibility = View.GONE
                } else {
                    binding.tvEmpty.visibility = View.GONE
                    binding.recyclerMembers.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun showRemoveDialog(teamId: Int, user: User) {
        AlertDialog.Builder(requireContext())
            .setTitle("Remove Member")
            .setMessage("Remove ${user.name} from this team?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Remove") { _, _ ->
                viewModel.removeMember(teamId = teamId, userId = user.id)
                Toast.makeText(requireContext(), "${user.name} removed", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
