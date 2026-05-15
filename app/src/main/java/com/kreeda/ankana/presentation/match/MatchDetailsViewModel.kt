package com.kreeda.ankana.presentation.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Challenge
import com.kreeda.ankana.domain.model.MatchResult
import com.kreeda.ankana.domain.model.Team
import com.kreeda.ankana.domain.repository.AuthRepository
import com.kreeda.ankana.domain.repository.ChallengeRepository
import com.kreeda.ankana.domain.usecase.ai.GenerateMatchDescriptionUseCase
import com.kreeda.ankana.domain.usecase.match.PostScoreUseCase
import com.kreeda.ankana.domain.usecase.team.GetTeamProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MatchDetailsUiState(
    val challenge: Challenge? = null,
    val myTeam: Team? = null,
    val aiDescription: String? = null,
    val score1: String = "",
    val score2: String = "",
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class MatchDetailsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val challengeRepository: ChallengeRepository,
    private val getTeamProfileUseCase: GetTeamProfileUseCase,
    private val postScoreUseCase: PostScoreUseCase,
    private val generateMatchDescriptionUseCase: GenerateMatchDescriptionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchDetailsUiState())
    val uiState: StateFlow<MatchDetailsUiState> = _uiState

    fun loadChallenge(challengeId: String) {
        viewModelScope.launch {
            val uid = authRepository.getCurrentUser()?.uid ?: return@launch
            when (val teamResult = getTeamProfileUseCase(uid)) {
                is Result.Success -> _uiState.update { it.copy(myTeam = teamResult.data) }
                else -> {}
            }
            val villageId = _uiState.value.myTeam?.villageId ?: return@launch
            when (val result = challengeRepository.getChallenge(challengeId, villageId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(challenge = result.data, isLoading = false) }
                    generateDescription(result.data)
                }
                is Result.Error -> _uiState.update { it.copy(error = result.message, isLoading = false) }
                else -> {}
            }
        }
    }

    private fun generateDescription(challenge: Challenge) {
        viewModelScope.launch {
            val desc = generateMatchDescriptionUseCase(
                challenge.challengerTeamName, challenge.challengeeTeamName.ifBlank { "Challenger" },
                challenge.sport, challenge.proposedDate, challenge.proposedTime
            )
            _uiState.update { it.copy(aiDescription = desc) }
        }
    }

    fun updateScore1(score: String) = _uiState.update { it.copy(score1 = score) }
    fun updateScore2(score: String) = _uiState.update { it.copy(score2 = score) }

    fun submitScore() {
        val state = _uiState.value
        val challenge = state.challenge ?: return
        val myTeam = state.myTeam ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val s1 = state.score1.toIntOrNull() ?: 0
            val s2 = state.score2.toIntOrNull() ?: 0
            val winnerId = if (s1 >= s2) challenge.challengerTeamId else challenge.challengeeTeamId
            val winnerName = if (s1 >= s2) challenge.challengerTeamName else challenge.challengeeTeamName
            val result = MatchResult(
                team1Id = challenge.challengerTeamId, team1Name = challenge.challengerTeamName,
                team2Id = challenge.challengeeTeamId, team2Name = challenge.challengeeTeamName,
                sport = challenge.sport, score1 = state.score1, score2 = state.score2,
                winnerId = winnerId, winnerName = winnerName, villageId = myTeam.villageId,
                date = challenge.proposedDate, description = state.aiDescription ?: "",
                challengeId = challenge.id, postedByUid = authRepository.getCurrentUser()?.uid ?: "",
                status = "PENDING"
            )
            when (val r = postScoreUseCase(result)) {
                is Result.Success -> _uiState.update { it.copy(isSubmitting = false, successMessage = "🏆 Score posted! $winnerName wins!") }
                is Result.Error -> _uiState.update { it.copy(isSubmitting = false, error = r.message) }
                else -> {}
            }
        }
    }
}
