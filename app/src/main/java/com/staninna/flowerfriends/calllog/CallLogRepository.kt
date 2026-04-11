package com.staninna.flowerfriends.calllog

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import android.provider.CallLog
import androidx.core.content.ContextCompat
import com.staninna.flowerfriends.core.TimeProvider
import com.staninna.flowerfriends.data.preferences.AppPreferences
import com.staninna.flowerfriends.domain.model.Bloom
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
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
    private val timeProvider: TimeProvider,
) {
    suspend fun findRecentSuggestion(blooms: List<Bloom>): RecentCallSuggestion? = withContext(Dispatchers.IO) {
        if (!hasPermission()) return@withContext null
        val now = timeProvider.nowInstant()
        val lastScanAt = preferences.lastCallLogScanAt()
        val scanStartMillis = lastScanStart(now, lastScanAt)
        val scanEndMillis = now.toEpochMilli()

        val candidateBlooms = blooms.filter { !it.contactLookupKey.isNullOrBlank() }
        if (candidateBlooms.isEmpty()) {
            preferences.setLastCallLogScanAt(scanEndMillis)
            return@withContext null
        }

        val dismissedKey = preferences.dismissedCallSuggestionKey()
        val suggestion = findRecentSuggestionInWindow(
            blooms = candidateBlooms,
            scanStartMillis = scanStartMillis,
            scanEndMillis = scanEndMillis,
            dismissedKey = dismissedKey,
        )

        preferences.setLastCallLogScanAt(scanEndMillis)

        suggestion
    }

    suspend fun findRecentSuggestionForBloom(bloom: Bloom): RecentCallSuggestion? = withContext(Dispatchers.IO) {
        if (!preferences.callLogEnabled() || !hasPermission()) return@withContext null
        if (bloom.contactLookupKey.isNullOrBlank()) return@withContext null
        val now = timeProvider.nowInstant()
        findRecentSuggestionInWindow(
            blooms = listOf(bloom),
            scanStartMillis = now.minus(30, ChronoUnit.DAYS).toEpochMilli(),
            scanEndMillis = now.toEpochMilli(),
            dismissedKey = preferences.dismissedCallSuggestionKey(),
        )
    }

    private fun findRecentSuggestionInWindow(
        blooms: List<Bloom>,
        scanStartMillis: Long,
        scanEndMillis: Long,
        dismissedKey: String?,
    ): RecentCallSuggestion? {
        val byNormalizedNumber = blooms
            .mapNotNull { bloom ->
                bloom.contactLookupKey?.let { lookupKey ->
                    contactNumbersForLookupKey(lookupKey).map { normalized -> normalized to bloom }
                }
            }
            .flatten()
            .associateBy({ it.first.takeLast(8) }, { it.second })
        if (byNormalizedNumber.isEmpty()) return null

        val projection = arrayOf(
            CallLog.Calls.NUMBER,
            CallLog.Calls.DATE,
            CallLog.Calls.TYPE,
            CallLog.Calls.DURATION,
        )
        val selection = "${CallLog.Calls.DATE} >= ? AND ${CallLog.Calls.DURATION} > 0"
        val args = arrayOf(scanStartMillis.toString())

        return context.contentResolver.query(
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
                if (bloom.lastChattedAt == timeProvider.today().toString()) continue

                val timestamp = cursor.getLong(dateIndex)
                if (timestamp > scanEndMillis) continue
                val key = "${bloom.id}:$timestamp"
                if (dismissedKey == key) continue

                return@use RecentCallSuggestion(
                    key = key,
                    bloomId = bloom.id,
                    bloomName = bloom.name,
                    relativeLabel = relativeTimeLabel(timestamp),
                )
            }
            null
        }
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
    ) == PackageManager.PERMISSION_GRANTED &&
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS,
        ) == PackageManager.PERMISSION_GRANTED

    private fun normalizePhone(phoneNumber: String?): String {
        return phoneNumber.orEmpty().filter(Char::isDigit)
    }

    private fun contactNumbersForLookupKey(lookupKey: String): List<String> {
        val contactUri = android.net.Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_LOOKUP_URI, lookupKey)
        return context.contentResolver.query(
            contactUri,
            arrayOf(ContactsContract.Contacts._ID),
            null,
            null,
            null,
        )?.use { contactCursor ->
            if (!contactCursor.moveToFirst()) return emptyList()
            val contactId = contactCursor.getLong(
                contactCursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID),
            )
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                arrayOf(contactId.toString()),
                null,
            )?.use { phoneCursor ->
                val numberIndex = phoneCursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                buildList {
                    while (phoneCursor.moveToNext()) {
                        normalizePhone(phoneCursor.getString(numberIndex))
                            .takeIf { it.isNotBlank() }
                            ?.let(::add)
                    }
                }
            }
        } ?: emptyList()
    }

    private fun relativeTimeLabel(timestamp: Long): String {
        val zoneId = ZoneId.systemDefault()
        val callDate = Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate()
        val today = timeProvider.today()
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
