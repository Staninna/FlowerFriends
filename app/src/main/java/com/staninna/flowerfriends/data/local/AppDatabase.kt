package com.staninna.flowerfriends.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.staninna.flowerfriends.data.local.dao.BloomDao
import com.staninna.flowerfriends.data.local.dao.InteractionDao
import com.staninna.flowerfriends.data.local.entity.BloomEntity
import com.staninna.flowerfriends.data.local.entity.InteractionEntity

@Database(
    entities = [BloomEntity::class, InteractionEntity::class],
    version = 6,
    exportSchema = false,
)
@TypeConverters(DatabaseConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bloomDao(): BloomDao
    abstract fun interactionDao(): InteractionDao
}
