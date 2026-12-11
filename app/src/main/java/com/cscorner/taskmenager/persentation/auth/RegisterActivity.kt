package com.cscorner.taskmenager.persentation.auth

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity

import com.cscorner.taskmenager.data.reposetory.AuthRepository
import com.cscorner.taskmenager.databinding.ActivityRegisterBinding
import com.cscorner.teamtask.data.local.AppDatabase

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    private val viewModel: AuthViewModel by viewModels{
      val database = AppDatabase.getDatabase(applicationContext)
        val repository = AuthRepository(
            database.userDao()
        )
        AuthViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

            binding  = ActivityRegisterBinding.inflate(layoutInflater)
            setContentView(binding.root)
            setupClickListeners()
            observerRegiterReuslt()

    }

    private fun setupClickListeners(){
        binding.btnRegister.setOnClickListener {
            registerUser()
        }
        binding.tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
    private fun registerUser(){
        val name  = binding.etName.text
            ?.toString()
            ?.trim()
            ?:""

        val email = binding.etEmail.text
            ?.toString()
            ?.trim()
            ?:""

        val password = binding.etPassword.text
            ?.toString()
            ?:""

        val confirmPassword = binding.etConfirmPassword.text
            ?.toString()
            ?:""

        if(name.isEmpty()){
            binding.etName.error = "Enter Your name"
            return
        }

        if (email.isEmpty()) {
            binding.etEmail.error = "Enter your email"
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()
        ) {
            binding.etEmail.error = "Enter a valid email"
            return
        }

        if (password.length<6){
            binding.etPassword.error = "password must content at least 6 characters"
            return
        }
        if (password != confirmPassword){
            binding.etConfirmPassword.error = "Passwords do not match"
        return
        }
        val role = if (binding.radioAdmin.isChecked){
            "ADMIN"
        }else{
            "MEMBER"
        }
        binding.btnRegister.isEnabled = false

        viewModel.register(
            name = name,
            email = email,
            password = password,
            role = role
        )


    }
    private fun observerRegiterReuslt(){
        viewModel.registerResutl.observe(this){result ->
            binding.btnRegister.isEnabled = true
            result.onSuccess {
                Toast.makeText(this,"Register Succesfull", Toast.LENGTH_SHORT).show()
                finish()
            }
            result.onFailure { error ->
                Toast.makeText(
                    this,error.message ?:"Register faild",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}

