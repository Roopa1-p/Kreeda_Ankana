package com.kreeda.ankana.domain.model

data class Team(
    val id: String = "",
    val name: String = "",
    val captainName: String = "",
    val captainContact: String = "",
    val sport: String = "",
    val villageId: String = "",
    val uid: String = "",
    val wins: Int = 0,
    val losses: Int = 0,
    val matchesPlayed: Int = 0,
    val points: Int = 0,
    val skillLevel: Int = 1, // 1-5 for AI recommendation
    val createdAt: Long = System.currentTimeMillis()
)
