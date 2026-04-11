package com.staninna.flowerfriends

import android.app.Application
import androidx.room.Room
import com.staninna.flowerfriends.calllog.CallLogRepository
import com.staninna.flowerfriends.data.local.AppDatabase
import com.staninna.flowerfriends.data.preferences.DataStoreAppPreferences
import com.staninna.flowerfriends.data.repository.BloomRepository
import com.staninna.flowerfriends.notifications.ReminderScheduler
import com.staninna.flowerfriends.notifications.WorkManagerReminderScheduler

class FlowerFriendsApplication : Application() {
    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "flower-blooms.db",
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    val preferences by lazy { DataStoreAppPreferences(applicationContext) }

    val repository by lazy { BloomRepository(database) }

    val callLogRepository by lazy { CallLogRepository(applicationContext, preferences) }

    val reminderScheduler: ReminderScheduler by lazy { WorkManagerReminderScheduler(applicationContext) }

    override fun onCreate() {
        super.onCreate()
        reminderScheduler.scheduleDailyReminders()
    }
}
