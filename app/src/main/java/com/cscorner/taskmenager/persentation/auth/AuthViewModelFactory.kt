package com.cscorner.taskmenager.persentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cscorner.taskmenager.data.reposetory.AuthRepository

class AuthViewModelFactory(
    private val repository: AuthRepository
): ViewModelProvider.Factory {
    override fun <T : ViewModel>create(
        modelClass: Class<T>
    ):T{
        if(modelClass.isAssignableFrom(AuthViewModel::class.java)){
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(repository) as T
        }
        throw IllegalArgumentException(
            "Unkown ViewModel Class"
        )
    }

}