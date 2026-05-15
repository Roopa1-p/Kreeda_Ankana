package com.kreeda.ankana.data.repository

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.data.local.dao.MatchResultDao
import com.kreeda.ankana.data.mapper.toDomain
import com.kreeda.ankana.data.mapper.toEntity
import com.kreeda.ankana.data.remote.FirestoreScoreDataSource
import com.kreeda.ankana.domain.model.MatchResult
import com.kreeda.ankana.domain.repository.MatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MatchRepositoryImpl @Inject constructor(
    private val matchResultDao: MatchResultDao,
    private val firestoreScore: FirestoreScoreDataSource
) : MatchRepository {

    override fun getMatchResults(villageId: String): Flow<Result<List<MatchResult>>> {
        return firestoreScore.getMatchResults(villageId).onEach { result ->
            if (result is Result.Success) {
                result.data.forEach { matchResultDao.insertMatchResult(it.toEntity()) }
            }
        }
    }

    override fun getPendingResults(villageId: String, teamId: String): Flow<Result<List<MatchResult>>> {
        return firestoreScore.getPendingResults(villageId, teamId)
    }

    override fun getTeamMatchHistory(teamId: String): Flow<Result<List<MatchResult>>> {
        return matchResultDao.getTeamHistory(teamId).map { entities ->
            Result.Success(entities.map { it.toDomain() })
        }
    }

    override suspend fun postMatchResult(matchResult: MatchResult): Result<String> {
        val result = firestoreScore.postMatchResult(matchResult.villageId, matchResult)
        if (result is Result.Success && matchResult.status == "CONFIRMED") {
            matchResultDao.insertMatchResult(matchResult.copy(id = result.data).toEntity())
        }
        return result
    }

    override suspend fun confirmMatchResult(villageId: String, matchId: String): Result<Unit> {
        return firestoreScore.confirmMatchResult(villageId, matchId)
    }

    override fun getLiveMatches(villageId: String): Flow<Result<List<MatchResult>>> {
        return firestoreScore.getLiveMatches(villageId)
    }

    override fun getLeaderboard(villageId: String): Flow<Result<List<com.kreeda.ankana.domain.model.Team>>> {
        return firestoreScore.getLeaderboard(villageId)
    }

    override suspend fun updateLiveScore(villageId: String, matchId: String, score1: Int, score2: Int): Result<Unit> {
        return firestoreScore.updateLiveScore(villageId, matchId, score1, score2)
    }
}
