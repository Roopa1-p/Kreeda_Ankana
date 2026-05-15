package com.kreeda.ankana.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teams")
data class TeamEntity(
    @PrimaryKey val id: String,
    val name: String,
    val captainName: String,
    val captainContact: String,
    val sport: String,
    val villageId: String,
    val uid: String,
    val wins: Int = 0,
    val losses: Int = 0,
    val matchesPlayed: Int = 0,
    val points: Int = 0,
    val skillLevel: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)
