package com.sleepwell.app

import android.app.Application
import com.sleepwell.app.workers.SleepReminderWorker

class SleepWellApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // Schedule default reminders (22:00 bedtime, 06:00 wakeup)
        SleepReminderWorker.scheduleBedtimeReminder(this, 22, 0)
        SleepReminderWorker.scheduleWakeupReminder(this, 6, 0)
    }
}