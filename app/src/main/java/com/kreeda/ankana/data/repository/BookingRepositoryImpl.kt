package com.kreeda.ankana.data.repository

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.data.local.dao.BookingDao
import com.kreeda.ankana.data.mapper.toDomain
import com.kreeda.ankana.data.mapper.toEntity
import com.kreeda.ankana.data.remote.FirestoreGroundDataSource
import com.kreeda.ankana.domain.model.Booking
import com.kreeda.ankana.domain.repository.BookingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookingRepositoryImpl @Inject constructor(
    private val bookingDao: BookingDao,
    private val firestoreGround: FirestoreGroundDataSource
) : BookingRepository {

    override fun getBookingsForDate(villageId: String, date: String): Flow<Result<List<Booking>>> {
        return firestoreGround.getBookingsForDate(villageId, date).onEach { result ->
            if (result is Result.Success) {
                result.data.forEach { bookingDao.insertBooking(it.toEntity()) }
            }
        }
    }

    override fun getMyBookings(teamId: String): Flow<Result<List<Booking>>> {
        // Serve from Room for offline support
        return bookingDao.getMyBookings(teamId).map { entities ->
            Result.Success(entities.map { it.toDomain() })
        }
    }

    override suspend fun bookSlot(booking: Booking): Result<String> {
        val result = firestoreGround.bookSlot(booking.villageId, booking)
        if (result is Result.Success) {
            bookingDao.insertBooking(booking.copy(id = result.data).toEntity())
        }
        return result
    }

    override suspend fun cancelBooking(bookingId: String, villageId: String): Result<Unit> {
        val result = firestoreGround.cancelBooking(villageId, bookingId)
        if (result is Result.Success) {
            bookingDao.cancelBooking(bookingId)
        }
        return result
    }

    override suspend fun isSlotAvailable(villageId: String, date: String, hour: Int): Result<Boolean> =
        firestoreGround.isSlotAvailable(villageId, date, hour)
}
