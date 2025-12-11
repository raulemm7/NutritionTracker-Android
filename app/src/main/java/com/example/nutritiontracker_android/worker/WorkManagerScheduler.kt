package com.example.nutritiontracker_android.worker

import android.content.Context
import android.util.Log
import androidx.work.*
import java.util.concurrent.TimeUnit

/**
 * Manager for scheduling and managing WorkManager tasks
 */
object WorkManagerScheduler {
    
    private const val TAG = "WorkManagerScheduler"
    
    /**
     * Schedule all background workers
     */
    fun scheduleAllWorkers(context: Context) {
        scheduleDataSync(context)
        scheduleDailyReminders(context)
        scheduleDataCleanup(context)
        Log.d(TAG, "All workers scheduled successfully")
    }
    
    /**
     * Schedule periodic data sync every 15 minutes
     * Only runs when network is available and device is charging
     */
    fun scheduleDataSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresCharging(true)
            .build()
        
        val syncRequest = PeriodicWorkRequestBuilder<DataSyncWorker>(
            repeatInterval = 15,
            repeatIntervalTimeUnit = TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DataSyncWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
        
        Log.d(TAG, "Scheduled periodic data sync (every 15 min)")
    }
    
    /**
     * Schedule daily meal reminders at specific times
     * - Breakfast: 8:00 AM
     * - Lunch: 12:00 PM
     * - Dinner: 6:00 PM
     */
    fun scheduleDailyReminders(context: Context) {
        val reminders = listOf(
            "breakfast" to 8,  // 8 AM
            "lunch" to 12,     // 12 PM
            "dinner" to 18     // 6 PM
        )
        
        reminders.forEach { (mealType, hour) ->
            scheduleReminderAtTime(context, mealType, hour)
        }
        
        Log.d(TAG, "Scheduled ${reminders.size} daily reminders")
    }
    
    private fun scheduleReminderAtTime(context: Context, mealType: String, hour: Int) {
        val currentDate = java.util.Calendar.getInstance()
        val dueDate = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, hour)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            
            // If time has passed today, schedule for tomorrow
            if (before(currentDate)) {
                add(java.util.Calendar.DAY_OF_MONTH, 1)
            }
        }
        
        val timeDiff = dueDate.timeInMillis - currentDate.timeInMillis
        
        val data = Data.Builder()
            .putString(DailyReminderWorker.KEY_MEAL_TYPE, mealType)
            .build()
        
        val reminderRequest = OneTimeWorkRequestBuilder<DailyReminderWorker>()
            .setInitialDelay(timeDiff, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()
        
        WorkManager.getInstance(context).enqueueUniqueWork(
            "${DailyReminderWorker.WORK_NAME_PREFIX}$mealType",
            ExistingWorkPolicy.REPLACE,
            reminderRequest
        )
        
        Log.d(TAG, "Scheduled $mealType reminder at ${hour}:00")
    }
    
    /**
     * Schedule monthly data cleanup
     * Removes data older than 90 days
     */
    fun scheduleDataCleanup(context: Context) {
        val cleanupRequest = PeriodicWorkRequestBuilder<DataCleanupWorker>(
            repeatInterval = 30,
            repeatIntervalTimeUnit = TimeUnit.DAYS
        )
            .setInitialDelay(1, TimeUnit.DAYS)
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DataCleanupWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            cleanupRequest
        )
        
        Log.d(TAG, "Scheduled monthly data cleanup")
    }
    
    /**
     * Cancel all scheduled workers
     */
    fun cancelAllWorkers(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(DataSyncWorker.WORK_NAME)
        WorkManager.getInstance(context).cancelUniqueWork(DataCleanupWorker.WORK_NAME)
        
        // Cancel all reminder workers
        listOf("breakfast", "lunch", "dinner").forEach { mealType ->
            WorkManager.getInstance(context).cancelUniqueWork(
                "${DailyReminderWorker.WORK_NAME_PREFIX}$mealType"
            )
        }
        
        Log.d(TAG, "All workers cancelled")
    }
    
    /**
     * Trigger immediate one-time sync
     */
    fun triggerImmediateSync(context: Context) {
        val syncRequest = OneTimeWorkRequestBuilder<DataSyncWorker>()
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .build()
        
        WorkManager.getInstance(context).enqueue(syncRequest)
        Log.d(TAG, "Triggered immediate sync")
    }
    
    /**
     * Get work info for monitoring
     */
    fun getWorkInfo(context: Context, workName: String) =
        WorkManager.getInstance(context).getWorkInfosForUniqueWork(workName)
}
