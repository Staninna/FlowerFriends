package com.staninna.flowerfriends.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.staninna.flowerfriends.data.local.dao.BloomDao
import com.staninna.flowerfriends.data.local.dao.InteractionDao
import com.staninna.flowerfriends.data.local.dao.TrustedPeerDao
import com.staninna.flowerfriends.data.local.dao.VerifiedMeetingDao
import com.staninna.flowerfriends.data.local.entity.BloomEntity
import com.staninna.flowerfriends.data.local.entity.InteractionEntity
import com.staninna.flowerfriends.data.local.entity.TrustedPeerEntity
import com.staninna.flowerfriends.data.local.entity.VerifiedMeetingEntity

@Database(
    entities = [
        BloomEntity::class,
        InteractionEntity::class,
        TrustedPeerEntity::class,
        VerifiedMeetingEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
@TypeConverters(DatabaseConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bloomDao(): BloomDao
    abstract fun interactionDao(): InteractionDao
    abstract fun trustedPeerDao(): TrustedPeerDao
    abstract fun verifiedMeetingDao(): VerifiedMeetingDao
}
