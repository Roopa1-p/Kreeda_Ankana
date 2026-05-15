package com.kreeda.ankana.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.kreeda.ankana.core.Constants
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.MatchResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreScoreDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun matchesCollection(villageId: String) =
        firestore.collection(Constants.FIRESTORE_VILLAGES)
            .document(villageId)
            .collection(Constants.FIRESTORE_MATCHES)

    private fun teamsCollection(villageId: String) =
        firestore.collection(Constants.FIRESTORE_VILLAGES)
            .document(villageId)
            .collection(Constants.FIRESTORE_TEAMS)

    private fun challengesCollection(villageId: String) =
        firestore.collection(Constants.FIRESTORE_VILLAGES)
            .document(villageId)
            .collection(Constants.FIRESTORE_CHALLENGES)

    fun getMatchResults(villageId: String): Flow<Result<List<MatchResult>>> = callbackFlow {
        val listener = matchesCollection(villageId)
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.message ?: "Failed to load scores"))
                    return@addSnapshotListener
                }
                val results = snapshot?.documents?.mapNotNull { it.toObject(MatchResult::class.java) }
                    ?.filter { it.status == "CONFIRMED" || it.status == "FINISHED" } ?: emptyList()
                trySend(Result.Success(results))
            }
        awaitClose { listener.remove() }
    }

    fun getLiveMatches(villageId: String): Flow<Result<List<MatchResult>>> = callbackFlow {
        val listener = matchesCollection(villageId)
            .whereEqualTo("status", "LIVE")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.message ?: "Failed to load live scores"))
                    return@addSnapshotListener
                }
                val results = snapshot?.documents?.mapNotNull { it.toObject(MatchResult::class.java) } ?: emptyList()
                trySend(Result.Success(results))
            }
        awaitClose { listener.remove() }
    }

    suspend fun updateLiveScore(villageId: String, matchId: String, score1: Int, score2: Int): Result<Unit> = try {
        matchesCollection(villageId).document(matchId).update(
            "liveScore1", score1,
            "liveScore2", score2,
            "lastUpdated", System.currentTimeMillis()
        ).await()
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to update live score")
    }

    fun getLeaderboard(villageId: String): Flow<Result<List<com.kreeda.ankana.domain.model.Team>>> = callbackFlow {
        val listener = teamsCollection(villageId)
            .orderBy("points", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .orderBy("wins", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.message ?: "Failed to load leaderboard"))
                    return@addSnapshotListener
                }
                val teams = snapshot?.documents?.mapNotNull { it.toObject(com.kreeda.ankana.domain.model.Team::class.java) } ?: emptyList()
                trySend(Result.Success(teams))
            }
        awaitClose { listener.remove() }
    }

    fun getPendingResults(villageId: String, teamId: String): Flow<Result<List<MatchResult>>> = callbackFlow {
        val listener = matchesCollection(villageId)
            .whereEqualTo("status", "PENDING")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.message ?: "Failed to load pending scores"))
                    return@addSnapshotListener
                }
                val results = snapshot?.documents?.mapNotNull { it.toObject(MatchResult::class.java) }
                    ?.filter { (it.team1Id == teamId || it.team2Id == teamId) } ?: emptyList()
                trySend(Result.Success(results))
            }
        awaitClose { listener.remove() }
    }

    fun getTeamMatchHistory(teamId: String, villageId: String): Flow<Result<List<MatchResult>>> = callbackFlow {
        val query = if (villageId.isNotBlank()) {
            matchesCollection(villageId).whereEqualTo("status", "CONFIRMED")
        } else {
            firestore.collectionGroup(Constants.FIRESTORE_MATCHES).whereEqualTo("status", "CONFIRMED")
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Result.Error(error.message ?: "Failed to load match history"))
                return@addSnapshotListener
            }
            val results = snapshot?.documents?.mapNotNull { it.toObject(MatchResult::class.java) }
                ?.filter { it.team1Id == teamId || it.team2Id == teamId } ?: emptyList()
            trySend(Result.Success(results))
        }
        awaitClose { listener.remove() }
    }

    suspend fun postMatchResult(villageId: String, matchResult: MatchResult): Result<String> = try {
        val ref = matchesCollection(villageId).document()
        val resultWithId = matchResult.copy(id = ref.id, status = "PENDING")
        ref.set(resultWithId).await()
        Result.Success(ref.id)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to post score", e)
    }

    suspend fun confirmMatchResult(villageId: String, matchId: String): Result<Unit> = try {
        firestore.runTransaction { transaction ->
            val matchRef = matchesCollection(villageId).document(matchId)
            val match = transaction.get(matchRef).toObject(MatchResult::class.java) ?: throw Exception("Match not found")
            
            if (match.status == "CONFIRMED") return@runTransaction

            // 1. Update match status
            transaction.update(matchRef, "status", "CONFIRMED")

            // 2. Update challenge status
            if (match.challengeId.isNotBlank()) {
                val challengeRef = challengesCollection(villageId).document(match.challengeId)
                transaction.update(challengeRef, "status", "COMPLETED")
            }

            // 3. Update team stats
            val team1Ref = teamsCollection(villageId).document(match.team1Id)
            val team2Ref = teamsCollection(villageId).document(match.team2Id)

            val s1 = match.score1.toIntOrNull() ?: 0
            val s2 = match.score2.toIntOrNull() ?: 0

            val winnerRef = when {
                s1 > s2 -> team1Ref
                s2 > s1 -> team2Ref
                else -> null
            }
            val loserRef = when {
                s1 > s2 -> team2Ref
                s2 > s1 -> team1Ref
                else -> null
            }

            // Team 1
            transaction.update(team1Ref, "matchesPlayed", com.google.firebase.firestore.FieldValue.increment(1))
            if (winnerRef == team1Ref) {
                transaction.update(team1Ref, "wins", com.google.firebase.firestore.FieldValue.increment(1))
                transaction.update(team1Ref, "points", com.google.firebase.firestore.FieldValue.increment(3))
            } else if (loserRef == team1Ref) {
                transaction.update(team1Ref, "losses", com.google.firebase.firestore.FieldValue.increment(1))
            } else {
                // Draw
                transaction.update(team1Ref, "points", com.google.firebase.firestore.FieldValue.increment(1))
            }

            // Team 2
            transaction.update(team2Ref, "matchesPlayed", com.google.firebase.firestore.FieldValue.increment(1))
            if (winnerRef == team2Ref) {
                transaction.update(team2Ref, "wins", com.google.firebase.firestore.FieldValue.increment(1))
                transaction.update(team2Ref, "points", com.google.firebase.firestore.FieldValue.increment(3))
            } else if (loserRef == team2Ref) {
                transaction.update(team2Ref, "losses", com.google.firebase.firestore.FieldValue.increment(1))
            } else {
                // Draw
                transaction.update(team2Ref, "points", com.google.firebase.firestore.FieldValue.increment(1))
            }
        }.await()
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to confirm score", e)
    }
}
