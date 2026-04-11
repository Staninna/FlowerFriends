package com.staninna.flowerfriends.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.domain.model.RelationshipMode

@Entity(tableName = "blooms")
data class BloomEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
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
