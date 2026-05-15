package com.kreeda.ankana.domain.model

data class MatchResult(
    val id: String = "",
    val team1Id: String = "",
    val team1Name: String = "",
    val team2Id: String = "",
    val team2Name: String = "",
    val sport: String = "",
    val score1: String = "",
    val score2: String = "",
    val winnerId: String = "",
    val winnerName: String = "",
    val villageId: String = "",
    val date: String = "",
    val description: String = "",
    val challengeId: String = "",
    val tournamentId: String = "",
    val status: String = "UPCOMING", // UPCOMING, LIVE, FINISHED, PENDING_CONFIRMATION, CONFIRMED
    val postedByUid: String = "",
    val liveScore1: Int = 0,
    val liveScore2: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)
