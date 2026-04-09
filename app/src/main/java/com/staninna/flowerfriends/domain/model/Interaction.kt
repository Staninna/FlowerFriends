package com.staninna.flowerfriends.domain.model

data class Interaction(
    val id: Long,
    val friendId: Long,
    val type: InteractionType,
    val happenedAt: Long,
    val note: String,
)
