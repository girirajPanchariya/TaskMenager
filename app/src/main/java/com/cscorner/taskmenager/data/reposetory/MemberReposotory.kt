
package com.cscorner.taskmenager.data.reposetory

import com.cscorner.taskmenager.data.local.entity.TeamMember
import com.cscorner.taskmenager.data.local.entity.User
import com.cscorner.taskmenager.data.local.dao.TeamMemberDao
import kotlinx.coroutines.flow.Flow

class MemberReposotory(
    private val teamMemberDao: TeamMemberDao
) {

    fun getTeamMember(teamId: Int): Flow<List<User>> {
        return teamMemberDao.getTeamUsers(teamId)
    }

    fun getAvailableMembers(teamId: Int): Flow<List<User>> {
        return teamMemberDao.getAvailableUsers(teamId)
    }

    suspend fun addMember(
        teamId: Int,
        userId: Int
    ): Result<Long> {
        return try {
            val alreadyAdded =
                teamMemberDao.isMemberAlreadyAdded(teamId, userId)

            if (alreadyAdded) {
                return Result.failure(
                    Exception("Member already exists in this team")
                )
            }

            val teamMember = TeamMember(
                teamId = teamId,
                userId = userId
            )

            val id = teamMemberDao.insertTeamMember(teamMember)

            Result.success(id)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeMember(
        teamId: Int,
        userId: Int
    ): Result<Unit> {
        return try {
            teamMemberDao.removeMemberByUser(teamId, userId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMemberCount(teamId: Int): Int {
        return teamMemberDao.getMemberCount(teamId)
    }
}
