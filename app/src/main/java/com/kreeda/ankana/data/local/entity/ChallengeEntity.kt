package com.kreeda.ankana.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "challenges")
data class ChallengeEntity(
    @PrimaryKey val id: String,
    val challengerTeamId: String,
    val challengerTeamName: String,
    val challengeeTeamId: String,
    val challengeeTeamName: String,
    val sport: String,
    val proposedDate: String,
    val proposedTime: String,
    val villageId: String,
    val status: String = "PENDING",
    val description: String,
    val challengerUid: String,
    val challengeeUid: String,
    val createdAt: Long = System.currentTimeMillis()
)
