package com.staninna.flowerfriends.data

import com.staninna.flowerfriends.data.local.entity.BloomEntity
import com.staninna.flowerfriends.data.local.entity.InteractionEntity
import com.staninna.flowerfriends.domain.model.Bloom
import com.staninna.flowerfriends.domain.model.Interaction

fun BloomEntity.toDomain(): Bloom = Bloom(
    id = id,
    name = name,
    nickname = nickname,
    flowerType = flowerType,
    seeEveryDays = seeEveryDays,
    health = health,
    healthUpdatedAt = healthUpdatedAt,
    phoneNumber = phoneNumber,
    email = email,
    address = address,
    birthday = birthday,
    contactLookupKey = contactLookupKey,
    preferredContactMethod = preferredContactMethod,
    relationshipMode = relationshipMode,
    lastInPersonAt = lastInPersonAt,
    plannedDate = plannedDate,
    planNote = planNote,
    lastChattedAt = lastChattedAt,
    lastWaterWeekStartKey = lastWaterWeekStartKey,
    snoozedUntil = snoozedUntil,
)

fun Bloom.toEntity(): BloomEntity = BloomEntity(
    id = id,
    name = name,
    nickname = nickname,
    flowerType = flowerType,
    seeEveryDays = seeEveryDays,
    health = health,
    healthUpdatedAt = healthUpdatedAt,
    phoneNumber = phoneNumber,
    email = email,
    address = address,
    birthday = birthday,
    contactLookupKey = contactLookupKey,
    preferredContactMethod = preferredContactMethod,
    relationshipMode = relationshipMode,
    lastInPersonAt = lastInPersonAt,
    plannedDate = plannedDate,
    planNote = planNote,
    lastChattedAt = lastChattedAt,
    lastWaterWeekStartKey = lastWaterWeekStartKey,
    snoozedUntil = snoozedUntil,
)

fun Interaction.toEntity(): InteractionEntity = InteractionEntity(
    id = id,
    bloomId = bloomId,
    type = type,
    happenedAt = happenedAt,
    note = note,
)
