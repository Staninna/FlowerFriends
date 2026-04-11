package com.staninna.flowerfriends.domain.model

enum class RelationshipMode(
    val label: String,
    val helper: String,
) {
    NEARBY(
        label = "Nearby",
        helper = "Seeing each other matters most.",
    ),
    LONG_DISTANCE(
        label = "Long-distance",
        helper = "Calls and chats count most.",
    ),
    ONLINE(
        label = "Online",
        helper = "Digital contact is normal rhythm.",
    ),
    MIXED(
        label = "Mixed",
        helper = "In-person and online both work.",
    ),
}
