package com.cscorner.taskmenager.data.reposetory

import com.cscorner.taskmenager.data.local.dao.TeamDao
import com.cscorner.taskmenager.data.local.entity.Team
import kotlinx.coroutines.flow.Flow

class TeamRepositroy(
    private val temeDao: TeamDao) {

    suspend fun CreateTem(
        teamName: String,
        teamDescription: String,
        createdBy: Int
    ): Result<Long>{
      return  try {
            if (teamName.isBlank()){
                return Result.failure(
                    Exception("Team name is required")
                )
            }
            val team = Team(
                teamName  = teamName,
                teamDescription = teamDescription,
                createdBy = createdBy
            )
            val teamId = temeDao.insertTeam(team)
            Result.success(teamId)
        }catch (e: Exception){
            Result.failure(e)
        }

    }

    fun getTeamByUser(
        userId: Int
    ): Flow<List<Team>>{
        return temeDao.getTeamsByUser(userId)
    }

    suspend fun getTeamById(
        teamId: Int
    ):Team?{
        return temeDao.getTeamById(teamId)
    }

    suspend fun updateTeam(
        team: Team
    ): Result<Unit>{
        return try {
            temeDao.updateTeam(team)
            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(e)
        }
    }

    suspend fun deleteTeam(team: Team): Result<Unit>{
        return try {
            temeDao.deleteTeam(team)
            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(e)

        }
    }




}