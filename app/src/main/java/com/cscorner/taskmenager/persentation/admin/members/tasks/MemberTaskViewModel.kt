package com.cscorner.taskmenager.persentation.admin.members.tasks


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cscorner.taskmenager.data.local.entity.Task
import com.cscorner.taskmenager.data.reposetory.TaskRepository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MemberTaskViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    fun getMyTasks(userId: Int): Flow<List<Task>> {
        return repository.getUserTasks(userId)
    }

    fun updateStatus(
        taskId: Int,
        status: String
    ) {
        viewModelScope.launch {
            repository.updateTaskStatus(
                taskId,
                status
            )
        }
    }
}