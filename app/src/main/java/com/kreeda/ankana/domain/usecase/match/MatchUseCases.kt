package com.kreeda.ankana.domain.usecase.match

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.MatchResult
import com.kreeda.ankana.domain.repository.MatchRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PostScoreUseCase @Inject constructor(
    private val matchRepository: MatchRepository
) {
    suspend operator fun invoke(matchResult: MatchResult): Result<String> {
        if (matchResult.team1Id.isBlank() || matchResult.team2Id.isBlank())
            return Result.Error("Both teams must be specified")
        if (matchResult.score1.isBlank() || matchResult.score2.isBlank())
            return Result.Error("Enter scores for both teams")
        return matchRepository.postMatchResult(matchResult)
    }
}

class ConfirmScoreUseCase @Inject constructor(
    private val matchRepository: MatchRepository
) {
    suspend operator fun invoke(villageId: String, matchId: String): Result<Unit> =
        matchRepository.confirmMatchResult(villageId, matchId)
}

class GetMatchHistoryUseCase @Inject constructor(
    private val matchRepository: MatchRepository
) {
    operator fun invoke(villageId: String): Flow<Result<List<MatchResult>>> =
        matchRepository.getMatchResults(villageId)

    fun pending(villageId: String, teamId: String): Flow<Result<List<MatchResult>>> =
        matchRepository.getPendingResults(villageId, teamId)

    fun forTeam(teamId: String): Flow<Result<List<MatchResult>>> =
        matchRepository.getTeamMatchHistory(teamId)

    fun live(villageId: String): Flow<Result<List<MatchResult>>> =
        matchRepository.getLiveMatches(villageId)

    fun leaderboard(villageId: String): Flow<Result<List<com.kreeda.ankana.domain.model.Team>>> =
        matchRepository.getLeaderboard(villageId)
}

class UpdateLiveScoreUseCase @Inject constructor(
    private val matchRepository: MatchRepository
) {
    suspend operator fun invoke(villageId: String, matchId: String, score1: Int, score2: Int): Result<Unit> =
        matchRepository.updateLiveScore(villageId, matchId, score1, score2)
}
