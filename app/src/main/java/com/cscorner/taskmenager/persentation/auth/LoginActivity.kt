package com.cscorner.taskmenager.persentation.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity

import com.cscorner.taskmenager.data.reposetory.AuthRepository
import com.cscorner.taskmenager.databinding.ActivityLoginBinding
import com.cscorner.taskmenager.perference.SessionManager
import com.cscorner.taskmenager.persentation.dashbord.DashboardActivity
import com.cscorner.teamtask.data.local.AppDatabase

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager

    private val viewModel: AuthViewModel by viewModels {

        val database =
            AppDatabase.getDatabase(applicationContext)

        val repository =
            AuthRepository(database.userDao())

        AuthViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        checkExistingSession()

        setupClickListeners()

        observeLoginResult()
    }

    private fun checkExistingSession() {

        if (sessionManager.isLoggedIn()) {

            navigateBasedOnRole(
                sessionManager.getRole()
            )

        }
    }

    private fun setupClickListeners() {

        binding.btnLogin.setOnClickListener {
            loginUser()
        }

        binding.tvRegister.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    RegisterActivity::class.java
                )
            )
        }
    }

    private fun loginUser() {

        val email =
            binding.etEmail.text
                ?.toString()
                ?.trim()
                ?: ""

        val password =
            binding.etPassword.text
                ?.toString()
                ?: ""

        if (email.isEmpty()) {
            binding.etEmail.error = "Enter email"
            return
        }

        if (password.isEmpty()) {
            binding.etPassword.error = "Enter password"
            return
        }

        binding.btnLogin.isEnabled = false

        viewModel.login(
            email = email,
            password = password
        )
    }

    private fun observeLoginResult() {

        viewModel.loginResutl.observe(this) { result ->

            binding.btnLogin.isEnabled = true

            result.onSuccess { user ->

                // Save complete session
                sessionManager.saveSession(
                    userId = user.id,
                    name = user.name,
                    email = user.email,
                    role = user.role
                )

                Toast.makeText(
                    this,
                    "Welcome ${user.name}",
                    Toast.LENGTH_SHORT
                ).show()

                navigateBasedOnRole(user.role)
            }

            result.onFailure { error ->

                Toast.makeText(
                    this,
                    error.message ?: "Login failed",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun navigateBasedOnRole(role: String) {

        val intent = Intent(this, DashboardActivity::class.java)

        intent.putExtra("USER_ROLE", role)

        startActivity(intent)

        finish()
    }
}