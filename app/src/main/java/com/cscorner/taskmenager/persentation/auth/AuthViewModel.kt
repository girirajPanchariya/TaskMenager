package com.cscorner.taskmenager.persentation.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cscorner.taskmenager.data.local.entity.User
import com.cscorner.taskmenager.data.reposetory.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository
): ViewModel() {
        private val _registerResult = MutableLiveData<Result<Long>>()
        val registerResutl: LiveData<Result<Long>> = _registerResult

    private val _loginResult = MutableLiveData<Result<User>>()
    val loginResutl: LiveData<Result<User>> = _loginResult


    fun register(
        name: String,
        email: String,
        password: String,
        role: String
    ){
        viewModelScope.launch {
            val  result = repository.registerUser(
                name = name,
                email = email,
                password = password,
                role = role
            )
            _registerResult.postValue(result)
        }
    }

    fun login(email: String,password: String){

        viewModelScope.launch {
            val result = repository.loginUser(
                email = email,
                password = password
            )
            _loginResult.postValue(result)
        }
    }

}