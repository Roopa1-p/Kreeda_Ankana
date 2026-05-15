package com.kreeda.ankana.presentation.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.core.getNext14Days
import com.kreeda.ankana.core.toFirestoreDate
import com.kreeda.ankana.domain.model.Booking
import com.kreeda.ankana.domain.model.Team
import com.kreeda.ankana.domain.model.TimeSlot
import com.kreeda.ankana.domain.repository.AuthRepository
import com.kreeda.ankana.domain.usecase.ai.GenerateMatchDescriptionUseCase
import com.kreeda.ankana.domain.usecase.ai.GetSlotSuggestionsUseCase
import com.kreeda.ankana.domain.usecase.booking.BookSlotUseCase
import com.kreeda.ankana.domain.usecase.booking.GetAvailableSlotsUseCase
import com.kreeda.ankana.domain.usecase.team.GetTeamProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

data class BookingUiState(
    val selectedDate: Date = Date(),
    val availableDates: List<Date> = emptyList(),
    val timeSlots: List<TimeSlot> = emptyList(),
    val team: Team? = null,
    val selectedHour: Int? = null,
    val selectedSport: String = "Cricket",
    val isLoading: Boolean = false,
    val isBooking: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val aiSuggestion: String? = null,
    val aiDescription: String? = null
)

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getTeamProfileUseCase: GetTeamProfileUseCase,
    private val getAvailableSlotsUseCase: GetAvailableSlotsUseCase,
    private val bookSlotUseCase: BookSlotUseCase,
    private val getSlotSuggestionsUseCase: GetSlotSuggestionsUseCase,
    private val generateMatchDescriptionUseCase: GenerateMatchDescriptionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingUiState(availableDates = getNext14Days()))
    val uiState: StateFlow<BookingUiState> = _uiState

    private var slotsJob: kotlinx.coroutines.Job? = null

    init {
        loadTeamAndSlots()
    }

    private fun loadTeamAndSlots() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val uid = authRepository.getCurrentUser()?.uid
            if (uid == null) {
                _uiState.update { it.copy(isLoading = false, error = "User not logged in") }
                return@launch
            }

            when (val result = getTeamProfileUseCase(uid)) {
                is Result.Success -> {
                    if (result.data != null) {
                        _uiState.update { it.copy(team = result.data) }
                        loadSlotsForSelectedDate()
                        loadAiSuggestion()
                    } else {
                        _uiState.update { it.copy(isLoading = false, error = "Please create a team profile first") }
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                else -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun selectDate(date: Date) {
        _uiState.update { it.copy(selectedDate = date, selectedHour = null) }
        loadSlotsForSelectedDate()
    }

    fun selectSlot(hour: Int) {
        _uiState.update { it.copy(selectedHour = if (it.selectedHour == hour) null else hour) }
    }

    fun selectSport(sport: String) {
        _uiState.update { it.copy(selectedSport = sport) }
    }

    private fun loadSlotsForSelectedDate() {
        slotsJob?.cancel()
        val state = _uiState.value
        val team = state.team
        if (team == null || team.villageId.isEmpty()) {
            _uiState.update { it.copy(isLoading = false, timeSlots = emptyList()) }
            return
        }
        val villageId = team.villageId
        val teamId = team.id
        val date = state.selectedDate.toFirestoreDate()

        slotsJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getAvailableSlotsUseCase(villageId, date, teamId).collect { result ->
                when (result) {
                    is Result.Success -> _uiState.update { it.copy(timeSlots = result.data, isLoading = false) }
                    is Result.Error -> _uiState.update { it.copy(error = result.message, isLoading = false) }
                    is Result.Loading -> _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun confirmBooking() {
        val state = _uiState.value
        val team = state.team ?: return
        val hour = state.selectedHour ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isBooking = true) }
            val booking = Booking(
                teamId = team.id, teamName = team.name,
                villageId = team.villageId, date = state.selectedDate.toFirestoreDate(),
                startHour = hour, endHour = hour + 1,
                sport = state.selectedSport, uid = team.uid
            )
            when (val result = bookSlotUseCase(booking)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isBooking = false, successMessage = "✅ Slot booked! $hour:00 on ${state.selectedDate.toFirestoreDate()}", selectedHour = null) }
                    generateAiDescription(team.name, hour)
                }
                is Result.Error -> _uiState.update { it.copy(isBooking = false, error = result.message) }
                else -> {}
            }
        }
    }

    private fun loadAiSuggestion() {
        val team = _uiState.value.team ?: return
        viewModelScope.launch {
            val suggestion = getSlotSuggestionsUseCase(team.name, team.sport, listOf(6, 7, 17, 18))
            _uiState.update { it.copy(aiSuggestion = suggestion) }
        }
    }

    private fun generateAiDescription(teamName: String, hour: Int) {
        val state = _uiState.value
        viewModelScope.launch {
            val desc = generateMatchDescriptionUseCase(teamName, "Practice", state.selectedSport,
                state.selectedDate.toFirestoreDate(), "$hour:00")
            _uiState.update { it.copy(aiDescription = desc) }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }
}
