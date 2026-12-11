
package com.cscorner.taskmenager.persentation.admin.members

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cscorner.taskmenager.data.local.entity.User
import com.cscorner.taskmenager.data.reposetory.MemberReposotory
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class MemberViewModel(
    private val repository: MemberReposotory
) : ViewModel() {

    private val _availableUsers =
        MutableLiveData<List<User>>()

    val availableUsers: LiveData<List<User>>
        get() = _availableUsers

    private val _addMemberResult =
        MutableLiveData<Result<Long>>()

    val addMemberResult: LiveData<Result<Long>>
        get() = _addMemberResult

    private val _removeMemberResult =
        MutableLiveData<Result<Unit>>()

    val removeMemberResult: LiveData<Result<Unit>>
        get() = _removeMemberResult

    fun getTeamMember(teamId: Int) =
        repository.getTeamMember(teamId)

    // IMPORTANT: Collect Flow and update LiveData
    fun getAvailableMembers(teamId: Int) {
        viewModelScope.launch {
            repository.getAvailableMembers(teamId).collect { users ->
                _availableUsers.postValue(users)
            }
        }
    }

    fun addMember(teamId: Int, userId: Int) {
        viewModelScope.launch {
            val result = repository.addMember(teamId, userId)
            _addMemberResult.postValue(result)
        }
    }

    fun removeMember(teamId: Int, userId: Int) {
        viewModelScope.launch {
            val result = repository.removeMember(teamId, userId)
            _removeMemberResult.postValue(result)
        }
    }
}
