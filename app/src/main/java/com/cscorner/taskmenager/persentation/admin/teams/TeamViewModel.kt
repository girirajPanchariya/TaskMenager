package com.cscorner.taskmenager.persentation.admin.teams
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cscorner.taskmenager.data.local.entity.Team
import com.cscorner.taskmenager.data.reposetory.TeamRepositroy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TeamViewModel(
    private val repository: TeamRepositroy
) : ViewModel() {

    private val _createTeamResult = MutableLiveData<Result<Long>>()
    val createTeamResult: LiveData<Result<Long>> = _createTeamResult

    fun createTeam(
        teamName: String,
        teamDescription: String,
        createdBy: Int
    ) {
        viewModelScope.launch {
            try {
                val result = repository.CreateTem(
                    teamName = teamName,
                    teamDescription = teamDescription,
                    createdBy = createdBy
                )

                _createTeamResult.value = result

            } catch (e: Exception) {
                _createTeamResult.value = Result.failure(e)
            }
        }
    }

    fun getTeam(userId: Int): Flow<List<Team>> {
        return repository.getTeamByUser(userId)
    }

    suspend fun getTeamById(teamId: Int): Team? {
        return repository.getTeamById(teamId)
    }

    fun deleteTeam(team: Team) {
        viewModelScope.launch {
            try {
                repository.deleteTeam(team)
            } catch (e: Exception) {
                android.util.Log.e(
                    "TeamViewModel",
                    "Delete failed",
                    e
                )
            }
        }
    }
}
