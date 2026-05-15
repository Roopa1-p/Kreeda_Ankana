package com.kreeda.ankana.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Booking
import com.kreeda.ankana.domain.model.Challenge
import com.kreeda.ankana.domain.model.Team
import com.kreeda.ankana.domain.repository.AuthRepository
import com.kreeda.ankana.domain.usecase.challenge.GetChallengesUseCase
import com.kreeda.ankana.domain.usecase.team.GetTeamProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val team: Team? = null,
    val pendingChallenges: Int = 0,
    val upcomingBookings: List<Booking> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getTeamProfileUseCase: GetTeamProfileUseCase,
    private val getChallengesUseCase: GetChallengesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val uid = authRepository.getCurrentUser()?.uid ?: return@launch
            when (val teamResult = getTeamProfileUseCase(uid)) {
                is Result.Success -> {
                    val team = teamResult.data
                    _uiState.update { it.copy(team = team, isLoading = false) }
                    team?.let { loadChallenges(it.villageId) }
                }
                is Result.Error -> _uiState.update { it.copy(error = teamResult.message, isLoading = false) }
                else -> {}
            }
        }
    }

    private fun loadChallenges(villageId: String) {
        viewModelScope.launch {
            getChallengesUseCase(villageId).collect { result ->
                if (result is Result.Success) {
                    _uiState.update { it.copy(pendingChallenges = result.data.size) }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }
}
