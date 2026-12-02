package com.nutritrack.app

import android.app.Application
import com.nutritrack.app.data.NutriTrackRepository
import com.nutritrack.app.reminders.MealReminderScheduler

class NutriTrackApplication : Application() {

    val repository: NutriTrackRepository by lazy {
        NutriTrackRepository(applicationContext)
    }

    override fun onCreate() {
        super.onCreate()
        // Sync smart reminder schedule with current settings on app startup
        if (repository.syncSettings.value.dailyRemindersEnabled) {
            MealReminderScheduler.scheduleDailyReminders(applicationContext)
        }
    }
}
