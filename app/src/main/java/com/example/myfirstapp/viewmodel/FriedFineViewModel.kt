package com.example.myfirstapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstapp.data.entity.FriedFine
import com.example.myfirstapp.repository.MessRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FriedFineViewModel @Inject constructor(
    private val repository: MessRepository
) : ViewModel() {

    val allFriedFine = repository.allFriedFine
    val totalFriedFine = repository.totalFriedFineInCurrentCycle

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _success = MutableStateFlow<String?>(null)
    val success: StateFlow<String?> = _success.asStateFlow()

    fun insertFriedFine(friedFine: FriedFine) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.insertFriedFine(friedFine)
                _success.value = "Fried fine added successfully"
            } catch (e: Exception) {
                _error.value = "Failed to add fried fine: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateFriedFine(friedFine: FriedFine) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.updateFriedFine(friedFine)
                _success.value = "Fried fine updated successfully"
            } catch (e: Exception) {
                _error.value = "Failed to update fried fine: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteFriedFine(friedFine: FriedFine) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.deleteFriedFine(friedFine)
                _success.value = "Fried fine deleted successfully"
            } catch (e: Exception) {
                _error.value = "Failed to delete fried fine: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearMessages() {
        _error.value = null
        _success.value = null
    }
}