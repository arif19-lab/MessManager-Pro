package com.example.myfirstapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstapp.data.entity.Cycle
import com.example.myfirstapp.data.entity.Expense
import com.example.myfirstapp.data.entity.Meal
import com.example.myfirstapp.data.entity.Member
import com.example.myfirstapp.data.entity.Payment
import com.example.myfirstapp.data.entity.ShopDue
import com.example.myfirstapp.repository.MessRepository
import com.example.myfirstapp.firebase.Firebase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject

data class MemberReport(
    val member: Member,
    val meals: Double,
    val totalBill: Double,
    val paid: Double,
    val due: Double
)

data class GuestMealInfo(
    val memberName: String,
    val guestName: String,
    val mealAmount: Double
)

@HiltViewModel
class MessViewModel @Inject constructor(
    private val repository: MessRepository,
    private val firebase: Firebase
) : ViewModel() {

    init {
        setupFirebaseListeners()
        // Ensure current cycle exists
        viewModelScope.launch {
            repository.ensureCurrentCycleExists()
        }
    }
    
    private fun setupFirebaseListeners() {
        if (firebase.isUserAuthenticated()) {
            // Listen to Members changes
            firebase.listenToData(Firebase.COLLECTION_MEMBERS, Member::class.java) { members ->
                viewModelScope.launch {
                    members.forEach { repository.insertMember(it) }
                }
            }
            
            // Listen to Meals changes
            firebase.listenToData(Firebase.COLLECTION_MEALS, Meal::class.java) { meals ->
                viewModelScope.launch {
                    meals.forEach { repository.insertMeal(it) }
                }
            }
            
            // Listen to Expenses changes
            firebase.listenToData(Firebase.COLLECTION_EXPENSES, Expense::class.java) { expenses ->
                viewModelScope.launch {
                    expenses.forEach { repository.insertExpense(it) }
                }
            }
            
            // Listen to Payments changes
            firebase.listenToData(Firebase.COLLECTION_PAYMENTS, Payment::class.java) { payments ->
                viewModelScope.launch {
                    payments.forEach { repository.insertPayment(it) }
                }
            }
        }
    }

    // Caching: Current selected date for meals screen
    private val _selectedDate = MutableStateFlow(getTodayLocalMidnight())
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()

    // Optimization: Making StateFlows lazy where possible or SharingStarted.Lazily
    // Using SharingStarted.WhileSubscribed(5000) is good, but ensuring we don't do too much work initially
    
    val allMembers: StateFlow<List<Member>> = repository.allMembers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentDayMeals: StateFlow<List<Meal>> = _selectedDate.flatMapLatest { date ->
        repository.getMealsByDate(date)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Guest meals state - simple approach using MutableStateFlow
    private val _guestMeals = MutableStateFlow<List<GuestMealInfo>>(emptyList())
    val guestMeals: StateFlow<List<GuestMealInfo>> = _guestMeals.asStateFlow()
    
    init {
        // Load guest meals when date changes
        viewModelScope.launch {
            _selectedDate.collect { date ->
                loadGuestMealsForDate(date)
            }
        }
        
        // Also reload when meals data changes (for cloud sync)
        viewModelScope.launch {
            currentDayMeals.collect { meals ->
                loadGuestMealsFromMeals(meals)
            }
        }
    }
    
    private suspend fun loadGuestMealsFromMeals(meals: List<Meal>) {
        val members = repository.allMembers.first()
        val guestMealsList = meals.mapNotNull { meal ->
            if (meal.guestMeals > 0 && !meal.guestNote.isNullOrBlank()) {
                val memberName = members.find { it.id == meal.memberId }?.name
                memberName?.let {
                    GuestMealInfo(
                        memberName = it,
                        guestName = meal.guestNote,
                        mealAmount = meal.guestMeals
                    )
                }
            } else null
        }
        _guestMeals.value = guestMealsList
    }
    
    private suspend fun loadGuestMealsForDate(date: Long) {
        val meals = repository.getMealsByDate(date).first()
        val members = repository.allMembers.first()
        val guestMealsList = meals.mapNotNull { meal ->
            if (meal.guestMeals > 0 && !meal.guestNote.isNullOrBlank()) {
                val memberName = members.find { it.id == meal.memberId }?.name
                memberName?.let {
                    GuestMealInfo(
                        memberName = it,
                        guestName = meal.guestNote,
                        mealAmount = meal.guestMeals
                    )
                }
            } else null
        }
        _guestMeals.value = guestMealsList
    }
    
    init {
        // No manual guest meal loading needed - now derived from StateFlow
    }

    fun setSelectedDate(date: Long) {
        _selectedDate.value = date
    }
    
    fun addGuestMeal(guestMeal: GuestMealInfo) {
        _guestMeals.value = _guestMeals.value + guestMeal
    }
    
    fun removeGuestMeal(guestMeal: GuestMealInfo) {
        _guestMeals.value = _guestMeals.value.filter { it != guestMeal }
        // Remove from database
        viewModelScope.launch {
            val members = repository.allMembers.first()
            val member = members.find { it.name == guestMeal.memberName }
            member?.let {
                val meals = repository.getMealsByDate(_selectedDate.value).first()
                val meal = meals.find { it.memberId == member.id && it.guestNote == guestMeal.guestName }
                meal?.let { existingMeal ->
                    val updatedMeal = existingMeal.copy(
                        guestMeals = 0.0,
                        guestNote = null
                    )
                    repository.insertMeal(updatedMeal)
                }
            }
        }
    }
    
    fun updateGuestMeal(oldGuestMeal: GuestMealInfo, newGuestMeal: GuestMealInfo) {
        // Update UI state immediately
        _guestMeals.value = _guestMeals.value.filter { it != oldGuestMeal } + newGuestMeal
        
        // Update database
        viewModelScope.launch {
            val members = repository.allMembers.first()
            
            // Remove old guest meal
            val oldMember = members.find { it.name == oldGuestMeal.memberName }
            oldMember?.let {
                val meals = repository.getMealsByDate(_selectedDate.value).first()
                val oldMeal = meals.find { it.memberId == oldMember.id && it.guestNote == oldGuestMeal.guestName }
                oldMeal?.let { existingMeal ->
                    val updatedMeal = existingMeal.copy(
                        guestMeals = 0.0,
                        guestNote = null
                    )
                    repository.insertMeal(updatedMeal)
                }
            }
            
            // Add new guest meal
            val newMember = members.find { it.name == newGuestMeal.memberName }
            newMember?.let {
                val meals = repository.getMealsByDate(_selectedDate.value).first()
                val existingMeal = meals.find { it.memberId == newMember.id }
                val updatedMeal = if (existingMeal != null) {
                    existingMeal.copy(
                        guestMeals = newGuestMeal.mealAmount,
                        guestNote = newGuestMeal.guestName
                    )
                } else {
                    Meal(
                        id = java.util.UUID.randomUUID().toString(),
                        memberId = newMember.id,
                        date = _selectedDate.value,
                        breakfast = 0.0,
                        lunch = 0.0,
                        dinner = 0.0,
                        guestMeals = newGuestMeal.mealAmount,
                        guestNote = newGuestMeal.guestName
                    )
                }
                repository.insertMeal(updatedMeal)
            }
        }
    }
    
    fun clearAllGuestMeals() {
        _guestMeals.value = emptyList()
        // Clear from database
        viewModelScope.launch {
            val meals = repository.getMealsByDate(_selectedDate.value).first()
            meals.filter { it.guestMeals > 0 }.forEach { meal ->
                val updatedMeal = meal.copy(
                    guestMeals = 0.0,
                    guestNote = null
                )
                repository.insertMeal(updatedMeal)
            }
        }
    }

    val currentDayTotalMeals: StateFlow<Double> = currentDayMeals.map { meals ->
        meals.sumOf { it.breakfast + it.lunch + it.dinner + it.guestMeals }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    
    // Daily meal entries count with proper filtering
    val dailyMealEntriesCount: StateFlow<Int> = repository.getMealsByDate(getCurrentDateMidnight()).map { meals ->
        meals.filter { meal ->
            meal.breakfast > 0 || meal.lunch > 0 || meal.dinner > 0 // Only count actual meal entries
        }.distinctBy { it.memberId }.size // Unique members with actual meals
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    
    private fun getCurrentDateMidnight(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }


    val allMeals: StateFlow<List<Meal>> = repository.allMeals
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allExpenses: StateFlow<List<Expense>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allPayments: StateFlow<List<Payment>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allShopDue: StateFlow<List<ShopDue>> = repository.allShopDue
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dashboard StateFlows - These are relatively lightweight as they come from specific queries
    val totalMealsInCurrentCycle: StateFlow<Double> = repository.totalMealsInCurrentCycle
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpensesInCurrentCycle: StateFlow<Double> = repository.totalExpensesInCurrentCycle
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalPaymentsInCurrentCycle: StateFlow<Double> = repository.totalPaymentsInCurrentCycle
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalShopDueInCurrentCycle: StateFlow<Double> = repository.totalShopDueInCurrentCycle
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val activeMembersCount: StateFlow<Int> = repository.activeMembersCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    
    // Fixed: Meals specifically for the current actual day (not selected date)
    // Optimized: Use repository flow if possible, or keep simple map
    val mealsToday: StateFlow<Double> = repository.getMealsByDate(getTodayLocalMidnight()).map { meals ->
        meals.sumOf { it.breakfast + it.lunch + it.dinner + it.guestMeals }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Derived state for meal rate
    val mealRate: StateFlow<Double> = combine(
        totalExpensesInCurrentCycle, totalMealsInCurrentCycle
    ) { expenses, meals ->
        if (meals > 0) expenses / meals else 0.0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Summary calculations - Heavy operations
    // Optimization: Calculate these only when needed or use flow transformations carefully
    
    val totalExpensesAll = allExpenses.map { expenses -> 
        expenses.sumOf { it.amount } 
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val totalMealsAll = allMeals.map { meals -> 
        meals.sumOf { it.breakfast + it.lunch + it.dinner + it.guestMeals } 
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val totalPaymentsAll = allPayments.map { payments -> 
        payments.sumOf { it.amount } 
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val costPerMealAll = combine(totalExpensesAll, totalMealsAll) { expenses, meals ->
        if (meals > 0) expenses / meals else 0.0
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    // Optimized Member Reports Calculation
    // Crucial Fix: Use SharingStarted.Lazily to avoid calculation at startup if not observing immediately
    // Or keep WhileSubscribed(5000) but ensure computation is efficient
    val memberReports: StateFlow<List<MemberReport>> = combine(allMembers, allMeals, allExpenses, allPayments) { members, meals, expenses, payments ->
        if (members.isEmpty()) return@combine emptyList<MemberReport>()
        
        // Optimization: Lazy calculation on background thread
        withContext(Dispatchers.Default) {
            // 1. Calculate common values first
            val totalExp = expenses.sumOf { it.amount }
            val totalMls = meals.sumOf { it.breakfast + it.lunch + it.dinner + it.guestMeals }
            val cpm = if (totalMls > 0) totalExp / totalMls else 0.0
            
            // 2. Group meals and payments by memberId to avoid nested filtering in loop
            val mealsByMember = meals.groupBy { it.memberId }
            val paymentsByMember = payments.groupBy { it.memberId }
            
            members.map { member ->
                val memberMealsList = mealsByMember[member.id] ?: emptyList()
                val memberMeals = memberMealsList.sumOf { it.breakfast + it.lunch + it.dinner + it.guestMeals }
                
                val memberPaymentsList = paymentsByMember[member.id] ?: emptyList()
                val memberPayments = memberPaymentsList.sumOf { it.amount }
                
                val totalBill = memberMeals * cpm
                val due = totalBill - memberPayments
                
                MemberReport(member, memberMeals, totalBill, memberPayments, due)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val totalReceivables = memberReports.map { reports ->
        reports.filter { it.due < 0 }.sumOf { kotlin.math.abs(it.due) }
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val totalPayables = memberReports.map { reports ->
        reports.filter { it.due > 0 }.sumOf { it.due }
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)
    
    // Cycle Management
    val allCycles: StateFlow<List<Cycle>> = repository.getAllCycles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    private val _selectedCycleId = MutableStateFlow<String?>(null)
    val selectedCycleId: StateFlow<String?> = _selectedCycleId.asStateFlow()
    
    fun selectCycle(cycleId: String?) {
        _selectedCycleId.value = cycleId
    }
    
    // Selected Cycle Data
    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedCycleMeals: StateFlow<List<Meal>> = _selectedCycleId.flatMapLatest { cycleId ->
        if (cycleId != null) {
            repository.getMealsByCycle(cycleId)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedCycleExpenses: StateFlow<List<Expense>> = _selectedCycleId.flatMapLatest { cycleId ->
        if (cycleId != null) {
            repository.getExpensesByCycle(cycleId)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedCyclePayments: StateFlow<List<Payment>> = _selectedCycleId.flatMapLatest { cycleId ->
        if (cycleId != null) {
            repository.getPaymentsByCycle(cycleId)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    val selectedCycleTotalExpenses = selectedCycleExpenses.map { expenses -> 
        expenses.sumOf { it.amount } 
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val selectedCycleTotalMeals = selectedCycleMeals.map { meals -> 
        meals.sumOf { it.breakfast + it.lunch + it.dinner + it.guestMeals } 
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val selectedCycleTotalPayments = selectedCyclePayments.map { payments -> 
        payments.sumOf { it.amount } 
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val selectedCycleCostPerMeal = combine(selectedCycleTotalExpenses, selectedCycleTotalMeals) { expenses, meals ->
        if (meals > 0) expenses / meals else 0.0
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val selectedCycleMemberReports: StateFlow<List<MemberReport>> = combine(
        allMembers, selectedCycleMeals, selectedCycleExpenses, selectedCyclePayments
    ) { members, meals, expenses, payments ->
        if (members.isEmpty()) return@combine emptyList<MemberReport>()
        
        withContext(Dispatchers.Default) {
            val totalExp = expenses.sumOf { it.amount }
            val totalMls = meals.sumOf { it.breakfast + it.lunch + it.dinner + it.guestMeals }
            val cpm = if (totalMls > 0) totalExp / totalMls else 0.0
            
            val mealsByMember = meals.groupBy { it.memberId }
            val paymentsByMember = payments.groupBy { it.memberId }
            
            members.map { member ->
                val memberMealsList = mealsByMember[member.id] ?: emptyList()
                val memberMeals = memberMealsList.sumOf { it.breakfast + it.lunch + it.dinner + it.guestMeals }
                
                val memberPaymentsList = paymentsByMember[member.id] ?: emptyList()
                val memberPayments = memberPaymentsList.sumOf { it.amount }
                
                val totalBill = memberMeals * cpm
                val due = totalBill - memberPayments
                
                MemberReport(member, memberMeals, totalBill, memberPayments, due)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val selectedCycleTotalReceivables = selectedCycleMemberReports.map { reports ->
        reports.filter { it.due < 0 }.sumOf { kotlin.math.abs(it.due) }
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val selectedCycleTotalPayables = selectedCycleMemberReports.map { reports ->
        reports.filter { it.due > 0 }.sumOf { it.due }
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    fun addMember(member: Member) = viewModelScope.launch {
        repository.insertMember(member)
        // Sync to Firebase
        if (firebase.isUserAuthenticated()) {
            firebase.saveData(Firebase.COLLECTION_MEMBERS, member.id, member)
        }
    }

    fun updateMember(member: Member) = viewModelScope.launch {
        repository.updateMember(member)
    }

    fun deleteMember(member: Member) = viewModelScope.launch {
        repository.deleteMember(member)
    }

    fun addMeal(meal: Meal) = viewModelScope.launch {
        val currentCycle = repository.getCurrentCycle()
        val existingMeal = repository.getMealsByDate(meal.date).first().find { it.memberId == meal.memberId }
        val updatedMeal = if (existingMeal != null && meal.guestMeals == 0.0 && meal.guestNote == null) {
            meal.copy(
                id = existingMeal.id,
                guestMeals = existingMeal.guestMeals,
                guestNote = existingMeal.guestNote,
                cycleId = currentCycle?.id
            )
        } else {
            meal.copy(
                id = existingMeal?.id ?: meal.id,
                cycleId = currentCycle?.id
            )
        }
        repository.insertMeal(updatedMeal)
        if (firebase.isUserAuthenticated()) {
            firebase.saveData(Firebase.COLLECTION_MEALS, updatedMeal.id, updatedMeal)
        }
    }

    fun addMeals(meals: List<Meal>) = viewModelScope.launch {
        val currentCycle = repository.getCurrentCycle()
        val updatedMeals = meals.map { meal ->
            val existingMeal = repository.getMealsByDate(meal.date).first().find { it.memberId == meal.memberId }
            if (existingMeal != null) {
                meal.copy(
                    id = existingMeal.id,
                    guestMeals = existingMeal.guestMeals,
                    guestNote = existingMeal.guestNote,
                    cycleId = currentCycle?.id
                )
            } else {
                meal.copy(cycleId = currentCycle?.id)
            }
        }
        repository.insertMeals(updatedMeals)
    }

    fun addExpense(expense: Expense) = viewModelScope.launch {
        val currentCycle = repository.getCurrentCycle()
        val expenseWithCycle = expense.copy(cycleId = currentCycle?.id)
        repository.insertExpense(expenseWithCycle)
        if (firebase.isUserAuthenticated()) {
            firebase.saveData(Firebase.COLLECTION_EXPENSES, expenseWithCycle.id, expenseWithCycle)
        }
    }

    fun updateExpense(expense: Expense) = viewModelScope.launch {
        repository.insertExpense(expense) // Room's Insert(onConflict = REPLACE) handles update
    }

    fun deleteExpense(expense: Expense) = viewModelScope.launch {
        repository.deleteExpense(expense)
    }

    fun addPayment(payment: Payment) = viewModelScope.launch {
        val currentCycle = repository.getCurrentCycle()
        val paymentWithCycle = payment.copy(cycleId = currentCycle?.id)
        repository.insertPayment(paymentWithCycle)
    }
    
    fun updatePayment(payment: Payment) = viewModelScope.launch {
        repository.insertPayment(payment) // Replace strategy handles update
    }

    fun deletePayment(payment: Payment) = viewModelScope.launch {
        repository.deletePayment(payment)
    }

    

    private fun getTodayLocalMidnight(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    fun getMealsByMember(memberId: String): StateFlow<List<Meal>> = repository.getMealsByMember(memberId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getPaymentsByMember(memberId: String): StateFlow<List<Payment>> = repository.getPaymentsByMember(memberId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getTotalPaymentsByMember(memberId: String): StateFlow<Double?> = repository.getTotalPaymentsByMember(memberId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Shop Due methods
    fun addShopDue(shopDue: ShopDue) = viewModelScope.launch {
        repository.insertShopDue(shopDue)
    }
    
    fun updateShopDue(shopDue: ShopDue) = viewModelScope.launch {
        repository.updateShopDue(shopDue)
    }

    fun deleteShopDue(shopDue: ShopDue) = viewModelScope.launch {
        repository.deleteShopDue(shopDue)
    }

    fun closeCurrentCycle() = viewModelScope.launch {
        repository.closeCurrentCycle()
    }
}
