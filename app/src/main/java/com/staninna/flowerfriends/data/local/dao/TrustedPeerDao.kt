package com.staninna.flowerfriends.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.staninna.flowerfriends.data.local.entity.TrustedPeerEntity

@Dao
interface TrustedPeerDao {
    @Query("SELECT * FROM trusted_peers WHERE bloomId = :bloomId")
    suspend fun getByBloomId(bloomId: Long): TrustedPeerEntity?

    @Query("SELECT * FROM trusted_peers WHERE peerDeviceId = :deviceId")
    suspend fun getByPeerDeviceId(deviceId: String): TrustedPeerEntity?

    @Query("SELECT * FROM trusted_peers")
    suspend fun getAll(): List<TrustedPeerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(peer: TrustedPeerEntity): Long

    @Query("DELETE FROM trusted_peers WHERE bloomId = :bloomId")
    suspend fun deleteByBloomId(bloomId: Long)
}
