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
import com.staninna.flowerfriends.data.repository.MeetRepository
import com.staninna.flowerfriends.meet.AndroidMeetCryptoProvider
import com.staninna.flowerfriends.meet.MeetConfirmationService
import com.staninna.flowerfriends.meet.MeetCryptoProvider
import com.staninna.flowerfriends.notifications.ReminderScheduler
import com.staninna.flowerfriends.notifications.WorkManagerReminderScheduler

class FlowerFriendsApplication : Application() {
    val timeProvider: TimeProvider = SystemTimeProvider

    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "flower-blooms-v1.db",
        ).addMigrations(Migration1To2, Migration2To3).build()
    }

    val preferences by lazy { DataStoreAppPreferences(applicationContext) }

    val repository by lazy { BloomRepository(database, timeProvider) }

    val callLogRepository by lazy { CallLogRepository(applicationContext, preferences, timeProvider) }

    val appUpdateChecker by lazy { AppUpdateChecker(AppUpdateChecker.LatestJsonUrl) }

    val reminderScheduler: ReminderScheduler by lazy { WorkManagerReminderScheduler(applicationContext) }

    val meetCryptoProvider: MeetCryptoProvider by lazy { AndroidMeetCryptoProvider(applicationContext) }

    val meetConfirmationService: MeetConfirmationService by lazy {
        MeetConfirmationService(meetCryptoProvider)
    }

    val meetRepository: MeetRepository by lazy {
        MeetRepository(database, meetCryptoProvider, meetConfirmationService)
    }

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

        val Migration2To3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS trusted_peers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        bloomId INTEGER NOT NULL,
                        peerDeviceId TEXT NOT NULL,
                        peerPublicKey TEXT NOT NULL,
                        pairedAt INTEGER NOT NULL,
                        FOREIGN KEY (bloomId) REFERENCES blooms(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_trusted_peers_bloomId ON trusted_peers(bloomId)",
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS verified_meetings (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        bloomId INTEGER NOT NULL,
                        peerDeviceId TEXT NOT NULL,
                        verifiedAt INTEGER NOT NULL,
                        nonce TEXT NOT NULL,
                        FOREIGN KEY (bloomId) REFERENCES blooms(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_verified_meetings_bloomId ON verified_meetings(bloomId)",
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_verified_meetings_nonce ON verified_meetings(nonce)",
                )
            }
        }
    }
}
