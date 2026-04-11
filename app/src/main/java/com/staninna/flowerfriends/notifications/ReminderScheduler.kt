package com.staninna.flowerfriends.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.staninna.flowerfriends.FlowerFriendsApplication
import com.staninna.flowerfriends.MainActivity
import com.staninna.flowerfriends.R
import com.staninna.flowerfriends.calllog.RecentCallSuggestion
import com.staninna.flowerfriends.domain.BloomAttention
import com.staninna.flowerfriends.domain.BloomCare
import com.staninna.flowerfriends.domain.model.Bloom
import kotlinx.coroutines.runBlocking
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

interface ReminderScheduler {
    fun scheduleDailyReminders()
    fun sendScheduledNotificationNow()
}

class WorkManagerReminderScheduler(
    private val context: Context,
) : ReminderScheduler {
    override fun scheduleDailyReminders() {
        val app = context.applicationContext as FlowerFriendsApplication
        val hour = runBlocking { app.preferences.reminderHour() }
        val now = LocalDateTime.now()
        var nextRun = now.withHour(hour).withMinute(0).withSecond(0).withNano(0)
        if (!nextRun.isAfter(now)) {
            nextRun = nextRun.plusDays(1)
        }
        val delay = Duration.between(now, nextRun).toMinutes().coerceAtLeast(15)

        val request = OneTimeWorkRequestBuilder<BloomReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            BloomReminderWorker.WorkName,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    override fun sendScheduledNotificationNow() {
        val app = context.applicationContext as FlowerFriendsApplication
        runBlocking {
            app.repository.clearSnoozeIfExpired()
            val blooms = app.repository.currentBlooms()
            val callSuggestion = if (app.preferences.callLogEnabled()) {
                app.callLogRepository.findRecentSuggestion(blooms)
            } else {
                null
            }
            val reminders = BloomAttention.bloomsNeedingCare(blooms, app.timeProvider.today()).take(3)
            if (reminders.isEmpty() && callSuggestion == null) return@runBlocking

            val notifier = BloomReminderNotifier(context)
            if (!notifier.canPostNotifications()) return@runBlocking
            notifier.notify(reminders, callSuggestion)
        }
    }
}

class BloomReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        val app = applicationContext as FlowerFriendsApplication
        try {
            if (!app.preferences.remindersEnabled()) return Result.success()

            val todayKey = BloomCare.localDateKey(app.timeProvider.today())
            val lastReminderDay = app.preferences.lastReminderDay()
            if (lastReminderDay == todayKey) return Result.success()

            app.repository.clearSnoozeIfExpired()
            val blooms = app.repository.currentBlooms()
            val callSuggestion = if (app.preferences.callLogEnabled()) {
                app.callLogRepository.findRecentSuggestion(blooms)
            } else {
                null
            }
            val reminders = BloomAttention.bloomsNeedingCare(blooms, app.timeProvider.today()).take(3)
            if (reminders.isEmpty() && callSuggestion == null) return Result.success()

            val notifier = BloomReminderNotifier(applicationContext)
            if (!notifier.canPostNotifications()) return Result.success()

            notifier.notify(reminders, callSuggestion)
            app.preferences.setLastReminderDay(todayKey)
            return Result.success()
        } finally {
            app.reminderScheduler.scheduleDailyReminders()
        }
    }

    companion object {
        const val WorkName = "bloom_daily_reminder"
    }
}

class ReminderActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as FlowerFriendsApplication
        val bloomId = intent.getLongExtra(ExtraBloomId, -1L)
        if (bloomId <= 0L) return

        runBlocking {
            when (intent.action) {
                ActionLogCheckIn -> {
                    app.repository.logCheckIn(bloomId)
                }

                ActionCountCall -> {
                    app.repository.logCheckIn(bloomId)
                }

                ActionSnooze -> {
                    app.repository.snoozeBloom(
                        bloomId = bloomId,
                        until = BloomCare.localDateKey(app.timeProvider.today().plusDays(3)),
                    )
                }
            }
        }

        NotificationManagerCompat.from(context).cancel(NotificationId)
    }

    companion object {
        const val ActionLogCheckIn = "com.staninna.flowerfriends.notifications.LOG_CHECK_IN"
        const val ActionCountCall = "com.staninna.flowerfriends.notifications.COUNT_CALL"
        const val ActionSnooze = "com.staninna.flowerfriends.notifications.SNOOZE"
        const val ExtraBloomId = "extra_bloom_id"
        const val NotificationId = 4242
    }
}

class BloomReminderNotifier(
    private val context: Context,
) {
    fun canPostNotifications(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun notify(
        blooms: List<Bloom>,
        callSuggestion: RecentCallSuggestion? = null,
    ) {
        createChannel()
        val copy = buildCareNotificationCopy(blooms, callSuggestion) ?: return

        val openIntent = PendingIntent.getActivity(
            context,
            1001,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val waterIntent = PendingIntent.getBroadcast(
            context,
            2001,
            Intent(context, ReminderActionReceiver::class.java).apply {
                action = when (copy.actionKind) {
                    CareActionKind.COUNT_CALL -> ReminderActionReceiver.ActionCountCall
                    CareActionKind.LOG_CHECK_IN -> ReminderActionReceiver.ActionLogCheckIn
                }
                putExtra(ReminderActionReceiver.ExtraBloomId, copy.actionBloomId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val snoozeIntent = PendingIntent.getBroadcast(
            context,
            2002,
            Intent(context, ReminderActionReceiver::class.java).apply {
                action = ReminderActionReceiver.ActionSnooze
                putExtra(ReminderActionReceiver.ExtraBloomId, copy.actionBloomId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, ChannelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(copy.title)
            .setContentText(copy.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(copy.body))
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .addAction(0, copy.actionLabel, waterIntent)
            .addAction(0, "Snooze 3d", snoozeIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NotificationId, notification)
    }

    private fun createChannel() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            ChannelId,
            "Bloom reminders",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Gentle reminders to water and fertilize your blooms."
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        private const val ChannelId = "bloom_reminders"
        private const val NotificationId = ReminderActionReceiver.NotificationId
    }
}
