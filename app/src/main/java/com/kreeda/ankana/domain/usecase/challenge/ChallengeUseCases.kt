package com.kreeda.ankana.domain.usecase.challenge

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.repository.ChallengeRepository
import javax.inject.Inject

class AcceptChallengeUseCase @Inject constructor(
    private val challengeRepository: ChallengeRepository
) {
    suspend operator fun invoke(challengeId: String, villageId: String, myUid: String): Result<Unit> {
        if (challengeId.isBlank()) return Result.Error("Invalid challenge")
        return challengeRepository.acceptChallenge(challengeId, villageId, myUid)
    }
}

class DeclineChallengeUseCase @Inject constructor(
    private val challengeRepository: ChallengeRepository
) {
    suspend operator fun invoke(challengeId: String, villageId: String): Result<Unit> {
        return challengeRepository.declineChallenge(challengeId, villageId)
    }
}

class GetChallengesUseCase @Inject constructor(
    private val challengeRepository: ChallengeRepository
) {
    operator fun invoke(villageId: String) = challengeRepository.getChallenges(villageId)
}
