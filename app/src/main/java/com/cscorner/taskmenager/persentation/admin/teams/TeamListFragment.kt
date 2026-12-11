        package com.cscorner.teamtask.presentation.admin.teams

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
        import com.cscorner.taskmenager.data.reposetory.TeamRepositroy
        import com.cscorner.taskmenager.databinding.FragmentTeamListBinding
        import com.cscorner.taskmenager.perference.SessionManager
        import com.cscorner.taskmenager.persentation.admin.teams.TeamViewModel
        import com.cscorner.taskmenager.persentation.admin.teams.TeamViewModelFactory
        import com.cscorner.taskmenager.persentation.comon.adapters.TeamAdapter
        import com.cscorner.teamtask.data.local.AppDatabase
        import com.cscorner.taskmenager.R


        import kotlinx.coroutines.launch

        class TeamListFragment : Fragment() {

            private var _binding: FragmentTeamListBinding? = null

            private val binding
                get() = _binding!!


            private lateinit var sessionManager: SessionManager

            private lateinit var adapter: TeamAdapter


            private val viewModel: TeamViewModel by viewModels {

                val database =
                    AppDatabase.getDatabase(requireContext())

                val repository =
                    TeamRepositroy(database.teamDao())

                TeamViewModelFactory(repository)
            }


            override fun onCreateView(
                inflater: LayoutInflater,
                container: ViewGroup?,
                savedInstanceState: Bundle?
            ): View {

                _binding =
                    FragmentTeamListBinding.inflate(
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

                super.onViewCreated(view, savedInstanceState)

                sessionManager =
                    SessionManager(requireContext())

                setupRecyclerView()

                setupButtons()

                observeTeams()
            }




            private fun setupRecyclerView() {
                    adapter = TeamAdapter{team ->
                        val bundle = Bundle()
                        bundle.putInt(
                            "teamId",
                            team.id
                        )
                        findNavController().navigate(
                            R.id.teamDetailsFragment,
                            bundle
                        )
                    }
                binding.recyclerTeams.layoutManager = LinearLayoutManager(requireContext())
                binding.recyclerTeams.adapter = adapter
            }
            private fun setupButtons() {
                binding.btnAddTeam.setOnClickListener {
                    findNavController().navigate(
                        R.id.createTeamFragment
                    )
                }
            }

            private fun observeTeams() {

                val userId = sessionManager.getUserId()

                if (userId == -1) {
                    Toast.makeText(
                        requireContext(),
                        "User session expired",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                viewLifecycleOwner.lifecycleScope.launch {

                    viewModel.getTeam(userId).collect { teams ->

                        // IMPORTANT: Send database data to RecyclerView
                        adapter.submitList(teams)

                        if (teams.isEmpty()) {

                            binding.tvEmpty.visibility = View.VISIBLE
                            binding.recyclerTeams.visibility = View.GONE

                        } else {

                            binding.tvEmpty.visibility = View.GONE
                            binding.recyclerTeams.visibility = View.VISIBLE
                        }
                    }
                }
            }


            override fun onDestroyView() {

                super.onDestroyView()

                _binding = null
            }
        }