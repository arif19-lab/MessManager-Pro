package com.example.myfirstapp.repository

import android.content.SharedPreferences
import com.example.myfirstapp.data.model.DashboardCard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DashboardPreferencesRepository(private val sharedPreferences: SharedPreferences) {
    private val _selectedCards = MutableStateFlow<List<DashboardCard>>(emptyList())
    val selectedCards: Flow<List<DashboardCard>> = _selectedCards.asStateFlow()

    // Removed init block to avoid blocking main thread on instantiation
    
    suspend fun loadCards() {
        val defaultCards = listOf(
            DashboardCard("meal_rate", "Meal Rate", true),
            DashboardCard("active_members", "Active Members", true),
            DashboardCard("meals_today", "Meals Today", true),
            DashboardCard("total_meals_month", "Total Meals (Month)", true),
            DashboardCard("total_expenses_month", "Total Expenses (Month)", true),
            DashboardCard("total_payments_month", "Total Payments (Month)", true),
            DashboardCard("meal_balance", "Meal Balance", true),
            DashboardCard("shop_due", "Shop Due", true),
            DashboardCard("fried_fine_total", "Fried+Fine (Total)", true)
        )
        
        // Load saved preferences
        val savedCards = defaultCards.map { card ->
            val isSelected = sharedPreferences.getBoolean("dashboard_card_${card.id}", card.isSelected)
            card.copy(isSelected = isSelected)
        }
        
        _selectedCards.value = savedCards
    }

    fun updateCardSelection(cardId: String, isSelected: Boolean) {
        val currentCards = _selectedCards.value.toMutableList()
        val index = currentCards.indexOfFirst { it.id == cardId }
        
        if (index != -1) {
            currentCards[index] = currentCards[index].copy(isSelected = isSelected)
            _selectedCards.value = currentCards
            
            // Save to SharedPreferences
            sharedPreferences.edit()
                .putBoolean("dashboard_card_$cardId", isSelected)
                .apply() // Use apply() instead of commit() for async save
        }
    }

    fun getSelectedCards(): List<DashboardCard> {
        return _selectedCards.value.filter { it.isSelected }
    }
    
    suspend fun reloadFromPreferences() {
        loadCards()
    }
}
