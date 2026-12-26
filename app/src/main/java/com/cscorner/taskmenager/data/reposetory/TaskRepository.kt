package com.cscorner.taskmenager.data.reposetory

import com.cscorner.taskmenager.data.local.dao.TaskDao
import com.cscorner.taskmenager.data.local.entity.Task
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val TaskDeo: TaskDao
) {

    suspend fun createTask(task: Task): Result<Long>{
            return try {
                val id = TaskDeo.insertTask(task)
                Result.success(id)
            }catch (e: Exception){
                Result.failure(e)
            }
    }
    suspend fun createTasks(tasks: List<Task>): Result<Unit> {
        return try {
            val id = TaskDeo.insertTasks(tasks)
            Result.success(id)
        }catch (e: Exception){
            Result.failure(e)
        }
    }
    fun getTeamTasks(
        teamId: Int
    ): Flow<List<Task>> {

        return TaskDeo.getTeamTasks(
            teamId
        )
    }


    fun getAllTasks(): Flow<List<Task>> {

        return TaskDeo.getAllTasks()
    }


    fun getTasksByCreator(
        adminId: Int
    ): Flow<List<Task>> {

        return TaskDeo.getTasksByCreator(
            adminId
        )
    }


    fun getUserTasks(
        userId: Int
    ): Flow<List<Task>> {

        return TaskDeo.getUserTasks(
            userId
        )
    }


    suspend fun getTask(
        taskId: Int
    ): Task? {

        return TaskDeo.getTask(
            taskId
        )
    }


    suspend fun updateTaskStatus(
        taskId: Int,
        status: String
    ) {

        TaskDeo.updateTaskStatus(
            taskId,
            status
        )
    }


    suspend fun deleteTask(
        taskId: Int
    ) {

        TaskDeo.deleteTask(
            taskId
        )
    }
}