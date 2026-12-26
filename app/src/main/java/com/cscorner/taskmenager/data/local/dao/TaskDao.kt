package com.cscorner.taskmenager.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.cscorner.taskmenager.data.local.entity.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Insert
    suspend fun insertTask(
        task: Task
    ): Long


    @Insert
    suspend fun insertTasks(
        tasks: List<Task>
    )


    @Query(
        """
        SELECT *
        FROM tasks
        WHERE teamId = :teamId
        ORDER BY createdAt DESC
        """
    )
    fun getTeamTasks(
        teamId: Int
    ): Flow<List<Task>>


    @Query(
        """
        SELECT *
        FROM tasks
        ORDER BY createdAt DESC
        """
    )
    fun getAllTasks(): Flow<List<Task>>


    @Query(
        """
        SELECT *
        FROM tasks
        WHERE createdBy = :adminId
        ORDER BY createdAt DESC
        """
    )
    fun getTasksByCreator(
        adminId: Int
    ): Flow<List<Task>>


    @Query(
        """
        SELECT *
        FROM tasks
        WHERE assignedTo = :userId
        ORDER BY createdAt DESC
        """
    )
    fun getUserTasks(
        userId: Int
    ): Flow<List<Task>>


    @Query(
        """
        SELECT *
        FROM tasks
        WHERE id = :taskId
        LIMIT 1
        """
    )
    suspend fun getTask(
        taskId: Int
    ): Task?


    @Update
    suspend fun updateTask(
        task: Task
    )

    @Query(
        """
        UPDATE tasks
        SET status = :status
        WHERE id = :taskId
        """
    )
    suspend fun updateTaskStatus(
        taskId: Int,
        status: String
    )


    @Query(
        """
        DELETE FROM tasks
        WHERE id = :taskId
        """
    )
    suspend fun deleteTask(
        taskId: Int
    )


    @Query(
        """
        SELECT COUNT(*)
        FROM tasks
        WHERE teamId = :teamId
        """
    )
    suspend fun getTaskCount(
        teamId: Int
    ): Int

}