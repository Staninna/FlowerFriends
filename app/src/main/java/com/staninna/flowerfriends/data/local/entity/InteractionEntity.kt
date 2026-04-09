package com.staninna.flowerfriends.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.staninna.flowerfriends.domain.model.InteractionType

@Entity(
    tableName = "interactions",
    foreignKeys = [
        ForeignKey(
            entity = FriendEntity::class,
            parentColumns = ["id"],
            childColumns = ["friendId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("friendId")],
)
data class InteractionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val friendId: Long,
    val type: InteractionType,
    val happenedAt: Long,
    val note: String,
)
