
package com.example.nutritiontracker_android.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.nutritiontracker_android.data.local.UserPreferencesManager
import com.example.nutritiontracker_android.data.repository.NutritionRepository
import com.example.nutritiontracker_android.data.network.TokenManager
import com.example.nutritiontracker_android.ui.login.LoginScreen
import com.example.nutritiontracker_android.ui.list.ListScreen
import com.example.nutritiontracker_android.ui.edit.EditScreen
import com.example.nutritiontracker_android.ui.sensor.OrientationStatusScreen

private fun getCurrentDate(): String {
    val formatter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
    return formatter.format(java.util.Date())
}

@Composable
fun AppNavigation(
    repository: NutritionRepository,
    userPreferences: UserPreferencesManager,
    tokenManager: TokenManager
) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                navController = navController,
                userPreferences = userPreferences,
                tokenManager = tokenManager
            )
        }
        composable("list") {
            ListScreen(
                navController = navController,
                repository = repository,
                userPreferences = userPreferences,
                tokenManager = tokenManager
            )
        }
        composable("edit/{itemId}/{date}") { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId")?.toIntOrNull() ?: 1
            val date = backStackEntry.arguments?.getString("date") ?: getCurrentDate()
            EditScreen(
                navController = navController,
                mealId = itemId,
                date = date,
                repository = repository,
                userPreferences = userPreferences,
                tokenManager = tokenManager
            )
        }
        composable("sensor") {
            OrientationStatusScreen()
        }
    }
}
