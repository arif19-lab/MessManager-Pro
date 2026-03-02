package com.example.myfirstapp.data.dao

import androidx.room.*
import com.example.myfirstapp.data.entity.Cycle
import com.example.myfirstapp.data.entity.Expense
import com.example.myfirstapp.data.entity.FriedFine
import com.example.myfirstapp.data.entity.Meal
import com.example.myfirstapp.data.entity.Member
import com.example.myfirstapp.data.entity.Payment
import com.example.myfirstapp.data.entity.ShopDue
import kotlinx.coroutines.flow.Flow

@Dao
interface MessDao {
    // Members
    @Query("SELECT * FROM members")
    fun getAllMembers(): Flow<List<Member>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member)

    @Update
    suspend fun updateMember(member: Member)

    @Delete
    suspend fun deleteMember(member: Member)
    
    @Query("DELETE FROM members")
    suspend fun clearAllMembers()

    @Query("DELETE FROM meals WHERE memberId = :memberId")
    suspend fun deleteMealsByMemberId(memberId: String)

    @Query("DELETE FROM meals")
    suspend fun clearAllMeals()

    @Query("SELECT COUNT(*) FROM members")
    fun getActiveMembersCount(): Flow<Int>

    // Meals
    @Query("SELECT * FROM meals WHERE cycleId IS NULL OR cycleId = (SELECT id FROM cycles WHERE isClosed = 0 LIMIT 1)")
    fun getAllMeals(): Flow<List<Meal>>

    @Query("SELECT * FROM meals WHERE date = :date AND (cycleId IS NULL OR cycleId = (SELECT id FROM cycles WHERE isClosed = 0 LIMIT 1))")
    fun getMealsByDate(date: Long): Flow<List<Meal>>

    @Query("SELECT * FROM meals WHERE memberId = :memberId AND (cycleId IS NULL OR cycleId = (SELECT id FROM cycles WHERE isClosed = 0 LIMIT 1))")
    fun getMealsByMember(memberId: String): Flow<List<Meal>>

    @Query("SELECT * FROM meals WHERE memberId = :memberId AND date = :date LIMIT 1")
    suspend fun getMeal(memberId: String, date: Long): Meal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: Meal)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeals(meals: List<Meal>)

    @Query("SELECT COALESCE(SUM(breakfast + lunch + dinner + guestMeals), 0.0) FROM meals WHERE cycleId IS NULL OR cycleId = (SELECT id FROM cycles WHERE isClosed = 0 LIMIT 1)")
    fun getTotalMealsInCurrentCycle(): Flow<Double>

    @Update
    suspend fun updateMeal(meal: Meal)

    @Query("UPDATE meals SET settled = 1, cycleId = :cycleId WHERE cycleId IS NULL OR cycleId = :cycleId")
    suspend fun markMealsAsSettledForCycle(cycleId: String)

    // Expenses
    @Query("SELECT * FROM expenses WHERE cycleId IS NULL OR cycleId = (SELECT id FROM cycles WHERE isClosed = 0 LIMIT 1)")
    fun getAllExpenses(): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense)

    @Update
    suspend fun updateExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense) 

    @Query("DELETE FROM expenses")
    suspend fun clearAllExpenses()

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM expenses WHERE cycleId IS NULL OR cycleId = (SELECT id FROM cycles WHERE isClosed = 0 LIMIT 1)")
    fun getTotalExpensesInCurrentCycle(): Flow<Double>

    @Query("UPDATE expenses SET settled = 1, cycleId = :cycleId WHERE cycleId IS NULL OR cycleId = :cycleId")
    suspend fun markExpensesAsSettledForCycle(cycleId: String)

    // Payments
    @Query("SELECT * FROM payments WHERE cycleId IS NULL OR cycleId = (SELECT id FROM cycles WHERE isClosed = 0 LIMIT 1)")
    fun getAllPayments(): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE memberId = :memberId AND (cycleId IS NULL OR cycleId = (SELECT id FROM cycles WHERE isClosed = 0 LIMIT 1))")
    fun getPaymentsByMember(memberId: String): Flow<List<Payment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment)

    @Update
    suspend fun updatePayment(payment: Payment)

    @Delete
    suspend fun deletePayment(payment: Payment) 

    @Query("DELETE FROM payments")
    suspend fun clearAllPayments()

    @Query("SELECT SUM(amount) FROM payments WHERE memberId = :memberId AND (cycleId IS NULL OR cycleId = (SELECT id FROM cycles WHERE isClosed = 0 LIMIT 1))")
    fun getTotalPaymentsByMember(memberId: String): Flow<Double?>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM payments WHERE cycleId IS NULL OR cycleId = (SELECT id FROM cycles WHERE isClosed = 0 LIMIT 1)")
    fun getTotalPaymentsInCurrentCycle(): Flow<Double>

    @Query("UPDATE payments SET settled = 1, cycleId = :cycleId WHERE cycleId IS NULL OR cycleId = :cycleId")
    suspend fun markPaymentsAsSettledForCycle(cycleId: String)

    // Shop Due
    @Query("SELECT * FROM shop_due WHERE settled = 0")
    fun getAllShopDue(): Flow<List<ShopDue>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShopDue(shopDue: ShopDue)

    @Update
    suspend fun updateShopDue(shopDue: ShopDue)

    @Delete
    suspend fun deleteShopDue(shopDue: ShopDue)

    @Query("DELETE FROM shop_due")
    suspend fun clearAllShopDue()

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM shop_due WHERE settled = 0")
    fun getTotalShopDueInCurrentCycle(): Flow<Double>

    @Query("UPDATE shop_due SET settled = 1 WHERE settled = 0")
    suspend fun markAllShopDueAsSettled()
    
    // Fried Fine
    @Query("SELECT * FROM fried_fine WHERE settled = 0")
    fun getAllFriedFine(): Flow<List<FriedFine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriedFine(friedFine: FriedFine)

    @Update
    suspend fun updateFriedFine(friedFine: FriedFine)

    @Delete
    suspend fun deleteFriedFine(friedFine: FriedFine)

    @Query("DELETE FROM fried_fine")
    suspend fun clearAllFriedFine()

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM fried_fine WHERE settled = 0")
    fun getTotalFriedFineInCurrentCycle(): Flow<Double>

    @Query("UPDATE fried_fine SET settled = 1 WHERE settled = 0")
    suspend fun markAllFriedFineAsSettled()
    
    // Cycle Management
    @Query("SELECT * FROM cycles ORDER BY cycleNumber DESC")
    fun getAllCycles(): Flow<List<Cycle>>
    
    @Query("SELECT * FROM cycles WHERE isClosed = 0 LIMIT 1")
    suspend fun getCurrentCycle(): Cycle?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCycle(cycle: Cycle)
    
    @Update
    suspend fun updateCycle(cycle: Cycle)
    
    @Query("SELECT * FROM cycles WHERE id = :cycleId LIMIT 1")
    suspend fun getCycleById(cycleId: String): Cycle?
    
    // Cycle-specific queries
    @Query("SELECT * FROM meals WHERE cycleId = :cycleId")
    fun getMealsByCycle(cycleId: String): Flow<List<Meal>>

    @Query("SELECT * FROM expenses WHERE cycleId = :cycleId")
    fun getExpensesByCycle(cycleId: String): Flow<List<Expense>>

    @Query("SELECT * FROM payments WHERE cycleId = :cycleId")
    fun getPaymentsByCycle(cycleId: String): Flow<List<Payment>>
}