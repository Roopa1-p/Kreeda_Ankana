package com.kreeda.ankana.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.kreeda.ankana.core.Constants
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Challenge
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreChallengeDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun challengesCollection(villageId: String) =
        firestore.collection(Constants.FIRESTORE_VILLAGES)
            .document(villageId)
            .collection(Constants.FIRESTORE_CHALLENGES)

    fun getChallenges(villageId: String): Flow<Result<List<Challenge>>> = callbackFlow {
        val listener = challengesCollection(villageId)
            .whereIn("status", listOf("OPEN", "PENDING"))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.message ?: "Failed to load challenges"))
                    return@addSnapshotListener
                }
                val challenges = snapshot?.documents?.mapNotNull { it.toObject(Challenge::class.java) }
                    ?: emptyList()
                trySend(Result.Success(challenges))
            }
        awaitClose { listener.remove() }
    }

    suspend fun acceptOpenChallenge(
        villageId: String, 
        challengeId: String, 
        teamId: String, 
        teamName: String,
        uid: String
    ): Result<Unit> = try {
        challengesCollection(villageId).document(challengeId).update(
            "challengeeTeamId", teamId,
            "challengeeTeamName", teamName,
            "challengeeUid", uid,
            "status", "ACCEPTED"
        ).await()
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to accept challenge")
    }

    fun getMyChallenges(teamId: String, villageId: String): Flow<Result<List<Challenge>>> = callbackFlow {
        val listener = challengesCollection(villageId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.message ?: "Failed to load challenges"))
                    return@addSnapshotListener
                }
                val challenges = snapshot?.documents
                    ?.mapNotNull { it.toObject(Challenge::class.java) }
                    ?.filter { it.challengerTeamId == teamId || it.challengeeTeamId == teamId }
                    ?: emptyList()
                trySend(Result.Success(challenges))
            }
        awaitClose { listener.remove() }
    }

    suspend fun postChallenge(villageId: String, challenge: Challenge): Result<String> = try {
        val ref = challengesCollection(villageId).document()
        val challengeWithId = challenge.copy(id = ref.id)
        ref.set(challengeWithId).await()
        Result.Success(ref.id)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to post challenge", e)
    }

    suspend fun updateStatus(villageId: String, challengeId: String, status: String): Result<Unit> = try {
        challengesCollection(villageId).document(challengeId)
            .update("status", status).await()
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to update challenge", e)
    }

    suspend fun getChallenge(villageId: String, challengeId: String): Result<Challenge> = try {
        val doc = challengesCollection(villageId).document(challengeId).get().await()
        val challenge = doc.toObject(Challenge::class.java)
            ?: return Result.Error("Challenge not found")
        Result.Success(challenge)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to get challenge", e)
    }
}
