package com.staninna.flowerfriends.data.repository

import androidx.room.withTransaction
import com.staninna.flowerfriends.data.bootstrap.buildSeedBlooms
import com.staninna.flowerfriends.data.local.AppDatabase
import com.staninna.flowerfriends.data.toDomain
import com.staninna.flowerfriends.data.toEntity
import com.staninna.flowerfriends.domain.BloomCare
import com.staninna.flowerfriends.domain.model.Bloom
import com.staninna.flowerfriends.domain.model.BloomDraft
import com.staninna.flowerfriends.domain.model.Interaction
import com.staninna.flowerfriends.domain.model.InteractionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class BloomRepository(
    private val database: AppDatabase,
) {
    private val bloomDao = database.bloomDao()
    private val interactionDao = database.interactionDao()

    fun observeBlooms(): Flow<List<Bloom>> = bloomDao.observeBlooms().map { entities ->
        val today = LocalDate.now()
        entities
            .map { it.toDomain() }
            .map { BloomCare.reconcile(it, today) }
            .sortedBy { it.health }
    }

    suspend fun currentBlooms(): List<Bloom> {
        val today = LocalDate.now()
        return bloomDao.getAll()
            .map { it.toDomain() }
            .map { BloomCare.reconcile(it, today) }
            .sortedBy { it.health }
    }

    fun observeRecentInteractions(
        bloomId: Long,
        limit: Int = 5,
    ): Flow<List<Interaction>> = interactionDao.observeRecentForBloom(bloomId, limit).map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun seedIfEmpty() {
        if (bloomDao.count() > 0) return

        val today = BloomCare.todayKey()
        bloomDao.insertAll(
            buildSeedBlooms(today).map { it.toEntity() },
        )
    }

    suspend fun refreshHealth() {
        val today = LocalDate.now()
        database.withTransaction {
            bloomDao.getAll().forEach { entity ->
                val refreshed = BloomCare.reconcile(entity.toDomain(), today).toEntity()
                if (refreshed.health != entity.health || refreshed.healthUpdatedAt != entity.healthUpdatedAt) {
                    bloomDao.update(refreshed)
                }
            }
        }
    }

    suspend fun addBloom(draft: BloomDraft): Long {
        val today = BloomCare.todayKey()
        return bloomDao.insert(
            Bloom(
                id = 0,
                name = draft.name,
                flowerType = draft.flowerType,
                seeEveryDays = draft.seeEveryDays,
                health = 80.0,
                healthUpdatedAt = today,
                contactLookupKey = draft.contactLookupKey,
                relationshipMode = draft.relationshipMode,
                profileNote = draft.profileNote,
                lastInPersonAt = null,
                plannedDate = null,
                planNote = "",
                lastChattedAt = null,
                lastWaterWeekStartKey = null,
                snoozedUntil = null,
            ).toEntity(),
        )
    }

    suspend fun updateBloom(
        bloomId: Long,
        draft: BloomDraft,
    ) {
        database.withTransaction {
            val current = bloomDao.getBloom(bloomId)?.toDomain() ?: return@withTransaction
            bloomDao.update(
                current.copy(
                    name = draft.name,
                    flowerType = draft.flowerType,
                    seeEveryDays = draft.seeEveryDays,
                    contactLookupKey = draft.contactLookupKey,
                    relationshipMode = draft.relationshipMode,
                    profileNote = draft.profileNote,
                ).toEntity(),
            )
        }
    }

    suspend fun deleteBloom(bloomId: Long) {
        bloomDao.delete(bloomId)
    }

    suspend fun logCheckIn(bloomId: Long) {
        logInteraction(bloomId, InteractionType.TEXTED)
    }

    suspend fun savePlan(bloomId: Long, plannedDate: String, note: String) {
        database.withTransaction {
            val current = bloomDao.getBloom(bloomId)?.toDomain() ?: return@withTransaction
            bloomDao.update(
                current.copy(
                    plannedDate = plannedDate,
                    planNote = note,
                ).toEntity(),
            )
        }
    }

    suspend fun clearPlan(bloomId: Long) {
        database.withTransaction {
            val current = bloomDao.getBloom(bloomId)?.toDomain() ?: return@withTransaction
            bloomDao.update(
                current.copy(
                    plannedDate = null,
                    planNote = "",
                ).toEntity(),
            )
        }
    }

    suspend fun completeHangout(bloomId: Long) {
        logInteraction(bloomId, InteractionType.HUNG_OUT)
    }

    suspend fun logInteraction(
        bloomId: Long,
        type: InteractionType,
        note: String = "",
    ) {
        val today = LocalDate.now()
        database.withTransaction {
            val current = bloomDao.getBloom(bloomId)?.toDomain() ?: return@withTransaction
            val updatedBloom = when (type) {
                InteractionType.HUNG_OUT -> BloomCare.completeHangout(current, today)
                else -> BloomCare.logCheckIn(current, today)
            }
            bloomDao.update(updatedBloom.toEntity())
            interactionDao.insert(
                Interaction(
                    id = 0,
                    bloomId = bloomId,
                    type = type,
                    happenedAt = System.currentTimeMillis(),
                    note = note,
                ).toEntity(),
            )
        }
    }

    suspend fun snoozeBloom(bloomId: Long, until: String) {
        database.withTransaction {
            val current = bloomDao.getBloom(bloomId)?.toDomain() ?: return@withTransaction
            bloomDao.update(
                current.copy(
                    snoozedUntil = until,
                ).toEntity(),
            )
        }
    }

    suspend fun clearSnoozeIfExpired() {
        val today = LocalDate.now()
        database.withTransaction {
            bloomDao.getAll().forEach { entity ->
                val bloom = entity.toDomain()
                val snoozedUntil = BloomCare.parseLocalDateKey(bloom.snoozedUntil)
                if (snoozedUntil != null && !snoozedUntil.isAfter(today)) {
                    bloomDao.update(
                        bloom.copy(
                            snoozedUntil = null,
                        ).toEntity(),
                    )
                }
            }
        }
    }
}
