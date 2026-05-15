package com.kreeda.ankana.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Team
import com.kreeda.ankana.domain.usecase.auth.LoginUseCase
import com.kreeda.ankana.domain.usecase.auth.RegisterUseCase
import com.kreeda.ankana.domain.usecase.team.CreateTeamUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val createTeamUseCase: CreateTeamUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val result = loginUseCase(email, password)) {
                is Result.Success -> _uiState.value = AuthUiState(isSuccess = true)
                is Result.Error -> _uiState.value = AuthUiState(error = result.message)
                else -> {}
            }
        }
    }

    fun register(
        email: String, password: String, confirmPassword: String,
        teamName: String, captainName: String, sport: String, village: String
    ) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val result = registerUseCase(email, password, confirmPassword)) {
                is Result.Success -> {
                    val uid = result.data.uid
                    val villageId = village.lowercase().trim().replace(" ", "_")
                    val team = Team(
                        name = teamName, captainName = captainName,
                        sport = sport, villageId = villageId, uid = uid
                    )
                    when (val teamResult = createTeamUseCase(team)) {
                        is Result.Success -> _uiState.value = AuthUiState(isSuccess = true)
                        is Result.Error -> _uiState.value = AuthUiState(error = teamResult.message)
                        else -> {}
                    }
                }
                is Result.Error -> _uiState.value = AuthUiState(error = result.message)
                else -> {}
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
