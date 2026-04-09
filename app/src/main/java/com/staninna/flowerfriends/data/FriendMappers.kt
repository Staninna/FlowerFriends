package com.staninna.flowerfriends.data

import com.staninna.flowerfriends.data.local.entity.FriendEntity
import com.staninna.flowerfriends.data.local.entity.InteractionEntity
import com.staninna.flowerfriends.domain.model.Friend
import com.staninna.flowerfriends.domain.model.Interaction

fun FriendEntity.toDomain(): Friend = Friend(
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
    preferredContactMethod = preferredContactMethod,
    lastInPersonAt = lastInPersonAt,
    plannedDate = plannedDate,
    planNote = planNote,
    lastChattedAt = lastChattedAt,
    lastWaterWeekStartKey = lastWaterWeekStartKey,
)

fun Friend.toEntity(): FriendEntity = FriendEntity(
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
    preferredContactMethod = preferredContactMethod,
    lastInPersonAt = lastInPersonAt,
    plannedDate = plannedDate,
    planNote = planNote,
    lastChattedAt = lastChattedAt,
    lastWaterWeekStartKey = lastWaterWeekStartKey,
)

fun Interaction.toEntity(): InteractionEntity = InteractionEntity(
    id = id,
    friendId = friendId,
    type = type,
    happenedAt = happenedAt,
    note = note,
)
