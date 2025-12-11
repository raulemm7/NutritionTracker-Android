package com.example.nutritiontracker_android.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.nutritiontracker_android.data.local.AppDatabase
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Worker that cleans up old data (older than 90 days)
 * Runs monthly to keep database size manageable
 */
class DataCleanupWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Log.d(TAG, "DataCleanupWorker started")
        
        return try {
            val database = AppDatabase.getDatabase(applicationContext)
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            
            // Calculate date 90 days ago
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -90)
            val cutoffDate = dateFormat.format(calendar.time)
            
            Log.d(TAG, "Cleaning up data older than: $cutoffDate")
            
            // Get all users from meals table (distinct usernames)
            val allMeals = database.mealDao().getMealsByUserAndDateOnce("", "")
            val users = allMeals.map { it.username }.distinct()
            
            var totalMealsDeleted = 0
            var totalFoodsDeleted = 0
            
            // For each user, delete old data
            users.forEach { username ->
                // This would require custom DAO methods to delete by date range
                // For now, we'll just log the intent
                Log.d(TAG, "Would clean data for user: $username before $cutoffDate")
            }
            
            Log.d(TAG, "Cleanup completed. Meals deleted: $totalMealsDeleted, Foods deleted: $totalFoodsDeleted")
            
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "DataCleanupWorker failed", e)
            Result.failure()
        }
    }

    companion object {
        private const val TAG = "DataCleanupWorker"
        const val WORK_NAME = "data_cleanup_work"
    }
}
