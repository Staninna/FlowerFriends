package com.staninna.flowerfriends.data.repository

import androidx.room.withTransaction
import com.staninna.flowerfriends.data.bootstrap.buildSeedFriends
import com.staninna.flowerfriends.data.local.AppDatabase
import com.staninna.flowerfriends.data.toDomain
import com.staninna.flowerfriends.data.toEntity
import com.staninna.flowerfriends.domain.BudCare
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.domain.model.Friend
import com.staninna.flowerfriends.domain.model.PreferredContactMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class FriendRepository(
    private val database: AppDatabase,
) {
    private val friendDao = database.friendDao()

    fun observeFriends(): Flow<List<Friend>> = friendDao.observeFriends().map { entities ->
        val today = LocalDate.now()
        entities
            .map { it.toDomain() }
            .map { BudCare.reconcile(it, today) }
            .sortedBy { it.health }
    }

    suspend fun seedIfEmpty() {
        if (friendDao.count() > 0) return

        val today = BudCare.todayKey()
        friendDao.insertAll(
            buildSeedFriends(today).map { it.toEntity() },
        )
    }

    suspend fun refreshHealth() {
        val today = LocalDate.now()
        database.withTransaction {
            friendDao.getAll().forEach { entity ->
                val refreshed = BudCare.reconcile(entity.toDomain(), today).toEntity()
                if (refreshed.health != entity.health || refreshed.healthUpdatedAt != entity.healthUpdatedAt) {
                    friendDao.update(refreshed)
                }
            }
        }
    }

    suspend fun addFriend(
        name: String,
        nickname: String?,
        flowerType: FlowerType,
        seeEveryDays: Int,
        phoneNumber: String?,
        email: String?,
        address: String?,
        birthday: String?,
        preferredContactMethod: PreferredContactMethod?,
    ) {
        val today = BudCare.todayKey()
        friendDao.insert(
            Friend(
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
                lastInPersonAt = null,
                plannedDate = null,
                planNote = "",
                lastChattedAt = null,
                lastWaterWeekStartKey = null,
            ).toEntity(),
        )
    }

    suspend fun updateFriend(
        friendId: Long,
        name: String,
        nickname: String?,
        flowerType: FlowerType,
        seeEveryDays: Int,
        phoneNumber: String?,
        email: String?,
        address: String?,
        birthday: String?,
        preferredContactMethod: PreferredContactMethod?,
    ) {
        database.withTransaction {
            val current = friendDao.getFriend(friendId)?.toDomain() ?: return@withTransaction
            friendDao.update(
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
                ).toEntity(),
            )
        }
    }

    suspend fun deleteFriend(friendId: Long) {
        friendDao.delete(friendId)
    }

    suspend fun waterThisWeek(friendId: Long) {
        val today = LocalDate.now()
        database.withTransaction {
            val current = friendDao.getFriend(friendId)?.toDomain() ?: return@withTransaction
            friendDao.update(BudCare.waterThisWeek(current, today).toEntity())
        }
    }

    suspend fun savePlan(friendId: Long, plannedDate: String, note: String) {
        database.withTransaction {
            val current = friendDao.getFriend(friendId)?.toDomain() ?: return@withTransaction
            friendDao.update(
                current.copy(
                    plannedDate = plannedDate,
                    planNote = note,
                ).toEntity(),
            )
        }
    }

    suspend fun clearPlan(friendId: Long) {
        database.withTransaction {
            val current = friendDao.getFriend(friendId)?.toDomain() ?: return@withTransaction
            friendDao.update(
                current.copy(
                    plannedDate = null,
                    planNote = "",
                ).toEntity(),
            )
        }
    }

    suspend fun completeFertilize(friendId: Long) {
        val today = LocalDate.now()
        database.withTransaction {
            val current = friendDao.getFriend(friendId)?.toDomain() ?: return@withTransaction
            friendDao.update(BudCare.completeFertilize(current, today).toEntity())
        }
    }
}
