package com.kreeda.ankana.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.kreeda.ankana.core.Constants
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.Team
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreTeamDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun teamsCollection(villageId: String) =
        firestore.collection(Constants.FIRESTORE_VILLAGES)
            .document(villageId)
            .collection(Constants.FIRESTORE_TEAMS)

    private fun usersCollection() = firestore.collection(Constants.FIRESTORE_USERS)

    fun getTeam(villageId: String, teamId: String): Flow<Result<Team>> = callbackFlow {
        val listener = teamsCollection(villageId).document(teamId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.message ?: "Failed to load team"))
                    return@addSnapshotListener
                }
                val team = snapshot?.toObject(Team::class.java)
                if (team != null) trySend(Result.Success(team))
                else trySend(Result.Error("Team not found"))
            }
        awaitClose { listener.remove() }
    }

    fun getTeamsByVillage(villageId: String): Flow<Result<List<Team>>> = callbackFlow {
        val listener = teamsCollection(villageId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.message ?: "Failed to load teams"))
                    return@addSnapshotListener
                }
                val teams = snapshot?.documents?.mapNotNull { it.toObject(Team::class.java) } ?: emptyList()
                trySend(Result.Success(teams))
            }
        awaitClose { listener.remove() }
    }

    suspend fun createTeam(villageId: String, team: Team): Result<String> = try {
        val ref = teamsCollection(villageId).document()
        val teamWithId = team.copy(id = ref.id)
        ref.set(teamWithId).await()
        // Store user → team mapping
        usersCollection().document(team.uid).set(
            mapOf("teamId" to ref.id, "villageId" to villageId, "email" to "")
        ).await()
        Result.Success(ref.id)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to create team", e)
    }

    suspend fun updateTeam(villageId: String, team: Team): Result<Unit> = try {
        // 1. Get current mapping to check if village changed
        val userDoc = usersCollection().document(team.uid).get().await()
        val oldVillageId = userDoc.getString("villageId") ?: ""

        if (oldVillageId.isNotEmpty() && oldVillageId != villageId) {
            // Village changed: Delete from old location
            teamsCollection(oldVillageId).document(team.id).delete().await()
        }

        // 2. Update/Set in new location
        teamsCollection(villageId).document(team.id).set(team).await()

        // 3. Update user doc mapping
        usersCollection().document(team.uid).update(
            "villageId", villageId,
            "teamId", team.id
        ).await()

        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to update team", e)
    }

    suspend fun getTeamByUid(uid: String): Result<Team?> = try {
        val userDoc = usersCollection().document(uid).get().await()
        val teamId = userDoc.getString("teamId") ?: return Result.Success(null)
        val villageId = userDoc.getString("villageId") ?: return Result.Success(null)
        val teamDoc = teamsCollection(villageId).document(teamId).get().await()
        Result.Success(teamDoc.toObject(Team::class.java))
    } catch (e: Exception) {
        Result.Error(e.message ?: "Failed to get team", e)
    }
}
