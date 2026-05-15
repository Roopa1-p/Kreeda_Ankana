package com.kreeda.ankana.domain.model

data class Booking(
    val id: String = "",
    val teamId: String = "",
    val teamName: String = "",
    val villageId: String = "",
    val date: String = "",          // "yyyy-MM-dd"
    val startHour: Int = 6,         // 6 = 6 AM
    val endHour: Int = 7,
    val sport: String = "",
    val status: String = "ACTIVE",  // ACTIVE | CANCELLED
    val uid: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
