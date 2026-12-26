package com.cscorner.taskmenager.persentation.admin.task

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cscorner.taskmenager.data.local.entity.Task
import com.cscorner.taskmenager.data.reposetory.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TaskViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private val _createTaskResult =
        MutableLiveData<Result<Unit>>()

    val createTaskResult: LiveData<Result<Unit>> =
        _createTaskResult


    fun createTask(
        teamId: Int,
        title: String,
        description: String,
        memberIds: List<Int>,
        createdBy: Int,
        priority: String,
        frequency: String,
        dueDate: Long?
    ) {

        viewModelScope.launch {

            try {

                val tasks =
                    memberIds.map { userId ->

                        Task(
                            teamId = teamId,
                            title = title,
                            description = description,
                            assignedTo = userId,
                            createdBy = createdBy,
                            priority = priority,
                            frequency = frequency,
                            dueDate = dueDate
                        )
                    }


                repository.createTasks(
                    tasks
                )


                _createTaskResult.postValue(
                    Result.success(Unit)
                )

            } catch (e: Exception) {

                _createTaskResult.postValue(
                    Result.failure(e)
                )
            }
        }
    }


    fun getTeamTasks(
        teamId: Int
    ): Flow<List<Task>> {

        return repository.getTeamTasks(
            teamId
        )
    }


    fun getTasksByCreator(
        adminId: Int
    ): Flow<List<Task>> {

        return repository.getTasksByCreator(
            adminId
        )
    }


    fun getAllTasks(): Flow<List<Task>> {

        return repository.getAllTasks()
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


    fun deleteTask(
        taskId: Int
    ) {

        viewModelScope.launch {

            repository.deleteTask(
                taskId
            )
        }
    }
}