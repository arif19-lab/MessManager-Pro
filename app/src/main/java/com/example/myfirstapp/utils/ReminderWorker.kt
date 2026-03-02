package com.example.myfirstapp.utils

import android.content.Context
import androidx.work.*
import java.util.Calendar
import java.util.concurrent.TimeUnit

class ReminderWorker(context: Context, workerParams: WorkerParameters) :
    Worker(context, workerParams) {

    override fun doWork(): Result {
        val title = inputData.getString("title") ?: "Reminder"
        val message = inputData.getString("message") ?: "Don't forget to check your mess app!"
        val notificationId = inputData.getInt("notification_id", System.currentTimeMillis().toInt())

        NotificationHelper.showNotification(applicationContext, title, message, notificationId)

        return Result.success()
    }

    companion object {
        fun scheduleReminder(
            context: Context,
            tag: String,
            hour: Int,
            minute: Int,
            title: String,
            message: String,
            notificationId: Int
        ) {
            val workManager = WorkManager.getInstance(context)
            
            // Cancel existing work with this tag
            workManager.cancelAllWorkByTag(tag)

            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                
                if (before(now)) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val initialDelay = target.timeInMillis - now.timeInMillis

            val data = Data.Builder()
                .putString("title", title)
                .putString("message", message)
                .putInt("notification_id", notificationId)
                .build()

            val reminderRequest = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                .addTag(tag)
                .setInputData(data)
                .build()

            workManager.enqueueUniquePeriodicWork(
                tag,
                ExistingPeriodicWorkPolicy.UPDATE,
                reminderRequest
            )
        }
        
        fun cancelReminder(context: Context, tag: String) {
             WorkManager.getInstance(context).cancelAllWorkByTag(tag)
        }
    }
}
