package com.staninna.flowerfriends.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.staninna.flowerfriends.data.local.entity.InteractionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InteractionDao {
    @Query("SELECT * FROM interactions WHERE bloomId = :bloomId ORDER BY happenedAt DESC")
    fun observeForBloom(bloomId: Long): Flow<List<InteractionEntity>>

    @Query("SELECT * FROM interactions WHERE bloomId = :bloomId ORDER BY happenedAt DESC LIMIT :limit")
    fun observeRecentForBloom(bloomId: Long, limit: Int): Flow<List<InteractionEntity>>

    @Query("SELECT COUNT(*) FROM interactions WHERE bloomId = :bloomId")
    suspend fun countForBloom(bloomId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(interaction: InteractionEntity): Long
}
