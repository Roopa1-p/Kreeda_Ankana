package com.kreeda.ankana.data.local.dao

import androidx.room.*
import com.kreeda.ankana.data.local.entity.ChallengeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenges WHERE villageId = :villageId ORDER BY createdAt DESC")
    fun getChallenges(villageId: String): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges WHERE challengerTeamId = :teamId OR challengeeTeamId = :teamId ORDER BY createdAt DESC")
    fun getMyChallenges(teamId: String): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges WHERE id = :id LIMIT 1")
    suspend fun getChallenge(id: String): ChallengeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: ChallengeEntity)

    @Query("UPDATE challenges SET status = :status WHERE id = :id")
    suspend fun updateChallengeStatus(id: String, status: String)
}
