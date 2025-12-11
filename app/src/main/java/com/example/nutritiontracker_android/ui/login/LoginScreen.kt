package com.example.nutritiontracker_android.ui.login

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.nutritiontracker_android.data.network.TokenManager

@Composable
fun LoginScreen(
    navController: NavController,
    userPreferences: com.example.nutritiontracker_android.data.local.UserPreferencesManager,
    tokenManager: TokenManager,
    loginViewModel: LoginViewModel = viewModel { LoginViewModel(userPreferences, tokenManager) }
) {
    val username = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val loginResult by loginViewModel.loginResult.collectAsState()

    LaunchedEffect(loginResult) {
        if (loginResult is LoginResult.Success) {
            navController.navigate("list") {
                // Prevent the user from going back to the login screen
                popUpTo("login") { inclusive = true }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = username.value,
            onValueChange = { username.value = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth(),
            isError = loginResult is LoginResult.Error
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = password.value,
            onValueChange = { password.value = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            isError = loginResult is LoginResult.Error
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        if (loginResult is LoginResult.Error) {
            Text(
                text = (loginResult as LoginResult.Error).message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Button(
            onClick = { loginViewModel.login(username.value, password.value) },
            modifier = Modifier.fillMaxWidth(),
            enabled = loginResult !is LoginResult.Loading
        ) {
            if (loginResult is LoginResult.Loading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                Text("Login")
            }
        }
    }
}
