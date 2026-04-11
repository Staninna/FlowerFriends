package com.staninna.flowerfriends.domain.model

data class Bloom(
    val id: Long,
    val name: String,
    val nickname: String?,
    val flowerType: FlowerType,
    val seeEveryDays: Int,
    val health: Double,
    val healthUpdatedAt: String,
    val phoneNumber: String?,
    val email: String?,
    val address: String?,
    val birthday: String?,
    val contactLookupKey: String?,
    val preferredContactMethod: PreferredContactMethod?,
    val relationshipMode: RelationshipMode,
    val lastInPersonAt: String?,
    val plannedDate: String?,
    val planNote: String,
    val lastChattedAt: String?,
    val lastWaterWeekStartKey: String?,
    val snoozedUntil: String?,
)
