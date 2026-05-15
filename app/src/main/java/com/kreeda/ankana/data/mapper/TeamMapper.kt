package com.kreeda.ankana.data.mapper

import com.kreeda.ankana.data.local.entity.TeamEntity
import com.kreeda.ankana.domain.model.Team

fun TeamEntity.toDomain() = Team(
    id = id, name = name, captainName = captainName,
    captainContact = captainContact, sport = sport,
    villageId = villageId, uid = uid,
    wins = wins, losses = losses, matchesPlayed = matchesPlayed,
    points = points, skillLevel = skillLevel,
    createdAt = createdAt
)

fun Team.toEntity() = TeamEntity(
    id = id, name = name, captainName = captainName,
    captainContact = captainContact, sport = sport,
    villageId = villageId, uid = uid,
    wins = wins, losses = losses, matchesPlayed = matchesPlayed,
    points = points, skillLevel = skillLevel,
    createdAt = createdAt
)
