package com.kreeda.ankana.presentation.score

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.MatchResult
import com.kreeda.ankana.domain.model.Team
import com.kreeda.ankana.domain.repository.AuthRepository
import com.kreeda.ankana.domain.usecase.match.ConfirmScoreUseCase
import com.kreeda.ankana.domain.usecase.match.GetMatchHistoryUseCase
import com.kreeda.ankana.domain.usecase.team.GetTeamProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScoreWallUiState(
    val matches: List<MatchResult> = emptyList(),
    val liveMatches: List<MatchResult> = emptyList(),
    val leaderboard: List<Team> = emptyList(),
    val pendingMatches: List<MatchResult> = emptyList(),
    val myTeam: Team? = null,
    val isLoading: Boolean = true,
    val isConfirming: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class ScoreWallViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getTeamProfileUseCase: GetTeamProfileUseCase,
    private val getMatchHistoryUseCase: GetMatchHistoryUseCase,
    private val confirmScoreUseCase: ConfirmScoreUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScoreWallUiState())
    val uiState: StateFlow<ScoreWallUiState> = _uiState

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
                        loadMatches(it.villageId)
                        loadPendingMatches(it.villageId, it.id)
                        loadLiveMatches(it.villageId)
                        loadLeaderboard(it.villageId)
                    }
                }
                is Result.Error -> _uiState.update { it.copy(error = result.message, isLoading = false) }
                else -> {}
            }
        }
    }

    private fun loadMatches(villageId: String) {
        viewModelScope.launch {
            getMatchHistoryUseCase(villageId).collect { result ->
                when (result) {
                    is Result.Success -> _uiState.update { it.copy(matches = result.data, isLoading = false) }
                    is Result.Error -> _uiState.update { it.copy(error = result.message) }
                    else -> {}
                }
            }
        }
    }

    private fun loadLiveMatches(villageId: String) {
        viewModelScope.launch {
            getMatchHistoryUseCase.live(villageId).collect { result ->
                if (result is Result.Success) {
                    _uiState.update { it.copy(liveMatches = result.data) }
                }
            }
        }
    }

    private fun loadLeaderboard(villageId: String) {
        viewModelScope.launch {
            getMatchHistoryUseCase.leaderboard(villageId).collect { result ->
                if (result is Result.Success) {
                    _uiState.update { it.copy(leaderboard = result.data) }
                }
            }
        }
    }

    private fun loadPendingMatches(villageId: String, teamId: String) {
        viewModelScope.launch {
            getMatchHistoryUseCase.pending(villageId, teamId).collect { result ->
                if (result is Result.Success) {
                    _uiState.update { it.copy(pendingMatches = result.data) }
                }
            }
        }
    }

    fun confirmScore(matchId: String) {
        val villageId = _uiState.value.myTeam?.villageId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isConfirming = true) }
            when (val result = confirmScoreUseCase(villageId, matchId)) {
                is Result.Success -> _uiState.update { it.copy(isConfirming = false, successMessage = "✅ Score confirmed!") }
                is Result.Error -> _uiState.update { it.copy(isConfirming = false, error = result.message) }
                else -> {}
            }
        }
    }

    fun clearMessages() = _uiState.update { it.copy(error = null, successMessage = null) }
}
