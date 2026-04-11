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
            val reminders = app.repository.currentBlooms()
                .filter { shouldNotify(it, LocalDate.now()) }
                .take(3)
            if (reminders.isEmpty()) return@runBlocking

            val notifier = BloomReminderNotifier(context)
            if (!notifier.canPostNotifications()) return@runBlocking
            notifier.notify(reminders)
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

            val todayKey = BloomCare.todayKey()
            val lastReminderDay = app.preferences.lastReminderDay()
            if (lastReminderDay == todayKey) return Result.success()

            app.repository.clearSnoozeIfExpired()
            val blooms = app.repository.currentBlooms()
            val reminders = blooms.filter { shouldNotify(it, LocalDate.now()) }.take(3)
            if (reminders.isEmpty()) return Result.success()

            val notifier = BloomReminderNotifier(applicationContext)
            if (!notifier.canPostNotifications()) return Result.success()

            notifier.notify(reminders)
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
                ActionWater -> {
                    app.repository.waterThisWeek(bloomId)
                    app.repository.refreshHealth()
                }

                ActionSnooze -> {
                    app.repository.snoozeBloom(
                        bloomId = bloomId,
                        until = BloomCare.localDateKey(LocalDate.now().plusDays(3)),
                    )
                }
            }
        }

        NotificationManagerCompat.from(context).cancel(NotificationId)
    }

    companion object {
        const val ActionWater = "com.staninna.flowerfriends.notifications.WATER"
        const val ActionSnooze = "com.staninna.flowerfriends.notifications.SNOOZE"
        const val ExtraBloomId = "extra_bloom_id"
        const val NotificationId = 4242
    }
}

private fun shouldNotify(
    bloom: Bloom,
    today: LocalDate,
): Boolean {
    val snoozedUntil = BloomCare.parseLocalDateKey(bloom.snoozedUntil)
    if (snoozedUntil != null && snoozedUntil.isAfter(today)) return false

    val planTomorrow = bloom.plannedDate == BloomCare.localDateKey(today.plusDays(1))
    return BloomCare.careBand(bloom.health) == BloomCare.CareBand.NEEDS_CARE || planTomorrow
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

    fun notify(blooms: List<Bloom>) {
        createChannel()
        val primary = blooms.first()

        val title = when (blooms.size) {
            1 -> "${primary.name} needs a little care"
            else -> "${blooms.size} blooms need care"
        }
        val body = blooms.joinToString(separator = " • ") { bloom ->
            bloom.nickname?.takeIf { it.isNotBlank() } ?: bloom.name
        }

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
                action = ReminderActionReceiver.ActionWater
                putExtra(ReminderActionReceiver.ExtraBloomId, primary.id)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val snoozeIntent = PendingIntent.getBroadcast(
            context,
            2002,
            Intent(context, ReminderActionReceiver::class.java).apply {
                action = ReminderActionReceiver.ActionSnooze
                putExtra(ReminderActionReceiver.ExtraBloomId, primary.id)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, ChannelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .addAction(0, "Logged chat", waterIntent)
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
