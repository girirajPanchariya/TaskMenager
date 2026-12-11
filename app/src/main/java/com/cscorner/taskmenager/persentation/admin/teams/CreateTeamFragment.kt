
package com.cscorner.taskmenager.persentation.admin.teams

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.cscorner.taskmenager.data.reposetory.TeamRepositroy
import com.cscorner.taskmenager.databinding.FragmentCreateTeamBinding
import com.cscorner.taskmenager.perference.SessionManager
import com.cscorner.teamtask.data.local.AppDatabase

class CreateTeamFragment : Fragment() {

    private var _binding: FragmentCreateTeamBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private val viewModel: TeamViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = TeamRepositroy(database.teamDao())

        TeamViewModelFactory(repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateTeamBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        setupClick()
        observerResult()
    }
    private fun setupClick(){
        binding.btnCreateTeam.setOnClickListener {
            createTeam()
        }
    }
    private fun createTeam(){
        val name = binding.etTeamName.text?.toString()?.trim()?:""
        val description = binding.etDescription.text?.toString()?.trim()?:""

        if(name.isEmpty()){
            binding.etTeamName.error = "Enter team name"
            return
        }
        if(description.isEmpty()){
            binding.etDescription.error = "Enter the Description"
            return
        }
        val userId = sessionManager.getUserId()

        if(userId  == -1){
            Toast.makeText(requireContext(),"Session Expinre", Toast.LENGTH_SHORT).show()
            Toast.makeText(
                requireContext(),
                "Team is created successfully: $name, $description",
                Toast.LENGTH_SHORT
            ).show()
        return
        }

        binding.btnCreateTeam.isEnabled = false

        viewModel.createTeam(
            teamName = name,
            teamDescription = description,
            createdBy = userId

        )


    }
    private fun observerResult(){
        viewModel.createTeamResult
            .observe(viewLifecycleOwner){result ->
                binding.btnCreateTeam.isEnabled = true

                result.onSuccess {
                    Toast.makeText(requireContext(),"Team created SuccessFully", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()

                }
                result.onFailure { error->
                    Toast.makeText(requireContext(),error.message?:"Unable to create team", Toast.LENGTH_SHORT).show()
                }

            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}
