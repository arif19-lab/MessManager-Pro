package com.example.myfirstapp.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstapp.repository.DashboardPreferencesRepository
import com.example.myfirstapp.repository.MessRepository
import com.example.myfirstapp.utils.DataManager
import com.example.myfirstapp.utils.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainUiState(
    val isDarkMode: Boolean? = null, // Nullable to represent "not loaded yet"
    val appLanguage: String? = null,
    val isUserLoggedIn: Boolean = false,
    val isSkipMode: Boolean = false
) {
    val isLoading: Boolean
        get() = isDarkMode == null || appLanguage == null
}

@HiltViewModel
class MainViewModel @Inject constructor(
    application: Application,
    private val userPreferences: UserPreferences,
    private val messRepository: MessRepository,
    private val dataManager: DataManager
) : AndroidViewModel(application) {
    
    private val sharedPreferences: SharedPreferences = application.getSharedPreferences("dashboard_prefs", Context.MODE_PRIVATE)
    val dashboardPreferencesRepository = DashboardPreferencesRepository(sharedPreferences)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            dashboardPreferencesRepository.loadCards()
        }
        
        // Listen for login status changes to trigger data sync ONLY when actively logging in
        viewModelScope.launch {
            combine(
                userPreferences.isUserLoggedIn,
                userPreferences.isSkipMode,
                userPreferences.userId
            ) { isLoggedIn, isSkipMode, userId ->
                Triple(isLoggedIn, isSkipMode, userId)
            }.collect { (isLoggedIn, isSkipMode, userId) ->
                // Only fetch cloud data when user is actively logged in AND not in skip mode
                // Do NOT fetch on app restart or when switching modes
                if (isLoggedIn && !isSkipMode && userId != null) {
                    Log.d("MainViewModel", "User is in login mode - cloud data will be fetched when needed")
                    // Note: fetchUserCloudData() will be called from DataManager.switchToLoginMode() only
                }
            }
        }
    }

    val uiState: StateFlow<MainUiState> = combine(
        userPreferences.isDarkMode,
        userPreferences.appLanguage,
        userPreferences.isUserLoggedIn,
        userPreferences.isSkipMode
    ) { isDarkMode, appLanguage, isLoggedIn, isSkipMode ->
        MainUiState(
            isDarkMode = isDarkMode, 
            appLanguage = appLanguage,
            isUserLoggedIn = isLoggedIn,
            isSkipMode = isSkipMode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    val isNotificationsEnabled: StateFlow<Boolean> = userPreferences.isNotificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val isMealReminderEnabled: StateFlow<Boolean> = userPreferences.isMealReminderEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
        
    val mealReminderTime: StateFlow<Long> = userPreferences.mealReminderTime
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 20 * 60L)

    val isExpenseReminderEnabled: StateFlow<Boolean> = userPreferences.isExpenseReminderEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
        
    val expenseReminderTime: StateFlow<Long> = userPreferences.expenseReminderTime
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 21 * 60L)

    val isPaymentReminderEnabled: StateFlow<Boolean> = userPreferences.isPaymentReminderEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
        
    val paymentReminderTime: StateFlow<Long> = userPreferences.paymentReminderTime
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 10 * 60L)
        
    val appTitle: StateFlow<String> = userPreferences.appTitle
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Mess Manager")
        
    val logoUri: StateFlow<String?> = userPreferences.logoUri
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
        
    private val _logoRefreshTrigger = MutableStateFlow(System.currentTimeMillis())
    val logoRefreshTrigger: StateFlow<Long> = _logoRefreshTrigger.asStateFlow()

    val drawerWidth: StateFlow<Int> = userPreferences.drawerWidth
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 360)

    val mealCustomMessage: StateFlow<String> = userPreferences.mealCustomMessage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Don't forget to update your meal status!")

    val expenseCustomMessage: StateFlow<String> = userPreferences.expenseCustomMessage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Have you added today's expenses?")

    val paymentCustomMessage: StateFlow<String> = userPreferences.paymentCustomMessage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Check for any pending payments.")


    fun setLanguage(language: String) {
        viewModelScope.launch {
            userPreferences.setLanguage(language)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setDarkMode(enabled)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setNotificationsEnabled(enabled)
        }
    }

    fun setMealReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setMealReminderEnabled(enabled)
        }
    }
    
    fun setMealReminderTime(timeInMinutes: Long) {
        viewModelScope.launch {
            userPreferences.setMealReminderTime(timeInMinutes)
        }
    }

    fun setExpenseReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setExpenseReminderEnabled(enabled)
        }
    }
    
    fun setExpenseReminderTime(timeInMinutes: Long) {
        viewModelScope.launch {
            userPreferences.setExpenseReminderTime(timeInMinutes)
        }
    }

    fun setPaymentReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setPaymentReminderEnabled(enabled)
        }
    }
    
    fun setPaymentReminderTime(timeInMinutes: Long) {
        viewModelScope.launch {
            userPreferences.setPaymentReminderTime(timeInMinutes)
        }
    }
    
    fun setAppTitle(title: String) {
        viewModelScope.launch {
            userPreferences.setAppTitle(title)
        }
    }
    
    fun saveLogoUri(uri: Uri) {
        val context = getApplication<Application>().applicationContext
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        context.contentResolver.takePersistableUriPermission(uri, flags)
        viewModelScope.launch {
            userPreferences.setLogoUri(uri.toString())
        }
    }
    
    fun refreshLogo() {
        // Force refresh by updating timestamp
        _logoRefreshTrigger.value = System.currentTimeMillis()
    }

    fun setDrawerWidth(width: Int) {
        viewModelScope.launch {
            userPreferences.setDrawerWidth(width)
        }
    }

    fun setMealCustomMessage(message: String) {
        viewModelScope.launch {
            userPreferences.setMealCustomMessage(message)
        }
    }

    fun setExpenseCustomMessage(message: String) {
        viewModelScope.launch {
            userPreferences.setExpenseCustomMessage(message)
        }
    }

    fun setPaymentCustomMessage(message: String) {
        viewModelScope.launch {
            userPreferences.setPaymentCustomMessage(message)
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            // Clear all local data on logout for security
            clearLocalData()
            dataManager.logout()
        }
    }
    
    fun clearLocalData() {
        viewModelScope.launch(Dispatchers.IO) {
            // শুধু local data clear করবে
            messRepository.clearActiveSession()
        }
    }
    
    fun clearCloudData() {
        viewModelScope.launch(Dispatchers.IO) {
            if (dataManager.getCurrentMode() == com.example.myfirstapp.utils.DataMode.CLOUD_ONLY) {
                // Local + Cloud দুটোই clear করবে
                dataManager.clearAllDataInstant()
            }
        }
    }
    
    fun clearAllData() {
        viewModelScope.launch(Dispatchers.IO) {
            dataManager.clearAllDataInstant()
        }
    }
    
    fun restoreBackupData(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val context = getApplication<Application>().applicationContext
                val database = com.example.myfirstapp.data.AppDatabase.getDatabase(context)
                val backupHelper = com.example.myfirstapp.utils.BackupHelper(
                    context = context,
                    database = database,
                    messRepository = messRepository
                )
                backupHelper.importData(uri)
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error restoring backup: ${e.message}")
            }
        }
    }

}
