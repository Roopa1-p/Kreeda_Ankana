package com.kreeda.ankana.data.mapper

import com.kreeda.ankana.data.local.entity.MatchResultEntity
import com.kreeda.ankana.domain.model.MatchResult

fun MatchResultEntity.toDomain() = MatchResult(
    id = id, team1Id = team1Id, team1Name = team1Name,
    team2Id = team2Id, team2Name = team2Name,
    sport = sport, score1 = score1, score2 = score2,
    winnerId = winnerId, winnerName = winnerName,
    villageId = villageId, date = date,
    description = description, challengeId = challengeId,
    createdAt = createdAt
)

fun MatchResult.toEntity() = MatchResultEntity(
    id = id, team1Id = team1Id, team1Name = team1Name,
    team2Id = team2Id, team2Name = team2Name,
    sport = sport, score1 = score1, score2 = score2,
    winnerId = winnerId, winnerName = winnerName,
    villageId = villageId, date = date,
    description = description, challengeId = challengeId,
    createdAt = createdAt
)
