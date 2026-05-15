package com.kreeda.ankana.domain.model

data class Tournament(
    val id: String = "",
    val name: String = "",
    val sport: String = "",
    val villageId: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val status: String = "UPCOMING", // UPCOMING, ONGOING, COMPLETED
    val teams: List<String> = emptyList(), // Team IDs
    val adminUid: String = "",
    val description: String = "",
    val winnerTeamId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
