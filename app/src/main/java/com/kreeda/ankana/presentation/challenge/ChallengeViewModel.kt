package com.kreeda.ankana.presentation.challenge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Challenge
import com.kreeda.ankana.domain.model.Team
import com.kreeda.ankana.domain.repository.AuthRepository
import com.kreeda.ankana.domain.usecase.challenge.AcceptChallengeUseCase
import com.kreeda.ankana.domain.usecase.challenge.DeclineChallengeUseCase
import com.kreeda.ankana.domain.usecase.challenge.GetChallengesUseCase
import com.kreeda.ankana.domain.usecase.challenge.PostChallengeUseCase
import com.kreeda.ankana.domain.usecase.team.GetOpponentRecommendationsUseCase
import com.kreeda.ankana.domain.usecase.team.GetTeamProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChallengeUiState(
    val challenges: List<Challenge> = emptyList(),
    val recommendations: List<Team> = emptyList(),
    val myTeam: Team? = null,
    val isLoading: Boolean = true,
    val isPosting: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class ChallengeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getTeamProfileUseCase: GetTeamProfileUseCase,
    private val getChallengesUseCase: GetChallengesUseCase,
    private val postChallengeUseCase: PostChallengeUseCase,
    private val acceptChallengeUseCase: AcceptChallengeUseCase,
    private val declineChallengeUseCase: DeclineChallengeUseCase,
    private val getRecommendationsUseCase: GetOpponentRecommendationsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChallengeUiState())
    val uiState: StateFlow<ChallengeUiState> = _uiState

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val uid = authRepository.getCurrentUser()?.uid ?: return@launch
            when (val result = getTeamProfileUseCase(uid)) {
                is Result.Success -> {
                    val team = result.data
                    _uiState.update { it.copy(myTeam = team, isLoading = false) }
                    team?.let { 
                        loadChallenges(it.villageId)
                        loadRecommendations(it)
                    }
                }
                is Result.Error -> _uiState.update { it.copy(error = result.message, isLoading = false) }
                else -> {}
            }
        }
    }

    private fun loadRecommendations(team: Team) {
        viewModelScope.launch {
            when (val result = getRecommendationsUseCase(team)) {
                is Result.Success -> _uiState.update { it.copy(recommendations = result.data) }
                else -> {}
            }
        }
    }

    private fun loadChallenges(villageId: String) {
        viewModelScope.launch {
            getChallengesUseCase(villageId).collect { result ->
                when (result) {
                    is Result.Success -> _uiState.update { it.copy(challenges = result.data, isLoading = false) }
                    is Result.Error -> _uiState.update { it.copy(error = result.message) }
                    else -> {}
                }
            }
        }
    }

    fun postChallenge(sport: String, date: String, time: String, description: String) {
        val team = _uiState.value.myTeam ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isPosting = true) }
            val challenge = Challenge(
                challengerTeamId = team.id, challengerTeamName = team.name,
                sport = sport, proposedDate = date, proposedTime = time,
                villageId = team.villageId, description = description,
                challengerUid = team.uid
            )
            when (val result = postChallengeUseCase(challenge)) {
                is Result.Success -> _uiState.update { it.copy(isPosting = false, successMessage = "✅ Challenge posted!") }
                is Result.Error -> _uiState.update { it.copy(isPosting = false, error = result.message) }
                else -> {}
            }
        }
    }

    fun acceptChallenge(challengeId: String, villageId: String) {
        val uid = authRepository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            when (val result = acceptChallengeUseCase(challengeId, villageId, uid)) {
                is Result.Success -> _uiState.update { it.copy(successMessage = "✅ Challenge accepted!") }
                is Result.Error -> _uiState.update { it.copy(error = result.message) }
                else -> {}
            }
        }
    }

    fun declineChallenge(challengeId: String, villageId: String) {
        viewModelScope.launch {
            declineChallengeUseCase(challengeId, villageId)
        }
    }

    fun clearMessages() = _uiState.update { it.copy(error = null, successMessage = null) }
}
