package com.example.myfirstapp.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Reminder"
        val message = intent.getStringExtra("message") ?: "Check your app"
        val notificationId = intent.getIntExtra("notification_id", 0)
        val hour = intent.getIntExtra("hour", 0)
        val minute = intent.getIntExtra("minute", 0)

        NotificationHelper.showNotification(context, title, message, notificationId)

        // Reschedule for next day - this ensures the alarm keeps working daily
        AlarmScheduler.scheduleReminder(context, notificationId, hour, minute, title, message)
    }
}
