package com.example.nutritiontracker_android.ui.edit

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutritiontracker_android.data.Food
import com.example.nutritiontracker_android.data.Meal
import com.example.nutritiontracker_android.data.network.DietApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EditViewModel(private val mealId: Int) : ViewModel() {

    private val _meal = MutableStateFlow<Meal?>(null)
    val meal: StateFlow<Meal?> = _meal

    private val _foods = MutableStateFlow<List<Food>>(emptyList())
    val foods: StateFlow<List<Food>> = _foods

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        loadMealAndFoods()
    }

    private fun loadMealAndFoods() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _meal.value = DietApi.retrofitService.getMeal(mealId)
                _foods.value = DietApi.retrofitService.getFoodsForMeal(mealId)
            } catch (e: Exception) {
                Log.e("EditViewModel", "Failed to fetch meal and foods, loading sample data.", e)
                _meal.value = getSampleMeal(mealId)
                _foods.value = getSampleFoods(mealId)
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
                    id = (_foods.value.maxOfOrNull { it.id } ?: 0) + 1,
                    name = name,
                    calories = calories,
                    mealId = mealId
                )
                val addedFood = DietApi.retrofitService.addFood(mealId, newFood)
                _foods.value = _foods.value + addedFood
                _errorMessage.value = null
            } catch (e: Exception) {
                Log.e("EditViewModel", "Failed to add food via API, adding locally.", e)
                // Add locally for testing
                val newFood = Food(
                    id = (_foods.value.maxOfOrNull { it.id } ?: 0) + 1,
                    name = name,
                    calories = calories,
                    mealId = mealId
                )
                _foods.value = _foods.value + newFood
                _errorMessage.value = null
            }
        }
    }

    fun deleteFood(foodId: Int) {
        viewModelScope.launch {
            try {
                DietApi.retrofitService.deleteFood(foodId)
                _foods.value = _foods.value.filter { it.id != foodId }
            } catch (e: Exception) {
                Log.e("EditViewModel", "Failed to delete food via API, deleting locally.", e)
                // Delete locally for testing
                _foods.value = _foods.value.filter { it.id != foodId }
            }
        }
    }

    fun getTotalCalories(): Int {
        return _foods.value.sumOf { it.calories }
    }

    private fun getSampleMeal(id: Int): Meal {
        return when (id) {
            1 -> Meal(1, "Breakfast", "breakfast")
            2 -> Meal(2, "Lunch", "lunch")
            3 -> Meal(3, "Dinner", "dinner")
            else -> Meal(id, "Unknown Meal", "unknown")
        }
    }

    private fun getSampleFoods(mealId: Int): List<Food> {
        return when (mealId) {
            1 -> listOf(
                Food(1, "Oatmeal", 150, mealId),
                Food(2, "Banana", 105, mealId),
                Food(3, "Coffee", 2, mealId)
            )
            2 -> listOf(
                Food(4, "Chicken Salad", 350, mealId),
                Food(5, "Apple", 95, mealId),
                Food(6, "Water", 0, mealId)
            )
            3 -> listOf(
                Food(7, "Grilled Salmon", 450, mealId),
                Food(8, "Broccoli", 55, mealId),
                Food(9, "Brown Rice", 215, mealId)
            )
            else -> emptyList()
        }
    }
}
