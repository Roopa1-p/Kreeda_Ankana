package com.kreeda.ankana.data.local.dao

import androidx.room.*
import com.kreeda.ankana.data.local.entity.TeamEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TeamDao {
    @Query("SELECT * FROM teams WHERE id = :teamId")
    fun getTeam(teamId: String): Flow<TeamEntity?>

    @Query("SELECT * FROM teams WHERE villageId = :villageId")
    fun getTeamsByVillage(villageId: String): Flow<List<TeamEntity>>

    @Query("SELECT * FROM teams WHERE uid = :uid LIMIT 1")
    suspend fun getTeamByUid(uid: String): TeamEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeam(team: TeamEntity)

    @Update
    suspend fun updateTeam(team: TeamEntity)

    @Delete
    suspend fun deleteTeam(team: TeamEntity)
}
