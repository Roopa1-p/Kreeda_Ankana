package com.kreeda.ankana.domain.repository

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Booking
import kotlinx.coroutines.flow.Flow

interface BookingRepository {
    fun getBookingsForDate(villageId: String, date: String): Flow<Result<List<Booking>>>
    fun getMyBookings(teamId: String): Flow<Result<List<Booking>>>
    suspend fun bookSlot(booking: Booking): Result<String>
    suspend fun cancelBooking(bookingId: String, villageId: String): Result<Unit>
    suspend fun isSlotAvailable(villageId: String, date: String, hour: Int): Result<Boolean>
}
