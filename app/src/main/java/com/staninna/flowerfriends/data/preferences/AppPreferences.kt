package com.staninna.flowerfriends.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface AppPreferences {
    fun observeRemindersEnabled(): Flow<Boolean>
    suspend fun remindersEnabled(): Boolean
    suspend fun setRemindersEnabled(enabled: Boolean)
    fun observeCallLogEnabled(): Flow<Boolean>
    suspend fun callLogEnabled(): Boolean
    suspend fun setCallLogEnabled(enabled: Boolean)
    fun observeReminderHour(): Flow<Int>
    suspend fun reminderHour(): Int
    suspend fun setReminderHour(hour: Int)
    suspend fun lastReminderDay(): String?
    suspend fun setLastReminderDay(day: String)
    suspend fun dismissedCallSuggestionKey(): String?
    suspend fun setDismissedCallSuggestionKey(key: String?)
    suspend fun lastCallLogScanAt(): Long?
    suspend fun setLastCallLogScanAt(timestamp: Long)
}

private val Context.dataStore by preferencesDataStore(name = "flowerfriends_prefs")

class DataStoreAppPreferences(
    private val context: Context,
) : AppPreferences {
    override fun observeRemindersEnabled(): Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[Keys.RemindersEnabled] ?: false }

    override suspend fun remindersEnabled(): Boolean = context.dataStore.data
        .map { prefs -> prefs[Keys.RemindersEnabled] ?: false }
        .first()

    override suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.RemindersEnabled] = enabled
        }
    }

    override fun observeCallLogEnabled(): Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[Keys.CallLogEnabled] ?: false }

    override suspend fun callLogEnabled(): Boolean = context.dataStore.data
        .map { prefs -> prefs[Keys.CallLogEnabled] ?: false }
        .first()

    override suspend fun setCallLogEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CallLogEnabled] = enabled
        }
    }

    override fun observeReminderHour(): Flow<Int> = context.dataStore.data
        .map { prefs -> prefs[Keys.ReminderHour] ?: 9 }

    override suspend fun reminderHour(): Int = context.dataStore.data
        .map { prefs -> prefs[Keys.ReminderHour] ?: 9 }
        .first()

    override suspend fun setReminderHour(hour: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ReminderHour] = hour
        }
    }

    override suspend fun lastReminderDay(): String? = context.dataStore.data
        .map { prefs -> prefs[Keys.LastReminderDay] }
        .first()

    override suspend fun setLastReminderDay(day: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LastReminderDay] = day
        }
    }

    override suspend fun dismissedCallSuggestionKey(): String? = context.dataStore.data
        .map { prefs -> prefs[Keys.DismissedCallSuggestionKey] }
        .first()

    override suspend fun setDismissedCallSuggestionKey(key: String?) {
        context.dataStore.edit { prefs ->
            if (key == null) {
                prefs.remove(Keys.DismissedCallSuggestionKey)
            } else {
                prefs[Keys.DismissedCallSuggestionKey] = key
            }
        }
    }

    override suspend fun lastCallLogScanAt(): Long? = context.dataStore.data
        .map { prefs -> prefs[Keys.LastCallLogScanAt] }
        .first()

    override suspend fun setLastCallLogScanAt(timestamp: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LastCallLogScanAt] = timestamp
        }
    }
}

private object Keys {
    val RemindersEnabled: Preferences.Key<Boolean> = booleanPreferencesKey("reminders_enabled")
    val CallLogEnabled: Preferences.Key<Boolean> = booleanPreferencesKey("call_log_enabled")
    val ReminderHour: Preferences.Key<Int> = androidx.datastore.preferences.core.intPreferencesKey("reminder_hour")
    val LastReminderDay: Preferences.Key<String> = stringPreferencesKey("last_reminder_day")
    val DismissedCallSuggestionKey: Preferences.Key<String> = stringPreferencesKey("dismissed_call_suggestion_key")
    val LastCallLogScanAt: Preferences.Key<Long> = androidx.datastore.preferences.core.longPreferencesKey("last_call_log_scan_at")
}
