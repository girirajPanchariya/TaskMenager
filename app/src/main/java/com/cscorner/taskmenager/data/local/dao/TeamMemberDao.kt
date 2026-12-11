package com.cscorner.taskmenager.data.local.dao
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.cscorner.taskmenager.data.local.entity.TeamMember
import com.cscorner.taskmenager.data.local.entity.User
import kotlinx.coroutines.flow.Flow

@Dao
interface TeamMemberDao {

    @Insert
    suspend fun insertTeamMember(teamMember: TeamMember): Long

    @Delete
    suspend fun deleteTeamMember(teamMember: TeamMember)

    @Query("""
        SELECT * FROM team_members
        WHERE teamId = :teamId
        ORDER BY id DESC
    """)
    fun getMembersByTeam(teamId: Int): Flow<List<TeamMember>>

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM team_members
            WHERE teamId = :teamId
            AND userId = :userId
        )
    """)
    suspend fun isMemberAlreadyAdded(
        teamId: Int,
        userId: Int
    ): Boolean

    @Query("""
        SELECT u.* FROM users u
        INNER JOIN team_members tm
        ON u.id = tm.userId
        WHERE tm.teamId = :teamId
        ORDER BY u.name ASC
    """)
    fun getTeamUsers(teamId: Int): Flow<List<User>>

    @Query("""
        SELECT u.* FROM users u
        WHERE UPPER(u.role) = 'MEMBER'
        AND NOT EXISTS (
            SELECT 1 FROM team_members tm
            WHERE tm.teamId = :teamId
            AND tm.userId = u.id
        )
        ORDER BY u.name ASC
    """)
    fun getAvailableUsers(teamId: Int): Flow<List<User>>

    @Query("""
        DELETE FROM team_members
        WHERE teamId = :teamId AND userId = :userId
    """)
    suspend fun removeMemberByUser(
        teamId: Int,
        userId: Int
    )

    @Query("""
        SELECT COUNT(*) FROM team_members
        WHERE teamId = :teamId
    """)
    suspend fun getMemberCount(teamId: Int): Int
}
