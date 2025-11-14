package com.sleepwell.app.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.*
import com.sleepwell.app.R
import java.util.concurrent.TimeUnit

class SleepReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val type = inputData.getString("type") ?: "bedtime"
        showNotification(type)
        return Result.success()
    }

    private fun showNotification(type: String) {
        val channelId = "sleep_reminders"
        val notificationId = when (type) {
            "bedtime" -> 1
            "wakeup" -> 2
            else -> 3
        }

        createNotificationChannel()

        val title = when (type) {
            "bedtime" -> "Time for Bed 🌙"
            "wakeup" -> "Good Morning! ☀️"
            else -> "Sleep Reminder"
        }

        val message = when (type) {
            "bedtime" -> "It's time to wind down and prepare for sleep"
            "wakeup" -> "Time to wake up and start your day!"
            else -> "Remember to track your sleep"
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        with(NotificationManagerCompat.from(applicationContext)) {
            notify(notificationId, notification)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Sleep Reminders"
            val descriptionText = "Notifications for sleep tracking"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("sleep_reminders", name, importance).apply {
                description = descriptionText
            }

            val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        fun scheduleBedtimeReminder(context: Context, hour: Int, minute: Int) {
            val currentTime = java.util.Calendar.getInstance()
            val targetTime = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, hour)
                set(java.util.Calendar.MINUTE, minute)
                set(java.util.Calendar.SECOND, 0)
            }

            if (targetTime.before(currentTime)) {
                targetTime.add(java.util.Calendar.DAY_OF_MONTH, 1)
            }

            val delay = targetTime.timeInMillis - currentTime.timeInMillis

            val workRequest = OneTimeWorkRequestBuilder<SleepReminderWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(workDataOf("type" to "bedtime"))
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "bedtime_reminder",
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
        }

        fun scheduleWakeupReminder(context: Context, hour: Int, minute: Int) {
            val currentTime = java.util.Calendar.getInstance()
            val targetTime = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, hour)
                set(java.util.Calendar.MINUTE, minute)
                set(java.util.Calendar.SECOND, 0)
            }

            if (targetTime.before(currentTime)) {
                targetTime.add(java.util.Calendar.DAY_OF_MONTH, 1)
            }

            val delay = targetTime.timeInMillis - currentTime.timeInMillis

            val workRequest = OneTimeWorkRequestBuilder<SleepReminderWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(workDataOf("type" to "wakeup"))
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "wakeup_reminder",
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
        }

        fun cancelAllReminders(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork("bedtime_reminder")
            WorkManager.getInstance(context).cancelUniqueWork("wakeup_reminder")
        }
    }
}
