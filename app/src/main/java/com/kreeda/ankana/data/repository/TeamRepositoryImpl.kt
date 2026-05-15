package com.kreeda.ankana.data.repository

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.data.local.dao.TeamDao
import com.kreeda.ankana.data.mapper.toDomain
import com.kreeda.ankana.data.mapper.toEntity
import com.kreeda.ankana.data.remote.FirestoreTeamDataSource
import com.kreeda.ankana.domain.model.Team
import com.kreeda.ankana.domain.repository.TeamRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TeamRepositoryImpl @Inject constructor(
    private val teamDao: TeamDao,
    private val firestoreTeam: FirestoreTeamDataSource
) : TeamRepository {

    override fun getTeam(teamId: String): Flow<Result<Team>> {
        // Observe Room as source of truth; sync from Firestore
        return teamDao.getTeam(teamId).map { entity ->
            if (entity != null) Result.Success(entity.toDomain())
            else Result.Error("Team not found locally")
        }
    }

    override fun getTeamsByVillage(villageId: String): Flow<Result<List<Team>>> {
        return firestoreTeam.getTeamsByVillage(villageId).onEach { result ->
            if (result is Result.Success) {
                result.data.forEach { teamDao.insertTeam(it.toEntity()) }
            }
        }
    }

    override suspend fun createTeam(team: Team): Result<String> {
        val result = firestoreTeam.createTeam(team.villageId, team)
        if (result is Result.Success) {
            teamDao.insertTeam(team.copy(id = result.data).toEntity())
        }
        return result
    }

    override suspend fun updateTeam(team: Team): Result<Unit> {
        val result = firestoreTeam.updateTeam(team.villageId, team)
        if (result is Result.Success) {
            teamDao.updateTeam(team.toEntity())
        }
        return result
    }

    override suspend fun getTeamByUid(uid: String): Result<Team?> {
        val result = firestoreTeam.getTeamByUid(uid)
        if (result is Result.Success && result.data != null) {
            teamDao.insertTeam(result.data.toEntity())
        }
        return result
    }
}
