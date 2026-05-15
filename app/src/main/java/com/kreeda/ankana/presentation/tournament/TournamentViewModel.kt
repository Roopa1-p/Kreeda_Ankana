package com.kreeda.ankana.presentation.tournament

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Tournament
import com.kreeda.ankana.domain.model.Team
import com.kreeda.ankana.domain.repository.AuthRepository
import com.kreeda.ankana.domain.usecase.team.GetTeamProfileUseCase
import com.kreeda.ankana.data.remote.FirestoreTournamentDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TournamentUiState(
    val tournaments: List<Tournament> = emptyList(),
    val myTeam: Team? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class TournamentViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getTeamProfileUseCase: GetTeamProfileUseCase,
    private val tournamentDataSource: FirestoreTournamentDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(TournamentUiState())
    val uiState: StateFlow<TournamentUiState> = _uiState

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val uid = authRepository.getCurrentUser()?.uid ?: return@launch
            when (val result = getTeamProfileUseCase(uid)) {
                is Result.Success -> {
                    val team = result.data
                    _uiState.update { it.copy(myTeam = team) }
                    team?.let { loadTournaments(it.villageId) }
                }
                is Result.Error -> _uiState.update { it.copy(error = result.message, isLoading = false) }
                else -> {}
            }
        }
    }

    private fun loadTournaments(villageId: String) {
        viewModelScope.launch {
            tournamentDataSource.getTournaments(villageId).collect { result ->
                if (result is Result.Success) {
                    _uiState.update { it.copy(tournaments = result.data, isLoading = false) }
                }
            }
        }
    }

    fun joinTournament(tournamentId: String) {
        val team = _uiState.value.myTeam ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = tournamentDataSource.joinTournament(team.villageId, tournamentId, team.id)) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false, successMessage = "Successfully joined tournament!") }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                else -> {}
            }
        }
    }

    fun clearMessages() = _uiState.update { it.copy(error = null, successMessage = null) }
}
