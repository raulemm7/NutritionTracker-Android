package com.example.nutritiontracker_android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.nutritiontracker_android.data.local.AppDatabase
import com.example.nutritiontracker_android.data.local.UserPreferencesManager
import com.example.nutritiontracker_android.data.repository.NutritionRepository
import com.example.nutritiontracker_android.data.network.RetrofitClient
import com.example.nutritiontracker_android.data.network.TokenManager
import com.example.nutritiontracker_android.navigation.AppNavigation
import com.example.nutritiontracker_android.ui.theme.NutritionTrackerAndroidTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Room Database
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = NutritionRepository(
            mealDao = database.mealDao(),
            foodDao = database.foodDao()
        )
        
        // Initialize DataStore
        val userPreferences = UserPreferencesManager(applicationContext)
        
        // Keep old TokenManager for backward compatibility with RetrofitClient
        val tokenManager = TokenManager(applicationContext)
        RetrofitClient.initialize(tokenManager)
        
        enableEdgeToEdge()
        setContent {
            NutritionTrackerAndroidTheme {
                AppNavigation(
                    repository = repository,
                    userPreferences = userPreferences,
                    tokenManager = tokenManager
                )
            }
        }
    }
}
