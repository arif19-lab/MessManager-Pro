package com.example.myfirstapp.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            val userPreferences = UserPreferences(context)
            
            // Using a custom scope that will be cancelled once the work is done
            val job = SupervisorJob()
            val scope = CoroutineScope(Dispatchers.IO + job)

            scope.launch {
                try {
                    // Reschedule all reminders after device boot
                    val language = userPreferences.appLanguage.first() ?: "en"
                    val isNotificationsEnabled = userPreferences.isNotificationsEnabled.first()
                    val isMealReminderEnabled = userPreferences.isMealReminderEnabled.first()
                    val mealReminderTime = userPreferences.mealReminderTime.first()
                    val isExpenseReminderEnabled = userPreferences.isExpenseReminderEnabled.first()
                    val expenseReminderTime = userPreferences.expenseReminderTime.first()
                    val isPaymentReminderEnabled = userPreferences.isPaymentReminderEnabled.first()
                    val paymentReminderTime = userPreferences.paymentReminderTime.first()

                    if (isNotificationsEnabled) {
                        if (isMealReminderEnabled) {
                            val hour = (mealReminderTime / 60).toInt()
                            val minute = (mealReminderTime % 60).toInt()
                            AlarmScheduler.scheduleReminder(
                                context, 2001, hour, minute,
                                AppStrings.get("meal_reminder", language),
                                "Don't forget to update your meal status today!"
                            )
                        }
                        if (isExpenseReminderEnabled) {
                            val hour = (expenseReminderTime / 60).toInt()
                            val minute = (expenseReminderTime % 60).toInt()
                            AlarmScheduler.scheduleReminder(
                                context, 2002, hour, minute,
                                AppStrings.get("expense_reminder", language),
                                "Have you added today's expenses?"
                            )
                        }
                        if (isPaymentReminderEnabled) {
                            val hour = (paymentReminderTime / 60).toInt()
                            val minute = (paymentReminderTime % 60).toInt()
                            AlarmScheduler.scheduleReminder(
                                context, 2003, hour, minute,
                                AppStrings.get("payment_reminder", language),
                                "Check for any pending payments."
                            )
                        }
                    }
                } finally {
                    // Always finish the pending result to release the wake lock
                    pendingResult.finish()
                    job.cancel() // Cancel the scope to clean up resources
                }
            }
        }
    }
}