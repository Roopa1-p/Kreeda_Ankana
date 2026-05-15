package com.kreeda.ankana.domain.model

data class TimeSlot(
    val hour: Int,
    val label: String,       // e.g. "6:00 AM - 7:00 AM"
    val isBooked: Boolean = false,
    val isMine: Boolean = false,
    val isPast: Boolean = false,
    val bookedByTeam: String = ""
)
