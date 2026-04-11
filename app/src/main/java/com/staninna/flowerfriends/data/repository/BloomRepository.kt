package com.staninna.flowerfriends.data.repository

import androidx.room.withTransaction
import com.staninna.flowerfriends.data.bootstrap.buildSeedBlooms
import com.staninna.flowerfriends.data.local.AppDatabase
import com.staninna.flowerfriends.data.toDomain
import com.staninna.flowerfriends.data.toEntity
import com.staninna.flowerfriends.domain.BloomCare
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.domain.model.Bloom
import com.staninna.flowerfriends.domain.model.PreferredContactMethod
import com.staninna.flowerfriends.domain.model.RelationshipMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class BloomRepository(
    private val database: AppDatabase,
) {
    private val bloomDao = database.bloomDao()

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

    suspend fun addBloom(
        name: String,
        nickname: String?,
        flowerType: FlowerType,
        seeEveryDays: Int,
        phoneNumber: String?,
        email: String?,
        address: String?,
        birthday: String?,
        preferredContactMethod: PreferredContactMethod?,
        relationshipMode: RelationshipMode,
    ) {
        val today = BloomCare.todayKey()
        bloomDao.insert(
            Bloom(
                id = 0,
                name = name,
                nickname = nickname,
                flowerType = flowerType,
                seeEveryDays = seeEveryDays,
                health = 80.0,
                healthUpdatedAt = today,
                phoneNumber = phoneNumber,
                email = email,
                address = address,
                birthday = birthday,
                preferredContactMethod = preferredContactMethod,
                relationshipMode = relationshipMode,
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
        name: String,
        nickname: String?,
        flowerType: FlowerType,
        seeEveryDays: Int,
        phoneNumber: String?,
        email: String?,
        address: String?,
        birthday: String?,
        preferredContactMethod: PreferredContactMethod?,
        relationshipMode: RelationshipMode,
    ) {
        database.withTransaction {
            val current = bloomDao.getBloom(bloomId)?.toDomain() ?: return@withTransaction
            bloomDao.update(
                current.copy(
                    name = name,
                    nickname = nickname,
                    flowerType = flowerType,
                    seeEveryDays = seeEveryDays,
                    phoneNumber = phoneNumber,
                    email = email,
                    address = address,
                    birthday = birthday,
                    preferredContactMethod = preferredContactMethod,
                    relationshipMode = relationshipMode,
                ).toEntity(),
            )
        }
    }

    suspend fun deleteBloom(bloomId: Long) {
        bloomDao.delete(bloomId)
    }

    suspend fun waterThisWeek(bloomId: Long) {
        val today = LocalDate.now()
        database.withTransaction {
            val current = bloomDao.getBloom(bloomId)?.toDomain() ?: return@withTransaction
            bloomDao.update(BloomCare.waterThisWeek(current, today).toEntity())
        }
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

    suspend fun completeFertilize(bloomId: Long) {
        val today = LocalDate.now()
        database.withTransaction {
            val current = bloomDao.getBloom(bloomId)?.toDomain() ?: return@withTransaction
            bloomDao.update(BloomCare.completeFertilize(current, today).toEntity())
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
