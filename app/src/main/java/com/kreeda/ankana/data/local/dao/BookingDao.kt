package com.kreeda.ankana.data.local.dao

import androidx.room.*
import com.kreeda.ankana.data.local.entity.BookingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings WHERE villageId = :villageId AND date = :date AND status = 'ACTIVE'")
    fun getBookingsForDate(villageId: String, date: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE teamId = :teamId ORDER BY createdAt DESC")
    fun getMyBookings(teamId: String): Flow<List<BookingEntity>>

    @Query("SELECT COUNT(*) FROM bookings WHERE villageId = :villageId AND date = :date AND startHour = :hour AND status = 'ACTIVE'")
    suspend fun countBookingsForSlot(villageId: String, date: String, hour: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity)

    @Query("UPDATE bookings SET status = 'CANCELLED' WHERE id = :bookingId")
    suspend fun cancelBooking(bookingId: String)

    @Query("DELETE FROM bookings WHERE villageId = :villageId AND date < :cutoffDate")
    suspend fun deleteOldBookings(villageId: String, cutoffDate: String)
}
