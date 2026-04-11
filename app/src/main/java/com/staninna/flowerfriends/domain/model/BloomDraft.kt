package com.staninna.flowerfriends.domain.model

data class BloomDraft(
    val name: String,
    val flowerType: FlowerType,
    val seeEveryDays: Int,
    val contactLookupKey: String?,
    val relationshipMode: RelationshipMode,
    val profileNote: String,
)
