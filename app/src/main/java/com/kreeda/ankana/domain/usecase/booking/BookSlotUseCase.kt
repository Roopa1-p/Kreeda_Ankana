package com.kreeda.ankana.domain.usecase.booking

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Booking
import com.kreeda.ankana.domain.repository.BookingRepository
import javax.inject.Inject

class BookSlotUseCase @Inject constructor(
    private val bookingRepository: BookingRepository
) {
    suspend operator fun invoke(booking: Booking): Result<String> {
        if (booking.teamId.isBlank()) return Result.Error("Team not found. Create a team first.")
        if (booking.date.isBlank()) return Result.Error("Select a date")
        if (booking.sport.isBlank()) return Result.Error("Select a sport")
        val available = bookingRepository.isSlotAvailable(booking.villageId, booking.date, booking.startHour)
        if (available is Result.Success && !available.data)
            return Result.Error("This slot is already booked. Choose another time.")
        return bookingRepository.bookSlot(booking)
    }
}
