package com.kreeda.ankana.domain.usecase.booking

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.repository.BookingRepository
import javax.inject.Inject

class CancelBookingUseCase @Inject constructor(
    private val bookingRepository: BookingRepository
) {
    suspend operator fun invoke(bookingId: String, villageId: String): Result<Unit> {
        if (bookingId.isBlank()) return Result.Error("Invalid booking")
        return bookingRepository.cancelBooking(bookingId, villageId)
    }
}
