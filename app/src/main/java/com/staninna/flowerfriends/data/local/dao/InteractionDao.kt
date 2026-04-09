package com.staninna.flowerfriends.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.staninna.flowerfriends.data.local.entity.InteractionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InteractionDao {
    @Query("SELECT * FROM interactions WHERE friendId = :friendId ORDER BY happenedAt DESC")
    fun observeForFriend(friendId: Long): Flow<List<InteractionEntity>>

    @Query("SELECT COUNT(*) FROM interactions WHERE friendId = :friendId")
    suspend fun countForFriend(friendId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(interaction: InteractionEntity): Long
}
