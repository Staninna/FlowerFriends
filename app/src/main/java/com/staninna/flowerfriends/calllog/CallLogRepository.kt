package com.staninna.flowerfriends.calllog

import android.Manifest
import android.content.Context
import android.provider.CallLog
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import com.staninna.flowerfriends.data.preferences.AppPreferences
import com.staninna.flowerfriends.domain.model.Bloom
import com.staninna.flowerfriends.domain.model.PreferredContactMethod
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class RecentCallSuggestion(
    val key: String,
    val bloomId: Long,
    val bloomName: String,
    val relativeLabel: String,
)

class CallLogRepository(
    private val context: Context,
    private val preferences: AppPreferences,
) {
    suspend fun findRecentSuggestion(blooms: List<Bloom>): RecentCallSuggestion? = withContext(Dispatchers.IO) {
        if (!hasPermission()) return@withContext null
        val now = Instant.now()
        val lastScanAt = preferences.lastCallLogScanAt()
        val scanStartMillis = lastScanStart(now, lastScanAt)
        val scanEndMillis = now.toEpochMilli()

        val candidateBlooms = blooms.filter { !it.phoneNumber.isNullOrBlank() }
            .sortedByDescending { it.preferredContactMethod == PreferredContactMethod.CALL }
        if (candidateBlooms.isEmpty()) {
            preferences.setLastCallLogScanAt(scanEndMillis)
            return@withContext null
        }

        val byNormalizedNumber = candidateBlooms
            .mapNotNull { bloom ->
                normalizePhone(bloom.phoneNumber).takeIf { it.isNotBlank() }?.let { normalized ->
                    normalized to bloom
                }
            }
            .associateBy({ it.first.takeLast(8) }, { it.second })

        val dismissedKey = preferences.dismissedCallSuggestionKey()
        val projection = arrayOf(
            CallLog.Calls.NUMBER,
            CallLog.Calls.DATE,
            CallLog.Calls.TYPE,
            CallLog.Calls.DURATION,
        )
        val selection = "${CallLog.Calls.DATE} >= ? AND ${CallLog.Calls.DURATION} > 0"
        val args = arrayOf(scanStartMillis.toString())

        val suggestion = context.contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            projection,
            selection,
            args,
            "${CallLog.Calls.DATE} DESC",
        )?.use { cursor ->
            val numberIndex = cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
            val dateIndex = cursor.getColumnIndexOrThrow(CallLog.Calls.DATE)
            val typeIndex = cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE)

            while (cursor.moveToNext()) {
                val type = cursor.getInt(typeIndex)
                if (type != CallLog.Calls.INCOMING_TYPE && type != CallLog.Calls.OUTGOING_TYPE) continue

                val normalized = normalizePhone(cursor.getString(numberIndex)).takeLast(8)
                val bloom = byNormalizedNumber[normalized] ?: continue
                if (bloom.lastChattedAt == LocalDate.now().toString()) continue

                val timestamp = cursor.getLong(dateIndex)
                if (timestamp > scanEndMillis) continue
                val key = "${bloom.id}:$timestamp"
                if (dismissedKey == key) continue

                return@use RecentCallSuggestion(
                    key = key,
                    bloomId = bloom.id,
                    bloomName = bloom.nickname?.takeIf { it.isNotBlank() } ?: bloom.name,
                    relativeLabel = relativeTimeLabel(timestamp),
                )
            }
            null
        }

        preferences.setLastCallLogScanAt(scanEndMillis)

        suggestion
    }

    suspend fun dismissSuggestion(key: String) {
        preferences.setDismissedCallSuggestionKey(key)
    }

    suspend fun clearDismissedSuggestion() {
        preferences.setDismissedCallSuggestionKey(null)
    }

    fun hasPermission(): Boolean = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.READ_CALL_LOG,
    ) == PackageManager.PERMISSION_GRANTED

    private fun normalizePhone(phoneNumber: String?): String {
        return phoneNumber.orEmpty().filter(Char::isDigit)
    }

    private fun relativeTimeLabel(timestamp: Long): String {
        val zoneId = ZoneId.systemDefault()
        val callDate = Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate()
        val today = LocalDate.now(zoneId)
        val days = ChronoUnit.DAYS.between(callDate, today)
        return when {
            days <= 0 -> "today"
            days == 1L -> "yesterday"
            else -> "$days days ago"
        }
    }

    private fun lastScanStart(now: Instant, lastScanAt: Long?): Long {
        return if (lastScanAt == null) {
            now.minus(30, ChronoUnit.DAYS).toEpochMilli()
        } else {
            Instant.ofEpochMilli(lastScanAt).minus(2, ChronoUnit.DAYS).toEpochMilli()
        }
    }
}
