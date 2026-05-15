package com.kreeda.ankana.domain.repository

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.MatchResult
import kotlinx.coroutines.flow.Flow

interface MatchRepository {
    fun getMatchResults(villageId: String): Flow<Result<List<MatchResult>>>
    fun getPendingResults(villageId: String, teamId: String): Flow<Result<List<MatchResult>>>
    fun getTeamMatchHistory(teamId: String): Flow<Result<List<MatchResult>>>
    suspend fun postMatchResult(matchResult: MatchResult): Result<String>
    suspend fun confirmMatchResult(villageId: String, matchId: String): Result<Unit>
    fun getLiveMatches(villageId: String): Flow<Result<List<MatchResult>>>
    fun getLeaderboard(villageId: String): Flow<Result<List<com.kreeda.ankana.domain.model.Team>>>
    suspend fun updateLiveScore(villageId: String, matchId: String, score1: Int, score2: Int): Result<Unit>
}
