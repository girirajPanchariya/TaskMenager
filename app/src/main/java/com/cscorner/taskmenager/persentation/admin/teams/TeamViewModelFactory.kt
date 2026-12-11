
package com.cscorner.taskmenager.persentation.admin.teams

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cscorner.taskmenager.data.reposetory.TeamRepositroy

class TeamViewModelFactory(
    private val repository: TeamRepositroy
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(TeamViewModel::class.java)) {

            @Suppress("UNCHECKED_CAST")
            return TeamViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
