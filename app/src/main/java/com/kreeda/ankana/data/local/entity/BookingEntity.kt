package com.kreeda.ankana.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val teamId: String,
    val teamName: String,
    val villageId: String,
    val date: String,
    val startHour: Int,
    val endHour: Int,
    val sport: String,
    val status: String = "ACTIVE",
    val uid: String,
    val createdAt: Long = System.currentTimeMillis()
)
