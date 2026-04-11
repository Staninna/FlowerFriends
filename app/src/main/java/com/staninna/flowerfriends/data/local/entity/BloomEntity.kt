package com.staninna.flowerfriends.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.domain.model.PreferredContactMethod
import com.staninna.flowerfriends.domain.model.RelationshipMode

@Entity(tableName = "blooms")
data class BloomEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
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
