package com.nutritrack.app.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.nutritrack.app.MainActivity
import com.nutritrack.app.NutriTrackApplication
import com.nutritrack.app.R
import com.nutritrack.app.data.MealSlot
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

class MealReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? NutriTrackApplication ?: return Result.success()
        val repo = app.repository
        if (!repo.syncSettings.value.dailyRemindersEnabled) return Result.success()

        val slotName = inputData.getString(KEY_MEAL_SLOT) ?: MealSlot.BREAKFAST.name
        val slot = MealSlot.entries.firstOrNull { it.name == slotName } ?: MealSlot.BREAKFAST
        val todayIso = LocalDate.now().toString()

        // Smart skip: if user already logged this meal slot today, don't bother them!
        val alreadyLogged = repo.loggedMeals.value.any {
            it.dateIso == todayIso && it.mealSlot == slot
        }
        if (alreadyLogged) return Result.success()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success()
        }

        ensureNotificationChannel(applicationContext)

        val openIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            action = MainActivity.ACTION_QUICK_LOG
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            slot.ordinal + 100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val (title, body) = when (slot) {
            MealSlot.BREAKFAST -> "Good morning! Ready to log Breakfast?" to "Start your streak strong — scan a barcode or quick-log in seconds."
            MealSlot.LUNCH -> "Lunchtime check-in" to "Keep your macros on track by logging your midday meal."
            MealSlot.DINNER -> "Evening nutrition wrap-up" to "Log Dinner to close your calorie & protein rings for the day!"
            MealSlot.SNACKS -> "Hydration & Snack check" to "Don't forget to log your water and afternoon snacks."
        }

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext)
            .notify(NOTIFICATION_ID_BASE + slot.ordinal, notification)

        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "nutritrack_meal_reminders"
        const val KEY_MEAL_SLOT = "meal_slot"
        private const val NOTIFICATION_ID_BASE = 4100

        fun ensureNotificationChannel(context: Context) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Meal & Hydration Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Smart reminders that only fire if you haven't logged that meal yet."
                }
                manager.createNotificationChannel(channel)
            }
        }
    }
}

object MealReminderScheduler {
    private val slotTimes = listOf(
        MealSlot.BREAKFAST to LocalTime.of(8, 30),
        MealSlot.LUNCH to LocalTime.of(13, 0),
        MealSlot.DINNER to LocalTime.of(19, 0)
    )

    fun scheduleDailyReminders(context: Context) {
        MealReminderWorker.ensureNotificationChannel(context)
        val workManager = WorkManager.getInstance(context)
        val now = LocalDateTime.now()

        slotTimes.forEach { (slot, targetTime) ->
            var nextRun = now.with(targetTime)
            if (!nextRun.isAfter(now)) {
                nextRun = nextRun.plusDays(1)
            }
            val initialDelayMinutes = Duration.between(now, nextRun).toMinutes().coerceAtLeast(1L)

            val request = PeriodicWorkRequestBuilder<MealReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
                .setInputData(workDataOf(MealReminderWorker.KEY_MEAL_SLOT to slot.name))
                .build()

            workManager.enqueueUniquePeriodicWork(
                "nutritrack_reminder_${slot.name.lowercase()}",
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }

    fun cancelDailyReminders(context: Context) {
        val workManager = WorkManager.getInstance(context)
        slotTimes.forEach { (slot, _) ->
            workManager.cancelUniqueWork("nutritrack_reminder_${slot.name.lowercase()}")
        }
    }
}
