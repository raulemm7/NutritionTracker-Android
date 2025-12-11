package com.example.nutritiontracker_android

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.nutritiontracker_android.data.local.AppDatabase
import com.example.nutritiontracker_android.data.local.UserPreferencesManager
import com.example.nutritiontracker_android.data.repository.NutritionRepository
import com.example.nutritiontracker_android.data.network.RetrofitClient
import com.example.nutritiontracker_android.data.network.TokenManager
import com.example.nutritiontracker_android.navigation.AppNavigation
import com.example.nutritiontracker_android.ui.theme.NutritionTrackerAndroidTheme
import com.example.nutritiontracker_android.worker.WorkManagerScheduler

class MainActivity : ComponentActivity() {
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            android.util.Log.d("MainActivity", "Notification permission granted")
        } else {
            android.util.Log.w("MainActivity", "Notification permission denied")
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request notification permission for Android 13+
        requestNotificationPermission()
        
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
        
        // Schedule background workers
        WorkManagerScheduler.scheduleAllWorkers(applicationContext)
        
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
    
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    android.util.Log.d("MainActivity", "Notification permission already granted")
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }
}
