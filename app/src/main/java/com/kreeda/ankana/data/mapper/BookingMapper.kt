package com.kreeda.ankana.data.mapper

import com.kreeda.ankana.data.local.entity.BookingEntity
import com.kreeda.ankana.domain.model.Booking

fun BookingEntity.toDomain() = Booking(
    id = id, teamId = teamId, teamName = teamName,
    villageId = villageId, date = date,
    startHour = startHour, endHour = endHour,
    sport = sport, status = status, uid = uid, createdAt = createdAt
)

fun Booking.toEntity() = BookingEntity(
    id = id, teamId = teamId, teamName = teamName,
    villageId = villageId, date = date,
    startHour = startHour, endHour = endHour,
    sport = sport, status = status, uid = uid, createdAt = createdAt
)
