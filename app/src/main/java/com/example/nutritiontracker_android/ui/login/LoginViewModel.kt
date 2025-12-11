package com.example.nutritiontracker_android.ui.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutritiontracker_android.data.local.UserPreferencesManager
import com.example.nutritiontracker_android.data.network.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class LoginResult {
    object Success : LoginResult()
    data class Error(val message: String) : LoginResult()
    object Loading : LoginResult()
    object Idle : LoginResult()
}

class LoginViewModel(
    private val userPreferences: UserPreferencesManager,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _loginResult = MutableStateFlow<LoginResult>(LoginResult.Idle)
    val loginResult: StateFlow<LoginResult> = _loginResult

    private val validCredentials = mapOf(
        "admin" to "admin",
        "user" to "pass123",
        "test" to "test"
    )

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginResult.value = LoginResult.Loading
            
            // Validate empty fields
            if (username.isBlank() || password.isBlank()) {
                _loginResult.value = LoginResult.Error("Username and password cannot be empty")
                return@launch
            }
            
            // Simulate a short network delay
            kotlinx.coroutines.delay(500)
            
            // Check against hardcoded credentials
            if (validCredentials[username] == password) {
                Log.d("LoginViewModel", "Login successful for user: $username")
                
                // Generate and save a mock JWT token
                val mockToken = "jwt_token_${username}_${System.currentTimeMillis()}"
                
                // Save to both DataStore and old TokenManager
                userPreferences.saveToken(mockToken)
                userPreferences.saveUsername(username)
                tokenManager.saveToken(mockToken)
                tokenManager.saveUsername(username)
                
                _loginResult.value = LoginResult.Success
            } else {
                _loginResult.value = LoginResult.Error("Invalid username or password")
            }
        }
    }
}
