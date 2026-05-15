package com.kreeda.ankana.domain.model

data class Challenge(
    val id: String = "",
    val challengerTeamId: String = "",
    val challengerTeamName: String = "",
    val challengeeTeamId: String = "",
    val challengeeTeamName: String = "",
    val sport: String = "",
    val proposedDate: String = "",   // "yyyy-MM-dd"
    val proposedTime: String = "",   // "HH:MM"
    val villageId: String = "",
    val status: String = "OPEN",  // OPEN | PENDING | ACCEPTED | DECLINED | COMPLETED
    val isPublic: Boolean = true,
    val description: String = "",
    val challengerUid: String = "",
    val challengeeUid: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
