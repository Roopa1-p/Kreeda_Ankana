package com.kreeda.ankana.presentation.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.repository.AuthRepository
import com.kreeda.ankana.domain.usecase.ai.GenerateMotivationalMessageUseCase
import com.kreeda.ankana.domain.usecase.team.GetTeamProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val emoji: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isAi: Boolean = false
)

data class NotificationUiState(
    val notifications: List<NotificationItem> = emptyList(),
    val motivationalMessage: String? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getTeamProfileUseCase: GetTeamProfileUseCase,
    private val generateMotivationalMessageUseCase: GenerateMotivationalMessageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState

    init {
        loadNotifications()
    }

    private fun loadNotifications() {
        viewModelScope.launch {
            val uid = authRepository.getCurrentUser()?.uid ?: return@launch
            when (val result = getTeamProfileUseCase(uid)) {
                is Result.Success -> {
                    val team = result.data
                    // Generate AI motivational message
                    val aiMsg = team?.let { generateMotivationalMessageUseCase(it.name, it.sport) }
                        ?: "Play with heart, play with spirit! 🌟"

                    val staticNotifications = buildList {
                        add(NotificationItem("n1", "🤖 AI Coach Says", aiMsg, "🤖", isAi = true))
                        add(NotificationItem("n2", "📅 Booking Reminder", "Check available slots for tomorrow's practice", "📅"))
                        add(NotificationItem("n3", "⚔️ Challenge Update", "New challenges have been posted in your village", "⚔️"))
                        add(NotificationItem("n4", "🏆 Score Wall", "View latest match results from your village", "🏆"))
                        if (team != null) {
                            add(NotificationItem("n5", "👥 ${team.name}", "Your team profile is set up! Ready to book a ground slot?", "👥"))
                        }
                    }
                    _uiState.update { it.copy(notifications = staticNotifications, motivationalMessage = aiMsg, isLoading = false) }
                }
                else -> _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
