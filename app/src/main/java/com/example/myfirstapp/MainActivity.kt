package com.example.myfirstapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.lifecycleScope
import com.example.myfirstapp.ui.theme.MyFirstAppTheme
import com.example.myfirstapp.utils.AlarmScheduler
import com.example.myfirstapp.utils.AppStrings
import com.example.myfirstapp.utils.NotificationHelper
import com.example.myfirstapp.utils.UserPreferences
import com.example.myfirstapp.viewmodel.FriedFineViewModel
import com.example.myfirstapp.viewmodel.MainViewModel
import com.example.myfirstapp.viewmodel.MessViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private fun scheduleRemindersOnStart() {
        // Move this to IO dispatcher to avoid blocking main thread
        lifecycleScope.launch(Dispatchers.IO) {
            val userPreferences = UserPreferences(this@MainActivity)
            val language = userPreferences.appLanguage.first()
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
                        this@MainActivity, 2001, hour, minute,
                        AppStrings.get("meal reminder", language),
                        "Don't forget to update your meal status today!"
                    )
                }
                if (isExpenseReminderEnabled) {
                    val hour = (expenseReminderTime / 60).toInt()
                    val minute = (expenseReminderTime % 60).toInt()
                    AlarmScheduler.scheduleReminder(
                        this@MainActivity, 2002, hour, minute,
                        AppStrings.get("expense reminder", language),
                        "Have you added today's expenses?"
                    )
                }
                if (isPaymentReminderEnabled) {
                    val hour = (paymentReminderTime / 60).toInt()
                    val minute = (paymentReminderTime % 60).toInt()
                    AlarmScheduler.scheduleReminder(
                        this@MainActivity, 2003, hour, minute,
                        AppStrings.get("payment reminder", language),
                        "Check for any pending payments."
                    )
                }
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Initialize Notification Channel
        NotificationHelper.createNotificationChannel(this)

        // Schedule reminders on app start
        scheduleRemindersOnStart()

        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = hiltViewModel()
            val messViewModel: MessViewModel = hiltViewModel()
            val friedFineViewModel: FriedFineViewModel = hiltViewModel()
            
            // Collecting the combined UI state
            val uiState by mainViewModel.uiState.collectAsState()

            // Keep showing splash screen until preferences are loaded
            splashScreen.setKeepOnScreenCondition { uiState.isLoading }

            // Only show UI when loading is complete
            if (!uiState.isLoading) {
                val isDarkMode = uiState.isDarkMode ?: true // Default to dark if null (fallback)
                val appLanguage = uiState.appLanguage ?: "en"

                MyFirstAppTheme(darkTheme = isDarkMode) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AppNavigation(
                            mainViewModel = mainViewModel,
                            messViewModel = messViewModel,
                            friedFineViewModel = friedFineViewModel,
                            appLanguage = appLanguage
                        )
                    }
                }
            }
        }
    }
}
