package com.staninna.flowerfriends.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.staninna.flowerfriends.data.local.dao.FriendDao
import com.staninna.flowerfriends.data.local.dao.InteractionDao
import com.staninna.flowerfriends.data.local.entity.FriendEntity
import com.staninna.flowerfriends.data.local.entity.InteractionEntity

@Database(
    entities = [FriendEntity::class, InteractionEntity::class],
    version = 4,
    exportSchema = false,
)
@TypeConverters(DatabaseConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun friendDao(): FriendDao
    abstract fun interactionDao(): InteractionDao
}
