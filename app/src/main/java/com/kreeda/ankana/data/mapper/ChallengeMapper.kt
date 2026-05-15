package com.kreeda.ankana.data.mapper

import com.kreeda.ankana.data.local.entity.ChallengeEntity
import com.kreeda.ankana.domain.model.Challenge

fun ChallengeEntity.toDomain() = Challenge(
    id = id, challengerTeamId = challengerTeamId,
    challengerTeamName = challengerTeamName,
    challengeeTeamId = challengeeTeamId,
    challengeeTeamName = challengeeTeamName,
    sport = sport, proposedDate = proposedDate,
    proposedTime = proposedTime, villageId = villageId,
    status = status, description = description,
    challengerUid = challengerUid, challengeeUid = challengeeUid,
    createdAt = createdAt
)

fun Challenge.toEntity() = ChallengeEntity(
    id = id, challengerTeamId = challengerTeamId,
    challengerTeamName = challengerTeamName,
    challengeeTeamId = challengeeTeamId,
    challengeeTeamName = challengeeTeamName,
    sport = sport, proposedDate = proposedDate,
    proposedTime = proposedTime, villageId = villageId,
    status = status, description = description,
    challengerUid = challengerUid, challengeeUid = challengeeUid,
    createdAt = createdAt
)
