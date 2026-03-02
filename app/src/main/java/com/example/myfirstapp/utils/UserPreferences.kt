package com.example.myfirstapp.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class UserPreferences(private val context: Context) {

    companion object {
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val MEAL_REMINDER = booleanPreferencesKey("meal_reminder")
        val MEAL_REMINDER_TIME = longPreferencesKey("meal_reminder_time")
        val EXPENSE_REMINDER = booleanPreferencesKey("expense_reminder")
        val EXPENSE_REMINDER_TIME = longPreferencesKey("expense_reminder_time")
        val PAYMENT_REMINDER = booleanPreferencesKey("payment_reminder")
        val PAYMENT_REMINDER_TIME = longPreferencesKey("payment_reminder_time")
        val APP_TITLE = stringPreferencesKey("app_title")
        val LOGO_URI = stringPreferencesKey("logo_uri")
        val DRAWER_WIDTH = intPreferencesKey("drawer_width")
        val MEAL_CUSTOM_MESSAGE = stringPreferencesKey("meal_custom_message")
        val EXPENSE_CUSTOM_MESSAGE = stringPreferencesKey("expense_custom_message")
        val PAYMENT_CUSTOM_MESSAGE = stringPreferencesKey("payment_custom_message")
        
        // Login/Skip preferences
        val IS_USER_LOGGED_IN = booleanPreferencesKey("is_user_logged_in")
        val USER_ID = stringPreferencesKey("user_id")
        val IS_SKIP_MODE = booleanPreferencesKey("is_skip_mode")
    }

    val appLanguage: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[APP_LANGUAGE] ?: "en" // Default English
        }

    val isDarkMode: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[DARK_MODE] ?: false // Default Light Mode
        }

    val isNotificationsEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[NOTIFICATIONS_ENABLED] ?: true // Default Enabled
        }

    val isMealReminderEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[MEAL_REMINDER] ?: true // Default Enabled
        }
    
    val mealReminderTime: Flow<Long> = context.dataStore.data
        .map { preferences ->
            // Default 20:00 (8 PM)
            preferences[MEAL_REMINDER_TIME] ?: (20 * 60 + 0).toLong() 
        }
        
    val isExpenseReminderEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[EXPENSE_REMINDER] ?: true // Default Enabled
        }
    
    val expenseReminderTime: Flow<Long> = context.dataStore.data
        .map { preferences ->
            // Default 21:00 (9 PM)
            preferences[EXPENSE_REMINDER_TIME] ?: (21 * 60 + 0).toLong()
        }
        
    val isPaymentReminderEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[PAYMENT_REMINDER] ?: true // Default Enabled
        }

    val paymentReminderTime: Flow<Long> = context.dataStore.data
        .map { preferences ->
            // Default 10:00 (10 AM)
            preferences[PAYMENT_REMINDER_TIME] ?: (10 * 60 + 0).toLong()
        }

    val appTitle: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[APP_TITLE] ?: "Mess Manager" // Default Title
        }
        
    val logoUri: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[LOGO_URI]
        }

    val drawerWidth: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[DRAWER_WIDTH] ?: 360 // Default 360dp
        }

    val mealCustomMessage: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[MEAL_CUSTOM_MESSAGE] ?: "Don't forget to update your meal status!"
        }

    val expenseCustomMessage: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[EXPENSE_CUSTOM_MESSAGE] ?: "Have you added today's expenses?"
        }

    val paymentCustomMessage: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[PAYMENT_CUSTOM_MESSAGE] ?: "Check for any pending payments."
        }
        
    val isUserLoggedIn: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[IS_USER_LOGGED_IN] ?: false
        }
    
    val userId: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[USER_ID]
        }
        
    val isSkipMode: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[IS_SKIP_MODE] ?: false
        }

    suspend fun setLanguage(language: String) {
        context.dataStore.edit { preferences ->
            preferences[APP_LANGUAGE] = language
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_MODE] = enabled
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setMealReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[MEAL_REMINDER] = enabled
        }
    }
    
    suspend fun setMealReminderTime(timeInMinutes: Long) {
        context.dataStore.edit { preferences ->
            preferences[MEAL_REMINDER_TIME] = timeInMinutes
        }
    }

    suspend fun setExpenseReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[EXPENSE_REMINDER] = enabled
        }
    }
    
    suspend fun setExpenseReminderTime(timeInMinutes: Long) {
        context.dataStore.edit { preferences ->
            preferences[EXPENSE_REMINDER_TIME] = timeInMinutes
        }
    }

    suspend fun setPaymentReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PAYMENT_REMINDER] = enabled
        }
    }
    
    suspend fun setPaymentReminderTime(timeInMinutes: Long) {
        context.dataStore.edit { preferences ->
            preferences[PAYMENT_REMINDER_TIME] = timeInMinutes
        }
    }

    suspend fun setAppTitle(title: String) {
        context.dataStore.edit { preferences ->
            preferences[APP_TITLE] = title
        }
    }
    
    suspend fun setLogoUri(uri: String) {
        context.dataStore.edit { preferences ->
            preferences[LOGO_URI] = uri
        }
    }

    suspend fun setDrawerWidth(width: Int) {
        context.dataStore.edit { preferences ->
            preferences[DRAWER_WIDTH] = width
        }
    }

    suspend fun setMealCustomMessage(message: String) {
        context.dataStore.edit { preferences ->
            preferences[MEAL_CUSTOM_MESSAGE] = message
        }
    }

    suspend fun setExpenseCustomMessage(message: String) {
        context.dataStore.edit { preferences ->
            preferences[EXPENSE_CUSTOM_MESSAGE] = message
        }
    }

    suspend fun setPaymentCustomMessage(message: String) {
        context.dataStore.edit { preferences ->
            preferences[PAYMENT_CUSTOM_MESSAGE] = message
        }
    }
    
    suspend fun setUserLoggedIn(loggedIn: Boolean, id: String? = null) {
        context.dataStore.edit { preferences ->
            preferences[IS_USER_LOGGED_IN] = loggedIn
            if (id != null) {
                preferences[USER_ID] = id
            } else if (!loggedIn) {
                preferences.remove(USER_ID)
            }
        }
    }
    
    suspend fun setSkipMode(skip: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_SKIP_MODE] = skip
        }
    }
}
