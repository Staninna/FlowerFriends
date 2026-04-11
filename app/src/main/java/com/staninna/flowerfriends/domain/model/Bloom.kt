package com.staninna.flowerfriends.domain.model

data class Bloom(
    val id: Long,
    val name: String,
    val flowerType: FlowerType,
    val seeEveryDays: Int,
    val health: Double,
    val healthUpdatedAt: String,
    val contactLookupKey: String?,
    val relationshipMode: RelationshipMode,
    val profileNote: String,
    val lastInPersonAt: String?,
    val plannedDate: String?,
    val planNote: String,
    val lastChattedAt: String?,
    val lastWaterWeekStartKey: String?,
    val snoozedUntil: String?,
)
