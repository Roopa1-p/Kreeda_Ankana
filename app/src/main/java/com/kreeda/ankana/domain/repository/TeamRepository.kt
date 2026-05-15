package com.kreeda.ankana.domain.repository

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Team
import kotlinx.coroutines.flow.Flow

interface TeamRepository {
    fun getTeam(teamId: String): Flow<Result<Team>>
    fun getTeamsByVillage(villageId: String): Flow<Result<List<Team>>>
    suspend fun createTeam(team: Team): Result<String>
    suspend fun updateTeam(team: Team): Result<Unit>
    suspend fun getTeamByUid(uid: String): Result<Team?>
}
