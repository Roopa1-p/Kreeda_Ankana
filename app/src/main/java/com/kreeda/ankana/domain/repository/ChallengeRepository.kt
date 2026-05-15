package com.kreeda.ankana.domain.repository

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Challenge
import kotlinx.coroutines.flow.Flow

interface ChallengeRepository {
    fun getChallenges(villageId: String): Flow<Result<List<Challenge>>>
    fun getMyChallenges(teamId: String): Flow<Result<List<Challenge>>>
    suspend fun postChallenge(challenge: Challenge): Result<String>
    suspend fun acceptChallenge(challengeId: String, villageId: String, challengeeUid: String): Result<Unit>
    suspend fun acceptOpenChallenge(challengeId: String, villageId: String, teamId: String, teamName: String, challengeeUid: String): Result<Unit>
    suspend fun declineChallenge(challengeId: String, villageId: String): Result<Unit>
    suspend fun getChallenge(challengeId: String, villageId: String): Result<Challenge>
}
