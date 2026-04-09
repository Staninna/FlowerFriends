package com.staninna.flowerfriends.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.staninna.flowerfriends.data.local.entity.BloomEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BloomDao {
    @Query("SELECT * FROM blooms")
    suspend fun getAll(): List<BloomEntity>

    @Query("SELECT * FROM blooms ORDER BY health ASC")
    fun observeBlooms(): Flow<List<BloomEntity>>

    @Query("SELECT * FROM blooms WHERE id = :bloomId")
    suspend fun getBloom(bloomId: Long): BloomEntity?

    @Query("SELECT COUNT(*) FROM blooms")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bloom: BloomEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(blooms: List<BloomEntity>)

    @Update
    suspend fun update(bloom: BloomEntity)

    @Query("DELETE FROM blooms WHERE id = :bloomId")
    suspend fun delete(bloomId: Long)
}
