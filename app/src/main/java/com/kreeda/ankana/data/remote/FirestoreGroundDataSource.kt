package com.kreeda.ankana.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.kreeda.ankana.core.Constants
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Booking
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreGroundDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun bookingsCollection(villageId: String) =
        firestore.collection(Constants.FIRESTORE_VILLAGES)
            .document(villageId)
            .collection(Constants.FIRESTORE_BOOKINGS)

    fun getBookingsForDate(villageId: String, date: String): Flow<Result<List<Booking>>> = callbackFlow {
        val listener = bookingsCollection(villageId)
            .whereEqualTo("date", date)
            .whereEqualTo("status", Constants.BOOKING_ACTIVE)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.message ?: "Failed to load bookings"))
                    return@addSnapshotListener
                }
                val bookings = snapshot?.documents?.mapNotNull { it.toObject(Booking::class.java) } ?: emptyList()
                trySend(Result.Success(bookings))
            }
        awaitClose { listener.remove() }
    }

    fun getMyBookings(teamId: String, villageId: String): Flow<Result<List<Booking>>> = callbackFlow {
        val listener = bookingsCollection(villageId)
            .whereEqualTo("teamId", teamId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.message ?: "Failed to load your bookings"))
                    return@addSnapshotListener
                }
                val bookings = snapshot?.documents?.mapNotNull { it.toObject(Booking::class.java) } ?: emptyList()
                trySend(Result.Success(bookings))
            }
        awaitClose { listener.remove() }
    }

    suspend fun bookSlot(villageId: String, booking: Booking): Result<String> = try {
        val ref = bookingsCollection(villageId).document()
        val bookingWithId = booking.copy(id = ref.id)
        ref.set(bookingWithId).await()
        Result.Success(ref.id)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to book slot", e)
    }

    suspend fun cancelBooking(villageId: String, bookingId: String): Result<Unit> = try {
        bookingsCollection(villageId).document(bookingId)
            .update("status", Constants.BOOKING_CANCELLED).await()
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to cancel booking", e)
    }

    suspend fun isSlotAvailable(villageId: String, date: String, hour: Int): Result<Boolean> = try {
        val snapshot = bookingsCollection(villageId)
            .whereEqualTo("date", date)
            .whereEqualTo("startHour", hour)
            .whereEqualTo("status", Constants.BOOKING_ACTIVE)
            .get().await()
        Result.Success(snapshot.isEmpty)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to check availability", e)
    }
}
