package com.staninna.flowerfriends.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "verified_meetings",
    foreignKeys = [
        ForeignKey(
            entity = BloomEntity::class,
            parentColumns = ["id"],
            childColumns = ["bloomId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("bloomId"), Index("nonce", unique = true)],
)
data class VerifiedMeetingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bloomId: Long,
    val peerDeviceId: String,
    val verifiedAt: Long,
    val nonce: String,
)
