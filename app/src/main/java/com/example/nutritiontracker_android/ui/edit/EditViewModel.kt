package com.example.nutritiontracker_android.ui.edit

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutritiontracker_android.data.Food
import com.example.nutritiontracker_android.data.Meal
import com.example.nutritiontracker_android.data.local.LocalDatabase
import com.example.nutritiontracker_android.data.network.DietApi
import com.example.nutritiontracker_android.data.network.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EditViewModel(
    private val mealId: Int,
    private val date: String,
    private val localDatabase: LocalDatabase,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _meal = MutableStateFlow<Meal?>(null)
    val meal: StateFlow<Meal?> = _meal

    private val _foods = MutableStateFlow<List<Food>>(emptyList())
    val foods: StateFlow<List<Food>> = _foods

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val username: String
        get() = tokenManager.getUsername() ?: "user"

    init {
        Log.d("EditViewModel", "Initializing EditViewModel with mealId: $mealId, date: $date, username: $username")
        loadMealAndFoods()
    }

    private fun loadMealAndFoods() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Try API first
                _meal.value = DietApi.retrofitService.getMeal(mealId)
                _foods.value = DietApi.retrofitService.getFoodsForMeal(mealId)
                Log.d("EditViewModel", "Loaded data from API for user: $username, date: $date")
            } catch (e: Exception) {
                // Fallback to local database with user-specific data
                Log.d("EditViewModel", "Loading data from local database for user: $username, date: $date, mealId: $mealId")
                _meal.value = localDatabase.getMeal(username, date, mealId)
                val foods = localDatabase.getFoodsForMeal(username, date, mealId)
                Log.d("EditViewModel", "Loaded ${foods.size} foods from database")
                _foods.value = foods
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addFood(name: String, calories: Int) {
        if (name.isBlank()) {
            _errorMessage.value = "Food name cannot be empty"
            return
        }
        if (calories <= 0) {
            _errorMessage.value = "Calories must be greater than 0"
            return
        }

        viewModelScope.launch {
            try {
                val newFood = Food(
                    id = 0, // Will be assigned by database
                    name = name,
                    calories = calories,
                    mealId = mealId
                )
                
                // Try API first
                try {
                    val addedFood = DietApi.retrofitService.addFood(mealId, newFood)
                    _foods.value += addedFood
                    Log.d("EditViewModel", "Added food via API for user: $username")
                } catch (e: Exception) {
                    // Use local database with user-specific storage
                    Log.d("EditViewModel", "Adding food to local database for user: $username, date: $date")
                    val addedFood = localDatabase.addFood(username, date, newFood)
                    _foods.value += addedFood
                }
                
                _errorMessage.value = null
            } catch (e: Exception) {
                Log.e("EditViewModel", "Failed to add food", e)
                _errorMessage.value = "Failed to add food"
            }
        }
    }

    fun deleteFood(foodId: Int) {
        viewModelScope.launch {
            try {
                // Try API first
                try {
                    DietApi.retrofitService.deleteFood(foodId)
                    _foods.value = _foods.value.filter { it.id != foodId }
                    Log.d("EditViewModel", "Deleted food via API for user: $username")
                } catch (e: Exception) {
                    // Use local database with user-specific storage
                    Log.d("EditViewModel", "Deleting food from local database for user: $username, date: $date")
                    localDatabase.deleteFood(username, date, foodId)
                    _foods.value = _foods.value.filter { it.id != foodId }
                }
            } catch (e: Exception) {
                Log.e("EditViewModel", "Failed to delete food", e)
            }
        }
    }

    fun getTotalCalories(): Int {
        return _foods.value.sumOf { it.calories }
    }
}
