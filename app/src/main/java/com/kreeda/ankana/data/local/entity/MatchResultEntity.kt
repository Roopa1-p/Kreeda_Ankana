package com.kreeda.ankana.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "match_results")
data class MatchResultEntity(
    @PrimaryKey val id: String,
    val team1Id: String,
    val team1Name: String,
    val team2Id: String,
    val team2Name: String,
    val sport: String,
    val score1: String,
    val score2: String,
    val winnerId: String,
    val winnerName: String,
    val villageId: String,
    val date: String,
    val description: String,
    val challengeId: String,
    val createdAt: Long = System.currentTimeMillis()
)
