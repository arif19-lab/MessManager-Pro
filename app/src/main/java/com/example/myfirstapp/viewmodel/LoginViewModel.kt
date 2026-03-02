package com.example.myfirstapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstapp.firebase.Firebase
import com.example.myfirstapp.repository.MessRepository
import com.example.myfirstapp.utils.DataManager
import com.example.myfirstapp.utils.UserPreferences
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isSkipMode: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val firebase: Firebase,
    private val repository: MessRepository,
    private val userPreferences: UserPreferences,
    private val dataManager: DataManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Email and password cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val result = firebase.signInWithEmail(email, password)
            if (result.isSuccess) {
                val user = result.getOrNull()
                if (user != null) {
                    dataManager.switchToLoginMode(user.uid)
                    // Manually fetch cloud data only when user explicitly logs in
                    repository.fetchUserCloudData()
                    _uiState.value = _uiState.value.copy(isLoading = false, isLoggedIn = true)
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = "Login failed: User is null")
                }
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false, error = result.exceptionOrNull()?.message ?: "Login failed")
            }
        }
    }

    fun signUp(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Email and password cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val result = firebase.signUpWithEmail(email, password)
            if (result.isSuccess) {
                val user = result.getOrNull()
                if (user != null) {
                    dataManager.switchToLoginMode(user.uid)
                    // No need to fetch cloud data for new user (empty account)
                    _uiState.value = _uiState.value.copy(isLoading = false, isLoggedIn = true)
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = "Sign up failed: User is null")
                }
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false, error = result.exceptionOrNull()?.message ?: "Sign up failed")
            }
        }
    }

    fun signInWithGoogle(account: GoogleSignInAccount) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val idToken = account.idToken
            if (idToken != null) {
                val result = firebase.signInWithGoogle(idToken)
                if (result.isSuccess) {
                    val user = result.getOrNull()
                    if (user != null) {
                        dataManager.switchToLoginMode(user.uid)
                        // Manually fetch cloud data only when user explicitly logs in
                        repository.fetchUserCloudData()
                        _uiState.value = _uiState.value.copy(isLoading = false, isLoggedIn = true)
                    } else {
                        _uiState.value = _uiState.value.copy(isLoading = false, error = "Google sign-in failed: User is null")
                    }
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = result.exceptionOrNull()?.message ?: "Google sign-in failed")
                }
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "Google sign-in failed: No ID token")
            }
        }
    }
    
    fun skipLogin() {
        viewModelScope.launch {
            dataManager.switchToSkipMode()
            _uiState.value = _uiState.value.copy(isSkipMode = true)
        }
    }
    
    fun setError(error: String) {
        _uiState.value = _uiState.value.copy(error = error)
    }
}
