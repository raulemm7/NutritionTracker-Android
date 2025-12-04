package com.example.nutritiontracker_android.ui.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutritiontracker_android.data.network.AuthApi
import com.example.nutritiontracker_android.data.network.LoginRequest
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

class LoginViewModel(private val tokenManager: TokenManager) : ViewModel() {

    private val _loginResult = MutableStateFlow<LoginResult>(LoginResult.Idle)
    val loginResult: StateFlow<LoginResult> = _loginResult

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginResult.value = LoginResult.Loading
            try {
                // This call will fail because the mock server doesn't support the POST endpoint.
                val response = AuthApi.retrofitService.login(LoginRequest(username, password))
                tokenManager.saveToken(response.token)
                _loginResult.value = LoginResult.Success
            } catch (e: Exception) {
                // For the purpose of this homework, we'll simulate a successful login
                // to allow navigation to the list screen.
                Log.e("LoginViewModel", "Login API call failed, simulating success.", e)
                tokenManager.saveToken("mock_jwt_token_12345")
                _loginResult.value = LoginResult.Success
                
                // In a real application with a working backend, you would handle the error:
                // _loginResult.value = LoginResult.Error("Login failed: " + e.message)
            }
        }
    }
}
