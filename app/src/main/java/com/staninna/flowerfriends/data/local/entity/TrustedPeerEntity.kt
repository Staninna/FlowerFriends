package com.staninna.flowerfriends.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "trusted_peers",
    foreignKeys = [
        ForeignKey(
            entity = BloomEntity::class,
            parentColumns = ["id"],
            childColumns = ["bloomId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("bloomId", unique = true)],
)
data class TrustedPeerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bloomId: Long,
    val peerDeviceId: String,
    val peerPublicKey: String,
    val pairedAt: Long,
)
