package com.staninna.flowerfriends.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.staninna.flowerfriends.data.local.entity.VerifiedMeetingEntity

@Dao
interface VerifiedMeetingDao {
    @Query("SELECT * FROM verified_meetings WHERE bloomId = :bloomId ORDER BY verifiedAt DESC")
    suspend fun getByBloomId(bloomId: Long): List<VerifiedMeetingEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM verified_meetings WHERE nonce = :nonce)")
    suspend fun nonceExists(nonce: String): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(meeting: VerifiedMeetingEntity): Long

    @Query("DELETE FROM verified_meetings WHERE bloomId = :bloomId")
    suspend fun deleteByBloomId(bloomId: Long)
}
