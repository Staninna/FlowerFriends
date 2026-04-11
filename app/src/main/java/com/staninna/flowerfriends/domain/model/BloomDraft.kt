package com.staninna.flowerfriends.domain.model

data class BloomDraft(
    val name: String,
    val nickname: String?,
    val flowerType: FlowerType,
    val seeEveryDays: Int,
    val phoneNumber: String?,
    val email: String?,
    val address: String?,
    val birthday: String?,
    val contactLookupKey: String?,
    val preferredContactMethod: PreferredContactMethod?,
    val relationshipMode: RelationshipMode,
)
