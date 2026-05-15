package com.kreeda.ankana.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Team
import com.kreeda.ankana.domain.repository.AuthRepository
import com.kreeda.ankana.domain.usecase.team.CreateTeamUseCase
import com.kreeda.ankana.domain.usecase.team.GetTeamProfileUseCase
import com.kreeda.ankana.domain.usecase.team.UpdateTeamProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val team: Team? = null,
    val isEditing: Boolean = false,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class TeamProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getTeamProfileUseCase: GetTeamProfileUseCase,
    private val updateTeamProfileUseCase: UpdateTeamProfileUseCase,
    private val createTeamUseCase: CreateTeamUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val uid = authRepository.getCurrentUser()?.uid ?: return@launch
            when (val result = getTeamProfileUseCase(uid)) {
                is Result.Success -> {
                    _uiState.update { it.copy(team = result.data, isLoading = false) }
                    if (result.data == null) {
                        _uiState.update { it.copy(isEditing = true) }
                    }
                }
                is Result.Error -> _uiState.update { it.copy(error = result.message, isLoading = false) }
                else -> {}
            }
        }
    }

    fun startEditing() = _uiState.update { it.copy(isEditing = true) }
    fun cancelEditing() {
        if (_uiState.value.team == null) {
            // If creating and cancelled, maybe we should navigate back?
            // For now just keep it in editing mode if team is null
        } else {
            _uiState.update { it.copy(isEditing = false) }
        }
    }

    fun saveProfile(
        teamName: String, captainName: String,
        captainContact: String, sport: String,
        villageId: String, skillLevel: Int
    ) {
        val currentTeam = _uiState.value.team
        val uid = authRepository.getCurrentUser()?.uid ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            
            val result = if (currentTeam == null) {
                val newTeam = Team(
                    name = teamName, captainName = captainName,
                    captainContact = captainContact, sport = sport,
                    villageId = villageId.lowercase().replace(" ", "_"),
                    uid = uid,
                    skillLevel = skillLevel
                )
                when (val createResult = createTeamUseCase(newTeam)) {
                    is Result.Success -> {
                        _uiState.update { it.copy(team = newTeam.copy(id = createResult.data)) }
                        Result.Success(Unit)
                    }
                    is Result.Error -> Result.Error(createResult.message)
                    else -> Result.Loading
                }
            } else {
                val updated = currentTeam.copy(
                    name = teamName, captainName = captainName,
                    captainContact = captainContact, sport = sport,
                    villageId = villageId.lowercase().replace(" ", "_"),
                    skillLevel = skillLevel
                )
                updateTeamProfileUseCase(updated).also {
                    if (it is Result.Success) {
                        _uiState.update { it.copy(team = updated) }
                    }
                }
            }

            when (result) {
                is Result.Success -> {
                    _uiState.update { it.copy(isSaving = false, isEditing = false, successMessage = "✅ Profile saved!") }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isSaving = false, error = result.message) }
                }
                else -> {}
            }
        }
    }

    fun clearMessages() = _uiState.update { it.copy(error = null, successMessage = null) }
}
