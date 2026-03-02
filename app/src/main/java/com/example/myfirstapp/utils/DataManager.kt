package com.example.myfirstapp.utils

import android.util.Log
import com.example.myfirstapp.repository.MessRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataManager @Inject constructor(
    private val userPreferences: UserPreferences,
    private val messRepository: MessRepository
) {
    
    /**
     * Handles proper data management when switching to login mode (cloud only)
     */
    suspend fun switchToLoginMode(userId: String) {
        try {
            Log.d("DataManager", "Switching to login mode - CLOUD ONLY for user: $userId")
            
            // ONLY clear local data when actually logging in
            Log.d("DataManager", "Clearing guest user local data for cloud-only mode")
            messRepository.clearActiveSession()
            
            // Update preferences
            userPreferences.setUserLoggedIn(true, userId)
            userPreferences.setSkipMode(false)
            
            Log.d("DataManager", "Login mode activated - guest data cleared")
            
        } catch (e: Exception) {
            Log.e("DataManager", "Error switching to login mode: ${e.message}")
            throw e
        }
    }
    
    /**
     * Handles switching to skip mode (local only storage)
     */
    suspend fun switchToSkipMode() {
        try {
            Log.d("DataManager", "Switching to skip mode - LOCAL ONLY")
            
            // Sign out from Firebase
            messRepository.signOutFromFirebase()
            
            // Update preferences - DON'T clear local data
            userPreferences.setSkipMode(true)
            userPreferences.setUserLoggedIn(false, null)
            
            Log.d("DataManager", "Skip mode activated - local data preserved")
            
        } catch (e: Exception) {
            Log.e("DataManager", "Error switching to skip mode: ${e.message}")
            throw e
        }
    }
    
    /**
     * Handles user logout properly with data clearing
     */
    suspend fun logout() {
        try {
            Log.d("DataManager", "Logging out user")
            
            // Clear all data when user logs out - IMPORTANT for security
            messRepository.clearActiveSession()
            
            // Update preferences - CLEAR USER ID completely
            userPreferences.setUserLoggedIn(false, null)
            userPreferences.setSkipMode(false)
            
            Log.d("DataManager", "User logged out - all data cleared")
            
        } catch (e: Exception) {
            Log.e("DataManager", "Error during logout: ${e.message}")
            throw e
        }
    }
    
    /**
     * Handles switching between different user accounts (cloud only)
     */
    suspend fun switchUser(newUserId: String) {
        try {
            Log.d("DataManager", "Switching to user: $newUserId - CLOUD ONLY")
            
            // IMPORTANT: Clear local session first for instant UI update
            messRepository.clearActiveSession()
            
            // Update preferences to new user
            userPreferences.setUserLoggedIn(true, newUserId)
            userPreferences.setSkipMode(false)
            
            // Fetch new user's cloud data
            messRepository.fetchUserCloudData()
            
            Log.d("DataManager", "User switched - all data will save to cloud only")
            
        } catch (e: Exception) {
            Log.e("DataManager", "Error switching user: ${e.message}")
            throw e
        }
    }
    
    /**
     * Check if local database has any data
     */
    private suspend fun checkIfLocalDataExists(): Boolean {
        return messRepository.hasLocalData()
    }
    
    /**
     * Restore backup data to logged-in account (clears old data first)
     */
    suspend fun restoreBackupToAccount(backupUri: android.net.Uri, context: android.content.Context, database: com.example.myfirstapp.data.AppDatabase) {
        try {
            Log.d("DataManager", "Restoring backup to logged-in account")
            
            val isLoggedIn = userPreferences.isUserLoggedIn.first()
            if (!isLoggedIn) {
                throw Exception("Must be logged in to restore backup")
            }
            
            // Create BackupHelper with MessRepository for proper sync
            val backupHelper = com.example.myfirstapp.utils.BackupHelper(
                context = context,
                database = database,
                messRepository = messRepository
            )
            
            // Import will automatically clear old data and sync new data to cloud
            backupHelper.importData(backupUri) {
                Log.d("DataManager", "Backup restored and synced to cloud successfully")
            }
            
        } catch (e: Exception) {
            Log.e("DataManager", "Error restoring backup: ${e.message}")
            throw e
        }
    }
    /**
     * Clear all data with instant UI update
     */
    suspend fun clearAllDataInstant() {
        try {
            Log.d("DataManager", "Clearing all data with instant UI update")
            
            val isLoggedIn = userPreferences.isUserLoggedIn.first()
            val isSkipMode = userPreferences.isSkipMode.first()
            
            if (isLoggedIn && !isSkipMode) {
                // Login mode: Clear cloud data only (local is just for UI display)
                Log.d("DataManager", "Login mode - clearing cloud data only")
                messRepository.clearAllDataRealtime()
            } else {
                // Skip mode: Clear local data only
                Log.d("DataManager", "Skip mode - clearing local data only")
                messRepository.clearActiveSession()
            }
            
            Log.d("DataManager", "All data cleared with instant UI update")
            
        } catch (e: Exception) {
            Log.e("DataManager", "Error clearing all data: ${e.message}")
            throw e
        }
    }
    
    /**
     * Get current data storage mode
     */
    suspend fun getCurrentMode(): DataMode {
        val isLoggedIn = userPreferences.isUserLoggedIn.first()
        val isSkipMode = userPreferences.isSkipMode.first()
        
        return when {
            isSkipMode -> DataMode.LOCAL_ONLY     // Skip = Local only
            isLoggedIn -> DataMode.CLOUD_ONLY     // Login = Cloud only
            else -> DataMode.NOT_INITIALIZED      // Initial state
        }
    }
}

enum class DataMode {
    LOCAL_ONLY,        // Skip mode - data saved locally only, no cloud sync
    CLOUD_ONLY,        // Login mode - data saved to cloud only, no local storage
    NOT_INITIALIZED    // Initial state
}