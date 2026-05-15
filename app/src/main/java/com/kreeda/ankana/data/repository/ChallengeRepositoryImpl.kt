package com.kreeda.ankana.data.repository

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.data.local.dao.ChallengeDao
import com.kreeda.ankana.data.mapper.toDomain
import com.kreeda.ankana.data.mapper.toEntity
import com.kreeda.ankana.data.remote.FirestoreChallengeDataSource
import com.kreeda.ankana.domain.model.Challenge
import com.kreeda.ankana.domain.repository.ChallengeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChallengeRepositoryImpl @Inject constructor(
    private val challengeDao: ChallengeDao,
    private val firestoreChallenge: FirestoreChallengeDataSource
) : ChallengeRepository {

    override fun getChallenges(villageId: String): Flow<Result<List<Challenge>>> {
        return firestoreChallenge.getChallenges(villageId).onEach { result ->
            if (result is Result.Success) {
                result.data.forEach { challengeDao.insertChallenge(it.toEntity()) }
            }
        }
    }

    override fun getMyChallenges(teamId: String): Flow<Result<List<Challenge>>> {
        return firestoreChallenge.getMyChallenges(teamId, "")
    }

    override suspend fun postChallenge(challenge: Challenge): Result<String> {
        val result = firestoreChallenge.postChallenge(challenge.villageId, challenge)
        if (result is Result.Success) {
            challengeDao.insertChallenge(challenge.copy(id = result.data).toEntity())
        }
        return result
    }

    override suspend fun acceptChallenge(challengeId: String, villageId: String, challengeeUid: String): Result<Unit> {
        val result = firestoreChallenge.updateStatus(villageId, challengeId, "ACCEPTED")
        if (result is Result.Success) {
            challengeDao.updateChallengeStatus(challengeId, "ACCEPTED")
        }
        return result
    }

    override suspend fun acceptOpenChallenge(
        challengeId: String,
        villageId: String,
        teamId: String,
        teamName: String,
        challengeeUid: String
    ): Result<Unit> {
        val result = firestoreChallenge.acceptOpenChallenge(villageId, challengeId, teamId, teamName, challengeeUid)
        if (result is Result.Success) {
            challengeDao.updateChallengeStatus(challengeId, "ACCEPTED")
        }
        return result
    }

    override suspend fun declineChallenge(challengeId: String, villageId: String): Result<Unit> {
        val result = firestoreChallenge.updateStatus(villageId, challengeId, "DECLINED")
        if (result is Result.Success) {
            challengeDao.updateChallengeStatus(challengeId, "DECLINED")
        }
        return result
    }

    override suspend fun getChallenge(challengeId: String, villageId: String): Result<Challenge> =
        firestoreChallenge.getChallenge(villageId, challengeId)
}
