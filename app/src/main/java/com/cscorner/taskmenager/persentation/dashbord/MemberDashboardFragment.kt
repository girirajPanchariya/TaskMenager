package com.cscorner.taskmenager.persentation.dashbord

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.cscorner.taskmenager.R
import com.cscorner.taskmenager.databinding.FragmentMemberDashboardBinding
import com.cscorner.taskmenager.perference.SessionManager
import com.cscorner.taskmenager.persentation.auth.LoginActivity


class MemberDashboardFragment : Fragment() {

    private var _binding:
            FragmentMemberDashboardBinding? = null

    private val binding
        get() = _binding!!

    private lateinit var sessionManager:
            SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding =
            FragmentMemberDashboardBinding.inflate(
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

        sessionManager =
            SessionManager(
                requireContext()
            )

        showUser()

        setupClicks()
    }

    private fun showUser() {

        val name =
            sessionManager.getName()

        binding.tvUserName.text =
            name

        binding.tvWelcome.text =
            "Good Morning 👋"
    }

    private fun setupClicks() {

        binding.cardMyTasks.setOnClickListener {

            findNavController().navigate(
                R.id.myTasksFragment
            )
        }

        binding.cardToday.setOnClickListener {

            val bundle = Bundle()

            bundle.putString(
                "filter",
                "TODAY"
            )

            findNavController().navigate(
                R.id.myTasksFragment,
                bundle
            )
        }

        binding.cardCompleted.setOnClickListener {

            val bundle = Bundle()

            bundle.putString(
                "filter",
                "COMPLETED"
            )

            findNavController().navigate(
                R.id.myTasksFragment,
                bundle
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