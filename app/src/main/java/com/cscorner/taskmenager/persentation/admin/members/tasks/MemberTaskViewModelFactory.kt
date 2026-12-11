package com.cscorner.taskmenager.persentation.admin.members.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cscorner.taskmenager.data.reposetory.TaskRepository

class MemberTaskViewModelFactory(
    private val repository: TaskRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                MemberTaskViewModel::class.java
            )
        ) {

            @Suppress("UNCHECKED_CAST")

            return MemberTaskViewModel(
                repository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}