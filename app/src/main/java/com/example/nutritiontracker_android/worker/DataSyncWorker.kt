package com.example.nutritiontracker_android.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.nutritiontracker_android.data.local.AppDatabase
import com.example.nutritiontracker_android.data.local.UserPreferencesManager
import com.example.nutritiontracker_android.data.network.DietApi
import com.example.nutritiontracker_android.data.repository.NutritionRepository
import kotlinx.coroutines.flow.first

/**
 * Worker that periodically syncs local data with the server
 * Runs every 15 minutes when constraints are met
 */
class DataSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Log.d(TAG, "DataSyncWorker started")
        
        return try {
            // Initialize repository
            val database = AppDatabase.getDatabase(applicationContext)
            val repository = NutritionRepository(
                mealDao = database.mealDao(),
                foodDao = database.foodDao()
            )
            
            // Get current user
            val userPreferences = UserPreferencesManager(applicationContext)
            val username = userPreferences.username.first()
            
            if (username.isNullOrBlank()) {
                Log.d(TAG, "No user logged in, skipping sync")
                return Result.success()
            }
            
            Log.d(TAG, "Syncing data for user: $username")
            
            // Get today's date
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                .format(java.util.Date())
            
            // Try to fetch fresh data from API
            try {
                val apiMeals = DietApi.retrofitService.getMeals()
                Log.d(TAG, "Fetched ${apiMeals.size} meals from API")
                
                // Store in Room database
                apiMeals.forEach { meal ->
                    repository.insertMeal(meal, username, today)
                }
                
                Log.d(TAG, "Successfully synced ${apiMeals.size} meals")
            } catch (e: Exception) {
                Log.w(TAG, "API sync failed (expected for mock server): ${e.message}")
                // This is expected since we don't have a real API
            }
            
            // Report successful sync
            val localMeals = repository.getMealsOnce(username, today)
            Log.d(TAG, "DataSyncWorker completed successfully. Local meals: ${localMeals.size}")
            
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "DataSyncWorker failed", e)
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }

    companion object {
        private const val TAG = "DataSyncWorker"
        const val WORK_NAME = "data_sync_work"
    }
}
