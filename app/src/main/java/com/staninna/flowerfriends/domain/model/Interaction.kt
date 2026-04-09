package com.staninna.flowerfriends.domain.model

data class Interaction(
    val id: Long,
    val bloomId: Long,
    val type: InteractionType,
    val happenedAt: Long,
    val note: String,
)
