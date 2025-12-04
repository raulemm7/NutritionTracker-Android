package com.example.nutritiontracker_android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.nutritiontracker_android.data.local.LocalDatabase
import com.example.nutritiontracker_android.data.network.RetrofitClient
import com.example.nutritiontracker_android.data.network.TokenManager
import com.example.nutritiontracker_android.navigation.AppNavigation
import com.example.nutritiontracker_android.ui.theme.NutritionTrackerAndroidTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize TokenManager, LocalDatabase, and RetrofitClient
        val tokenManager = TokenManager(applicationContext)
        val localDatabase = LocalDatabase(applicationContext)
        RetrofitClient.initialize(tokenManager)
        
        enableEdgeToEdge()
        setContent {
            NutritionTrackerAndroidTheme {
                AppNavigation(
                    tokenManager = tokenManager,
                    localDatabase = localDatabase
                )
            }
        }
    }
}
