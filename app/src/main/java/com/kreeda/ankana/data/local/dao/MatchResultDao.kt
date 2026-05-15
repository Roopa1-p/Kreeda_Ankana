package com.kreeda.ankana.data.local.dao

import androidx.room.*
import com.kreeda.ankana.data.local.entity.MatchResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchResultDao {
    @Query("SELECT * FROM match_results WHERE villageId = :villageId ORDER BY createdAt DESC")
    fun getMatchResults(villageId: String): Flow<List<MatchResultEntity>>

    @Query("SELECT * FROM match_results WHERE team1Id = :teamId OR team2Id = :teamId ORDER BY createdAt DESC")
    fun getTeamHistory(teamId: String): Flow<List<MatchResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchResult(result: MatchResultEntity)
}
