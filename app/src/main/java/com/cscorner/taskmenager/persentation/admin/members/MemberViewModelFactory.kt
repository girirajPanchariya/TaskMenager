package com.cscorner.taskmenager.persentation.admin.members

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cscorner.taskmenager.data.reposetory.MemberReposotory

class MemberViewModelFactory(
    private val repository: MemberReposotory
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                MemberViewModel::class.java
            )
        ) {

            @Suppress("UNCHECKED_CAST")
            return MemberViewModel(repository)
                    as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}