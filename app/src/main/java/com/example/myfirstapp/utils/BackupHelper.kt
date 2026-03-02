package com.example.myfirstapp.utils

import android.content.Context
import android.net.Uri
import android.widget.Toast
import com.example.myfirstapp.data.AppDatabase
import com.example.myfirstapp.data.entity.Expense
import com.example.myfirstapp.data.entity.FriedFine
import com.example.myfirstapp.data.entity.Meal
import com.example.myfirstapp.data.entity.Member
import com.example.myfirstapp.data.entity.Payment
import com.example.myfirstapp.data.entity.ShopDue
import com.example.myfirstapp.repository.MessRepository
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

data class BackupData(
    val members: List<Member>?,
    val meals: List<Meal>?,
    val expenses: List<Expense>?,
    val payments: List<Payment>?,
    val shopDue: List<ShopDue>?,
    val friedFine: List<FriedFine>? = null  // Optional for backward compatibility
)

class BackupHelper(
    private val context: Context, 
    private val database: AppDatabase,
    private val messRepository: MessRepository? = null
) {
    private val gson = Gson()

    fun clearAllData() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (messRepository != null) {
                    // Use repository for proper clearing
                    messRepository.clearActiveSession()
                } else {
                    // Fallback to direct database clearing
                    database.messDao().clearAllMembers()
                    database.messDao().clearAllMeals()
                    database.messDao().clearAllExpenses()
                    database.messDao().clearAllPayments()
                    database.messDao().clearAllShopDue()
                    database.messDao().clearAllFriedFine()
                }
                
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "All data cleared successfully!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Failed to clear data: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun exportData(uri: Uri) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val members = database.messDao().getAllMembers().first()
                val meals = database.messDao().getAllMeals().first()
                val expenses = database.messDao().getAllExpenses().first()
                val payments = database.messDao().getAllPayments().first()
                val shopDue = database.messDao().getAllShopDue().first()
                val friedFine = database.messDao().getAllFriedFine().first()

                val backupData = BackupData(members, meals, expenses, payments, shopDue, friedFine)
                val jsonString = gson.toJson(backupData)

                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "wt")?.use { outputStream ->
                        outputStream.write(jsonString.toByteArray())
                    }
                }
                
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Backup Successful!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Export Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun importData(uri: Uri, onComplete: (() -> Unit)? = null) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val jsonString = StringBuilder()
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    BufferedReader(InputStreamReader(inputStream)).use { reader ->
                        var line: String? = reader.readLine()
                        while (line != null) {
                            jsonString.append(line)
                            line = reader.readLine()
                        }
                    }
                }

                val backupData = gson.fromJson(jsonString.toString(), BackupData::class.java)
                
                // Null safety check for all data
                if (backupData == null) {
                    throw Exception("Backup data is corrupted or invalid")
                }

                // Handle backward compatibility for old backup files without FriedFine
                val friedFineData = backupData.friedFine ?: emptyList()
                val membersData = backupData.members ?: emptyList()
                val mealsData = backupData.meals ?: emptyList()
                val expensesData = backupData.expenses ?: emptyList()
                val paymentsData = backupData.payments ?: emptyList()
                val shopDueData = backupData.shopDue ?: emptyList()

                // Clear all existing data before importing to ensure a clean restore
                if (messRepository != null) {
                    messRepository.clearActiveSession()
                } else {
                    database.messDao().clearAllMembers()
                    database.messDao().clearAllMeals()
                    database.messDao().clearAllExpenses()
                    database.messDao().clearAllPayments()
                    database.messDao().clearAllShopDue()
                    database.messDao().clearAllFriedFine()
                }

                // Insert the backup data using repository for proper sync
                if (messRepository != null) {
                    android.util.Log.d("BackupHelper", "Starting restore with MessRepository...")
                    // Insert without delays for instant restore with null checks
                    membersData.forEach { member ->
                        messRepository.insertMember(member)
                    }
                    
                    mealsData.forEach { meal ->
                        messRepository.insertMeal(meal)
                    }
                    
                    expensesData.forEach { expense ->
                        messRepository.insertExpense(expense)
                    }
                    
                    paymentsData.forEach { payment ->
                        messRepository.insertPayment(payment)
                    }
                    
                    shopDueData.forEach { shopDue ->
                        messRepository.insertShopDue(shopDue)
                    }
                    
                    friedFineData.forEach { friedFine ->
                        val friedFineWithUserId = friedFine.copy(userId = messRepository.getUserId() ?: "local")
                        messRepository.insertFriedFine(friedFineWithUserId)
                    }
                    
                    android.util.Log.d("BackupHelper", "All data inserted via MessRepository")
                } else {
                    android.util.Log.d("BackupHelper", "Using direct database insertion")
                    membersData.forEach { database.messDao().insertMember(it) }
                    mealsData.forEach { database.messDao().insertMeal(it) }
                    expensesData.forEach { database.messDao().insertExpense(it) }
                    paymentsData.forEach { database.messDao().insertPayment(it) }
                    shopDueData.forEach { database.messDao().insertShopDue(it) }
                    friedFineData.forEach { database.messDao().insertFriedFine(it) }
                }

                withContext(Dispatchers.Main) {
                    val memberCount = membersData.size
                    val mealCount = mealsData.size
                    val expenseCount = expensesData.size
                    val paymentCount = paymentsData.size
                    val shopDueCount = shopDueData.size
                    val friedFineCount = friedFineData.size
                    
                    Toast.makeText(context, "Restore Successful! $memberCount members, $mealCount meals, $expenseCount expenses, $paymentCount payments, $shopDueCount shop due, $friedFineCount fried fines restored.", Toast.LENGTH_LONG).show()
                    onComplete?.invoke()
                    
                    // Instant app restart
                    val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                    intent?.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    intent?.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                    if (context is android.app.Activity) {
                        context.finish()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Import Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}