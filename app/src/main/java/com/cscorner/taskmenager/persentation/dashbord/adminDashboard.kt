package com.cscorner.taskmenager.persentation.dashbord

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.cscorner.taskmenager.R
import com.cscorner.taskmenager.databinding.FragmentAdminDashboardBinding
import com.cscorner.taskmenager.perference.SessionManager
import com.cscorner.taskmenager.persentation.auth.LoginActivity

class AdminDashboardFragment : Fragment() {

    private var _binding: FragmentAdminDashboardBinding? = null
    private val binding
        get() = _binding!!

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentAdminDashboardBinding.inflate(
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

        sessionManager = SessionManager(requireContext())

        setupUser()
        setupButtons()
    }

    private fun setupUser() {

        binding.tvWelcome.text =
            "Welcome, ${sessionManager.getName().ifBlank { "Admin" }}"

        binding.tvEmail.text =
            sessionManager.getEmail()

        binding.tvRole.text =
            sessionManager.getRole()
    }

    private fun setupButtons() {

        binding.btnManageTeams.setOnClickListener {

            findNavController().navigate(
                R.id.teamListFragment
            )
        }

        binding.btnManageMembers.setOnClickListener {

           findNavController().navigate(
               R.id.memberListFragment
           )
        }

        binding.btnManageTasks.setOnClickListener {

            findNavController().navigate(
                R.id.taskListFragment
            )
        }
        binding.logout.setOnClickListener {

            sessionManager.logout()

            val intent = Intent(requireContext(), LoginActivity::class.java)

            startActivity(intent)

            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}