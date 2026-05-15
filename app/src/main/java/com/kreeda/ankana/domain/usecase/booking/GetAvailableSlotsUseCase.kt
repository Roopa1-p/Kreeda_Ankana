package com.kreeda.ankana.domain.usecase.booking

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.TimeSlot
import com.kreeda.ankana.domain.repository.BookingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject

class GetAvailableSlotsUseCase @Inject constructor(
    private val bookingRepository: BookingRepository
) {
    operator fun invoke(villageId: String, date: String, myTeamId: String): Flow<Result<List<TimeSlot>>> {
        val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val isToday = date == todayStr
        val isPastDay = date < todayStr
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        return bookingRepository.getBookingsForDate(villageId, date).map { result ->
            when (result) {
                is Result.Success -> {
                    val bookings = result.data
                    val slots = (6..21).map { hour ->
                        val startLabel = formatHour(hour)
                        val endLabel = formatHour(hour + 1)
                        val booking = bookings.firstOrNull { it.startHour == hour && it.status == "ACTIVE" }
                        TimeSlot(
                            hour = hour,
                            label = "$startLabel - $endLabel",
                            isBooked = booking != null,
                            isMine = booking?.teamId == myTeamId,
                            isPast = isPastDay || (isToday && hour <= currentHour),
                            bookedByTeam = booking?.teamName ?: ""
                        )
                    }
                    Result.Success(slots)
                }
                is Result.Error -> result
                is Result.Loading -> result
            }
        }
    }

    private fun formatHour(hour: Int): String = when {
        hour == 0 -> "12:00 AM"
        hour < 12 -> "$hour:00 AM"
        hour == 12 -> "12:00 PM"
        else -> "${hour - 12}:00 PM"
    }
}
