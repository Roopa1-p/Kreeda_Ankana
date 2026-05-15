package com.kreeda.ankana.domain.usecase.challenge

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Challenge
import com.kreeda.ankana.domain.repository.ChallengeRepository
import javax.inject.Inject

class PostChallengeUseCase @Inject constructor(
    private val challengeRepository: ChallengeRepository
) {
    suspend operator fun invoke(challenge: Challenge): Result<String> {
        if (challenge.challengerTeamId.isBlank()) return Result.Error("Create a team profile first")
        if (challenge.sport.isBlank()) return Result.Error("Select a sport")
        if (challenge.proposedDate.isBlank()) return Result.Error("Select a proposed date")
        if (challenge.proposedTime.isBlank()) return Result.Error("Select a proposed time")
        
        val finalChallenge = if (challenge.challengeeTeamId.isBlank()) {
            challenge.copy(status = "OPEN", isPublic = true)
        } else {
            challenge.copy(status = "PENDING", isPublic = false)
        }
        
        return challengeRepository.postChallenge(finalChallenge)
    }
}
