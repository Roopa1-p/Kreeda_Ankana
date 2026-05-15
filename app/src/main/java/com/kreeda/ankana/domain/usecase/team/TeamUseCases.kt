package com.kreeda.ankana.domain.usecase.team

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Team
import com.kreeda.ankana.domain.repository.TeamRepository
import javax.inject.Inject

class GetTeamProfileUseCase @Inject constructor(
    private val teamRepository: TeamRepository
) {
    suspend operator fun invoke(uid: String): Result<Team?> =
        teamRepository.getTeamByUid(uid)
}

class UpdateTeamProfileUseCase @Inject constructor(
    private val teamRepository: TeamRepository
) {
    suspend operator fun invoke(team: Team): Result<Unit> {
        if (team.name.isBlank()) return Result.Error("Team name cannot be empty")
        if (team.captainName.isBlank()) return Result.Error("Captain name cannot be empty")
        if (team.sport.isBlank()) return Result.Error("Select a sport")
        if (team.villageId.isBlank()) return Result.Error("Village name cannot be empty")
        return teamRepository.updateTeam(team)
    }
}

class CreateTeamUseCase @Inject constructor(
    private val teamRepository: TeamRepository
) {
    suspend operator fun invoke(team: Team): Result<String> {
        if (team.name.isBlank()) return Result.Error("Team name cannot be empty")
        if (team.captainName.isBlank()) return Result.Error("Captain name cannot be empty")
        if (team.sport.isBlank()) return Result.Error("Select a sport")
        if (team.villageId.isBlank()) return Result.Error("Village name cannot be empty")
        return teamRepository.createTeam(team)
    }
}
