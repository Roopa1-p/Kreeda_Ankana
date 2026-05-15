package com.kreeda.ankana.domain.usecase.team

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Team
import com.kreeda.ankana.domain.repository.TeamRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import kotlin.math.abs

class GetOpponentRecommendationsUseCase @Inject constructor(
    private val teamRepository: TeamRepository
) {
    suspend operator fun invoke(myTeam: Team): Result<List<Team>> = try {
        val allTeamsResult = teamRepository.getTeamsByVillage(myTeam.villageId).first()
        if (allTeamsResult is Result.Success<List<Team>>) {
            val recommendations = allTeamsResult.data
                .filter { it.id != myTeam.id && it.sport == myTeam.sport }
                .sortedBy { team ->
                    // simple scoring algorithm for recommendation
                    val skillDiff = abs(team.skillLevel - myTeam.skillLevel)
                    val pointsDiff = abs(team.points - myTeam.points)
                    skillDiff * 10 + pointsDiff
                }
                .take(5)
            Result.Success(recommendations)
        } else {
            Result.Error("Failed to fetch teams for recommendation")
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Recommendation failed")
    }
}
