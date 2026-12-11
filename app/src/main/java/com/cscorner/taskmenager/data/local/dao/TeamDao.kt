package com.cscorner.taskmenager.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.cscorner.taskmenager.data.local.entity.Team
import kotlinx.coroutines.flow.Flow

@Dao
interface TeamDao {

    @Insert
    suspend fun insertTeam(team: Team): Long

    @Update
    suspend fun updateTeam(team: Team)

    @Delete
    suspend fun deleteTeam(team: Team)

    @Query("SELECT * FROM teams ORDER BY id DESC")
    fun getAllTeams(): Flow<List<Team>>

    @Query("SELECT * FROM teams WHERE createdBy = :userId ORDER BY id DESC")
    fun getTeamsByUser(userId: Int): Flow<List<Team>>

    @Query("SELECT * FROM teams WHERE id = :teamId LIMIT 1")
    suspend fun getTeamById(teamId: Int): Team?

    @Query("SELECT COUNT(*) FROM teams")
    suspend fun getTeamCount(): Int

}