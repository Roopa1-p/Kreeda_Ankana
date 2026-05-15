package com.kreeda.ankana.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.kreeda.ankana.core.Constants
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Tournament
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreTournamentDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun tournamentsCollection(villageId: String) =
        firestore.collection(Constants.FIRESTORE_VILLAGES)
            .document(villageId)
            .collection("tournaments")

    fun getTournaments(villageId: String): Flow<Result<List<Tournament>>> = callbackFlow {
        val listener = tournamentsCollection(villageId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.message ?: "Failed to load tournaments"))
                    return@addSnapshotListener
                }
                val tournaments = snapshot?.documents?.mapNotNull { it.toObject(Tournament::class.java) } ?: emptyList()
                trySend(Result.Success(tournaments))
            }
        awaitClose { listener.remove() }
    }

    suspend fun createTournament(villageId: String, tournament: Tournament): Result<String> = try {
        val ref = tournamentsCollection(villageId).document()
        val tournamentWithId = tournament.copy(id = ref.id)
        ref.set(tournamentWithId).await()
        Result.Success(ref.id)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to create tournament")
    }

    suspend fun joinTournament(villageId: String, tournamentId: String, teamId: String): Result<Unit> = try {
        val ref = tournamentsCollection(villageId).document(tournamentId)
        firestore.runTransaction { transaction ->
            val tournament = transaction.get(ref).toObject(Tournament::class.java)
                ?: throw Exception("Tournament not found")
            
            if (!tournament.teams.contains(teamId)) {
                val newTeams = tournament.teams + teamId
                transaction.update(ref, "teams", newTeams)
            }
        }.await()
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to join tournament")
    }
}
