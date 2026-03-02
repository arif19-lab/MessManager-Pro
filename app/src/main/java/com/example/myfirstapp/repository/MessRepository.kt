package com.example.myfirstapp.repository

import android.util.Log
import com.example.myfirstapp.data.dao.MessDao
import com.example.myfirstapp.data.entity.Cycle
import com.example.myfirstapp.data.entity.Expense
import com.example.myfirstapp.data.entity.FriedFine
import com.example.myfirstapp.data.entity.Meal
import com.example.myfirstapp.data.entity.Member
import com.example.myfirstapp.data.entity.Payment
import com.example.myfirstapp.data.entity.ShopDue
import com.example.myfirstapp.firebase.Firebase
import com.example.myfirstapp.utils.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessRepository @Inject constructor(
    private val messDao: MessDao,
    private val firebase: Firebase,
    private val userPreferences: UserPreferences
) {
    // Local data always first (for Skip Mode only)
    val allMembers: Flow<List<Member>> = messDao.getAllMembers()
    val allMeals: Flow<List<Meal>> = messDao.getAllMeals()
    val allExpenses: Flow<List<Expense>> = messDao.getAllExpenses()
    val allPayments: Flow<List<Payment>> = messDao.getAllPayments()
    val allShopDue: Flow<List<ShopDue>> = messDao.getAllShopDue()
    val allFriedFine: Flow<List<FriedFine>> = messDao.getAllFriedFine()

    // Dashboard-related flows
    val totalMealsInCurrentCycle: Flow<Double> = messDao.getTotalMealsInCurrentCycle()
    val totalExpensesInCurrentCycle: Flow<Double> = messDao.getTotalExpensesInCurrentCycle()
    val totalPaymentsInCurrentCycle: Flow<Double> = messDao.getTotalPaymentsInCurrentCycle()
    val totalShopDueInCurrentCycle: Flow<Double> = messDao.getTotalShopDueInCurrentCycle()
    val totalFriedFineInCurrentCycle: Flow<Double> = messDao.getTotalFriedFineInCurrentCycle()
    val activeMembersCount: Flow<Int> = messDao.getActiveMembersCount()
    
    // Repository Scope for background sync tasks
    private val repoScope = CoroutineScope(Dispatchers.IO)

    // Helper to check current mode
    private suspend fun isLoginMode(): Boolean {
        val isLoggedIn = userPreferences.isUserLoggedIn.first()
        val isSkipMode = userPreferences.isSkipMode.first()
        return isLoggedIn && !isSkipMode && firebase.isUserAuthenticated()
    }
    
    private suspend fun isGuestMode(): Boolean {
        val isSkipMode = userPreferences.isSkipMode.first()
        return isSkipMode
    }
    
    fun getUserId(): String? {
        return firebase.currentUserId
    }

    suspend fun insertMember(member: Member) {
        if (isGuestMode()) {
            // Guest Mode: Store in local only
            messDao.insertMember(member)
        } else if (isLoginMode()) {
            // Login Mode: Store in cloud only + show in UI
            val result = firebase.saveData(Firebase.COLLECTION_MEMBERS, member.id, member)
            if (result.isSuccess) {
                messDao.insertMember(member) // For UI display
                Log.d("FirestoreSync", "✅ Member saved to cloud: ${member.name}")
            }
        }
    }

    suspend fun updateMember(member: Member) {
        if (isGuestMode()) {
            messDao.updateMember(member)
        } else if (isLoginMode()) {
            val result = firebase.saveData(Firebase.COLLECTION_MEMBERS, member.id, member)
            if (result.isSuccess) {
                messDao.updateMember(member)
                Log.d("FirestoreSync", "✅ Member updated to cloud: ${member.name}")
            }
        }
    }
    
    suspend fun deleteMember(member: Member) {
        if (isGuestMode()) {
            messDao.deleteMember(member)
        } else if (isLoginMode()) {
            firebase.deleteData(Firebase.COLLECTION_MEMBERS, member.id)
            messDao.deleteMember(member)
        }
    }

    suspend fun insertMeal(meal: Meal) {
        if (isGuestMode()) {
            messDao.insertMeal(meal)
        } else if (isLoginMode()) {
            val result = firebase.saveData(Firebase.COLLECTION_MEALS, meal.id, meal)
            if (result.isSuccess) {
                messDao.insertMeal(meal)
                Log.d("FirestoreSync", "✅ Meal saved to cloud: ${meal.id}")
            }
        }
    }

    suspend fun insertMeals(meals: List<Meal>) {
        if (isGuestMode()) {
            messDao.insertMeals(meals)
        } else if (isLoginMode()) {
            val dataMap = meals.associate { it.id to it }
            firebase.saveBatchData(Firebase.COLLECTION_MEALS, dataMap)
            messDao.insertMeals(meals)
        }
    }

    suspend fun insertExpense(expense: Expense) {
        if (isGuestMode()) {
            messDao.insertExpense(expense)
        } else if (isLoginMode()) {
            val result = firebase.saveData(Firebase.COLLECTION_EXPENSES, expense.id, expense)
            if (result.isSuccess) {
                messDao.insertExpense(expense)
                Log.d("FirestoreSync", "✅ Expense saved to cloud: ${expense.note}")
            }
        }
    }
    
    suspend fun updateExpense(expense: Expense) {
        if (isGuestMode()) {
            messDao.insertExpense(expense)
        } else if (isLoginMode()) {
            val result = firebase.saveData(Firebase.COLLECTION_EXPENSES, expense.id, expense)
            if (result.isSuccess) {
                messDao.insertExpense(expense)
                Log.d("FirestoreSync", "✅ Expense updated to cloud: ${expense.note}")
            }
        }
    }
    
    suspend fun deleteExpense(expense: Expense) {
        if (isGuestMode()) {
            messDao.deleteExpense(expense)
        } else if (isLoginMode()) {
            firebase.deleteData(Firebase.COLLECTION_EXPENSES, expense.id)
            messDao.deleteExpense(expense)
        }
    }

    suspend fun insertPayment(payment: Payment) {
        if (isGuestMode()) {
            messDao.insertPayment(payment)
        } else if (isLoginMode()) {
            val result = firebase.saveData(Firebase.COLLECTION_PAYMENTS, payment.id, payment)
            if (result.isSuccess) {
                messDao.insertPayment(payment)
                Log.d("FirestoreSync", "✅ Payment saved to cloud: ${payment.amount}")
            }
        }
    }
    
    suspend fun updatePayment(payment: Payment) {
        if (isGuestMode()) {
            messDao.insertPayment(payment)
        } else if (isLoginMode()) {
            val result = firebase.saveData(Firebase.COLLECTION_PAYMENTS, payment.id, payment)
            if (result.isSuccess) {
                messDao.insertPayment(payment)
                Log.d("FirestoreSync", "✅ Payment updated to cloud: ${payment.amount}")
            }
        }
    }
    
    suspend fun deletePayment(payment: Payment) {
        if (isGuestMode()) {
            messDao.deletePayment(payment)
        } else if (isLoginMode()) {
            firebase.deleteData(Firebase.COLLECTION_PAYMENTS, payment.id)
            messDao.deletePayment(payment)
        }
    }

    fun getMealsByDate(date: Long): Flow<List<Meal>> = messDao.getMealsByDate(date)
    fun getMealsByMember(memberId: String): Flow<List<Meal>> = messDao.getMealsByMember(memberId)
    fun getPaymentsByMember(memberId: String): Flow<List<Payment>> = messDao.getPaymentsByMember(memberId)
    fun getTotalPaymentsByMember(memberId: String): Flow<Double?> = messDao.getTotalPaymentsByMember(memberId)

    suspend fun insertShopDue(shopDue: ShopDue) {
        if (isGuestMode()) {
            messDao.insertShopDue(shopDue)
        } else if (isLoginMode()) {
            val result = firebase.saveData(Firebase.COLLECTION_SHOP_DUE, shopDue.id.toString(), shopDue)
            if (result.isSuccess) {
                messDao.insertShopDue(shopDue)
                Log.d("FirestoreSync", "✅ ShopDue saved to cloud: ${shopDue.note}")
            }
        }
    }
    
    suspend fun updateShopDue(shopDue: ShopDue) {
        if (isGuestMode()) {
            messDao.updateShopDue(shopDue)
        } else if (isLoginMode()) {
            val result = firebase.saveData(Firebase.COLLECTION_SHOP_DUE, shopDue.id.toString(), shopDue)
            if (result.isSuccess) {
                messDao.updateShopDue(shopDue)
                Log.d("FirestoreSync", "✅ ShopDue updated to cloud: ${shopDue.note}")
            }
        }
    }
    
    suspend fun deleteShopDue(shopDue: ShopDue) {
        if (isGuestMode()) {
            messDao.deleteShopDue(shopDue)
        } else if (isLoginMode()) {
            firebase.deleteData(Firebase.COLLECTION_SHOP_DUE, shopDue.id.toString())
            messDao.deleteShopDue(shopDue)
        }
    }

    suspend fun closeCurrentCycle() {
        val currentCycle = messDao.getCurrentCycle()
        if (currentCycle != null) {
            // Mark all data with current cycle ID
            messDao.markMealsAsSettledForCycle(currentCycle.id)
            messDao.markExpensesAsSettledForCycle(currentCycle.id)
            messDao.markPaymentsAsSettledForCycle(currentCycle.id)
            messDao.markAllShopDueAsSettled()
            messDao.markAllFriedFineAsSettled()
            
            // Close current cycle
            val closedCycle = currentCycle.copy(
                endDate = System.currentTimeMillis(),
                isClosed = true
            )
            messDao.updateCycle(closedCycle)
            
            // Create new cycle
            val newCycle = Cycle(
                cycleNumber = currentCycle.cycleNumber + 1,
                startDate = System.currentTimeMillis(),
                isClosed = false
            )
            messDao.insertCycle(newCycle)
        } else {
            // First cycle
            val firstCycle = Cycle(
                cycleNumber = 1,
                startDate = System.currentTimeMillis(),
                isClosed = false
            )
            messDao.insertCycle(firstCycle)
        }
    }
    
    fun getAllCycles(): Flow<List<Cycle>> = messDao.getAllCycles()
    
    suspend fun getCurrentCycle(): Cycle? = messDao.getCurrentCycle()
    
    suspend fun ensureCurrentCycleExists() {
        val currentCycle = messDao.getCurrentCycle()
        if (currentCycle == null) {
            val firstCycle = Cycle(
                cycleNumber = 1,
                startDate = System.currentTimeMillis(),
                isClosed = false
            )
            messDao.insertCycle(firstCycle)
        }
    }
    
    fun getMealsByCycle(cycleId: String): Flow<List<Meal>> = messDao.getMealsByCycle(cycleId)
    fun getExpensesByCycle(cycleId: String): Flow<List<Expense>> = messDao.getExpensesByCycle(cycleId)
    fun getPaymentsByCycle(cycleId: String): Flow<List<Payment>> = messDao.getPaymentsByCycle(cycleId)
    
    suspend fun insertFriedFine(friedFine: FriedFine) {
        val currentUserId = getUserId() ?: "local"
        val friedFineWithUserId = friedFine.copy(userId = currentUserId)
        
        if (isGuestMode()) {
            messDao.insertFriedFine(friedFineWithUserId)
        } else if (isLoginMode()) {
            val result = firebase.saveData(Firebase.COLLECTION_FRIED_FINE, friedFineWithUserId.id, friedFineWithUserId)
            if (result.isSuccess) {
                messDao.insertFriedFine(friedFineWithUserId)
                Log.d("FirestoreSync", "✅ FriedFine saved to cloud: ${friedFineWithUserId.reason}")
            }
        }
    }
    
    suspend fun updateFriedFine(friedFine: FriedFine) {
        val currentUserId = getUserId() ?: "local"
        val friedFineWithUserId = friedFine.copy(userId = currentUserId)
        
        if (isGuestMode()) {
            messDao.updateFriedFine(friedFineWithUserId)
        } else if (isLoginMode()) {
            val result = firebase.saveData(Firebase.COLLECTION_FRIED_FINE, friedFineWithUserId.id, friedFineWithUserId)
            if (result.isSuccess) {
                messDao.updateFriedFine(friedFineWithUserId)
                Log.d("FirestoreSync", "✅ FriedFine updated to cloud: ${friedFineWithUserId.reason}")
            }
        }
    }
    
    suspend fun deleteFriedFine(friedFine: FriedFine) {
        if (isGuestMode()) {
            messDao.deleteFriedFine(friedFine)
        } else if (isLoginMode()) {
            firebase.deleteData(Firebase.COLLECTION_FRIED_FINE, friedFine.id)
            messDao.deleteFriedFine(friedFine)
        }
    }
    
    // Clear only cloud data (keep local cache)
    suspend fun clearCloudDataOnly() {
        try {
            if (firebase.isUserAuthenticated()) {
                Log.d("FirestoreSync", "Clearing cloud data only...")
                
                val cloudResult = firebase.clearAllUserData()
                if (cloudResult.isSuccess) {
                    Log.d("FirestoreSync", "✅ Cloud data cleared successfully")
                } else {
                    Log.e("FirestoreSync", "❌ Failed to clear cloud data: ${cloudResult.exceptionOrNull()?.message}")
                }
            } else {
                Log.w("FirestoreSync", "User not authenticated - cannot clear cloud data")
            }
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Error clearing cloud data: ${e.message}")
            throw e
        }
    }
    
    suspend fun clearAllDataRealtime() {
        val isSkipMode = userPreferences.isSkipMode.first()
        
        try {
            if (isSkipMode) {
                // Skip Mode: Clear local data only
                clearActiveSession()
                Log.d("FirestoreSync", "Local data cleared in skip mode")
            } else if (firebase.isUserAuthenticated()) {
                // Login Mode (Cloud-only): Clear cloud data and refresh UI
                clearActiveSession() // Clear local UI cache first for instant update
                
                // Clear cloud data with proper await
                val cloudResult = firebase.clearAllUserData()
                if (cloudResult.isSuccess) {
                    Log.d("FirestoreSync", "✅ Cloud data cleared successfully")
                } else {
                    Log.e("FirestoreSync", "❌ Failed to clear cloud data: ${cloudResult.exceptionOrNull()?.message}")
                }
                
                Log.d("FirestoreSync", "Cloud data cleared in login mode (cloud-only)")
            }
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Error clearing all data: ${e.message}")
            throw e
        }
    }
    
    fun signOutFromFirebase() {
        firebase.signOut()
        Log.d("FirestoreSync", "Signed out from Firebase")
    }
    
    // Clear only active session
    suspend fun clearActiveSession() {
        try {
            messDao.clearAllMembers()
            messDao.clearAllMeals()
            messDao.clearAllExpenses()
            messDao.clearAllPayments()
            messDao.clearAllShopDue()
            messDao.clearAllFriedFine()
            Log.d("FirestoreSync", "Active session cleared")
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Error clearing active session: ${e.message}")
        }
    }
    
    // Check if local data exists (for skip mode)
    suspend fun hasLocalData(): Boolean {
        return try {
            val members = messDao.getAllMembers().first()
            val meals = messDao.getAllMeals().first()
            val expenses = messDao.getAllExpenses().first()
            val payments = messDao.getAllPayments().first()
            val shopDue = messDao.getAllShopDue().first()
            val friedFine = messDao.getAllFriedFine().first()
            
            members.isNotEmpty() || meals.isNotEmpty() || expenses.isNotEmpty() || 
            payments.isNotEmpty() || shopDue.isNotEmpty() || friedFine.isNotEmpty()
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Error checking local data: ${e.message}")
            false
        }
    }

    // Migration using Firebase.kt
    suspend fun migrateLocalDataToFirestore() {
        if (!firebase.isUserAuthenticated()) {
            Log.e("FirestoreSync", "Cannot migrate: User not authenticated")
            return
        }
        
        try {
            val members = messDao.getAllMembers().first()
            val meals = messDao.getAllMeals().first()
            val expenses = messDao.getAllExpenses().first()
            val payments = messDao.getAllPayments().first()
            val shopDues = messDao.getAllShopDue().first()
            
            // Use Firebase.kt for batch operations
            if (members.isNotEmpty()) {
                val memberMap = members.associate { it.id to it }
                firebase.saveBatchData(Firebase.COLLECTION_MEMBERS, memberMap)
            }
            
            if (meals.isNotEmpty()) {
                val mealMap = meals.associate { it.id to it }
                firebase.saveBatchData(Firebase.COLLECTION_MEALS, mealMap)
            }
            
            if (expenses.isNotEmpty()) {
                val expenseMap = expenses.associate { it.id to it }
                firebase.saveBatchData(Firebase.COLLECTION_EXPENSES, expenseMap)
            }
            
            if (payments.isNotEmpty()) {
                val paymentMap = payments.associate { it.id to it }
                firebase.saveBatchData(Firebase.COLLECTION_PAYMENTS, paymentMap)
            }
            
            if (shopDues.isNotEmpty()) {
                val shopDueMap = shopDues.associate { it.id.toString() to it }
                firebase.saveBatchData(Firebase.COLLECTION_SHOP_DUE, shopDueMap)
            }
            
            val friedFines = messDao.getAllFriedFine().first()
            if (friedFines.isNotEmpty()) {
                val friedFineMap = friedFines.associate { it.id to it }
                firebase.saveBatchData(Firebase.COLLECTION_FRIED_FINE, friedFineMap)
            }
            
            Log.d("FirestoreSync", "Migration completed using Firebase.kt")
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Migration failed: ${e.message}")
        }
    }
    
    // Fetch user's cloud data for UI display (cloud-only mode)
    suspend fun fetchUserCloudData() {
        // Double check authentication and mode
        if (!firebase.isUserAuthenticated()) {
            Log.e("FirestoreSync", "Cannot fetch: User not authenticated")
            return
        }
        
        val isSkipMode = userPreferences.isSkipMode.first()
        val isLoggedIn = userPreferences.isUserLoggedIn.first()
        val userId = userPreferences.userId.first()
        
        // STRICT CHECK: Must be logged in, not in skip mode, and have valid user ID
        if (isSkipMode || !isLoggedIn || userId.isNullOrEmpty()) {
            Log.d("FirestoreSync", "Not fetching cloud data - Skip: $isSkipMode, LoggedIn: $isLoggedIn, UserId: $userId")
            return
        }
        
        try {
            Log.d("FirestoreSync", "Fetching cloud data for user: $userId")
            
            clearActiveSession()
            
            val membersResult = firebase.getData(Firebase.COLLECTION_MEMBERS, Member::class.java)
            if (membersResult.isSuccess) {
                val members = membersResult.getOrNull() ?: emptyList()
                members.forEach { member -> messDao.insertMember(member) }
            }
            
            val mealsResult = firebase.getData(Firebase.COLLECTION_MEALS, Meal::class.java)
            if (mealsResult.isSuccess) {
                val meals = mealsResult.getOrNull() ?: emptyList()
                messDao.insertMeals(meals)
            }
            
            val expensesResult = firebase.getData(Firebase.COLLECTION_EXPENSES, Expense::class.java)
            if (expensesResult.isSuccess) {
                val expenses = expensesResult.getOrNull() ?: emptyList()
                expenses.forEach { expense -> messDao.insertExpense(expense) }
            }
            
            val paymentsResult = firebase.getData(Firebase.COLLECTION_PAYMENTS, Payment::class.java)
            if (paymentsResult.isSuccess) {
                val payments = paymentsResult.getOrNull() ?: emptyList()
                payments.forEach { payment -> messDao.insertPayment(payment) }
            }
            
            val shopDuesResult = firebase.getData(Firebase.COLLECTION_SHOP_DUE, ShopDue::class.java)
            if (shopDuesResult.isSuccess) {
                val shopDues = shopDuesResult.getOrNull() ?: emptyList()
                shopDues.forEach { shopDue -> messDao.insertShopDue(shopDue) }
            }
            
            val friedFinesResult = firebase.getData(Firebase.COLLECTION_FRIED_FINE, FriedFine::class.java)
            if (friedFinesResult.isSuccess) {
                val friedFines = friedFinesResult.getOrNull() ?: emptyList()
                friedFines.forEach { friedFine -> messDao.insertFriedFine(friedFine) }
            }
            
        } catch (e: Exception) {
            Log.e("FirestoreSync", "❌ Error fetching cloud data: ${e.message}")
        }
    }
}
