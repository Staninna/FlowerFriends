package com.staninna.flowerfriends

import android.app.Application
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.staninna.flowerfriends.calllog.CallLogRepository
import com.staninna.flowerfriends.core.AppUpdateChecker
import com.staninna.flowerfriends.core.SystemTimeProvider
import com.staninna.flowerfriends.core.TimeProvider
import com.staninna.flowerfriends.data.local.AppDatabase
import com.staninna.flowerfriends.data.preferences.DataStoreAppPreferences
import com.staninna.flowerfriends.data.repository.BloomRepository
import com.staninna.flowerfriends.notifications.ReminderScheduler
import com.staninna.flowerfriends.notifications.WorkManagerReminderScheduler

class FlowerFriendsApplication : Application() {
    val timeProvider: TimeProvider = SystemTimeProvider

    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "flower-blooms-v1.db",
        ).addMigrations(Migration1To2).build()
    }

    val preferences by lazy { DataStoreAppPreferences(applicationContext) }

    val repository by lazy { BloomRepository(database, timeProvider) }

    val callLogRepository by lazy { CallLogRepository(applicationContext, preferences, timeProvider) }

    val appUpdateChecker by lazy { AppUpdateChecker(AppUpdateChecker.LatestJsonUrl) }

    val reminderScheduler: ReminderScheduler by lazy { WorkManagerReminderScheduler(applicationContext) }

    override fun onCreate() {
        super.onCreate()
        reminderScheduler.scheduleDailyReminders()
    }

    companion object {
        private val Migration1To2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE blooms ADD COLUMN profileNote TEXT NOT NULL DEFAULT ''",
                )
            }
        }
    }
}
