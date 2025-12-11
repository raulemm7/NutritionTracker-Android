package com.example.nutritiontracker_android.ui.list

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutritiontracker_android.data.Meal
import com.example.nutritiontracker_android.data.local.UserPreferencesManager
import com.example.nutritiontracker_android.data.repository.NutritionRepository
import com.example.nutritiontracker_android.data.network.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class ListViewModel(
    private val repository: NutritionRepository,
    private val userPreferences: UserPreferencesManager,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _meals = MutableStateFlow<List<Meal>>(emptyList())
    val meals: StateFlow<List<Meal>> = _meals
    
    private val _selectedDate = MutableStateFlow(getCurrentDate())
    val selectedDate: StateFlow<String> = _selectedDate

    init {
        fetchMeals()
    }
    
    private fun getCurrentDate(): String {
        val formatter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        return formatter.format(java.util.Date())
    }
    
    fun changeDate(daysOffset: Int) {
        viewModelScope.launch {
            val calendar = java.util.Calendar.getInstance()
            val formatter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            calendar.time = formatter.parse(_selectedDate.value) ?: java.util.Date()
            calendar.add(java.util.Calendar.DAY_OF_MONTH, daysOffset)
            _selectedDate.value = formatter.format(calendar.time)
            fetchMeals()
        }
    }
    
    fun setDate(date: String) {
        _selectedDate.value = date
        fetchMeals()
    }

    fun addMeal(name: String, mealType: String) {
        viewModelScope.launch {
            val username = userPreferences.getUsernameSync() ?: tokenManager.getUsername() ?: "user"
            val date = _selectedDate.value
            
            // Generate new ID based on current max ID
            val maxId = _meals.value.maxOfOrNull { it.id } ?: 0
            val newMeal = Meal(
                id = maxId + 1,
                name = name,
                mealType = mealType
            )
            
            Log.d("ListViewModel", "Adding meal: $name (id=${newMeal.id}) for user: $username, date: $date")
            repository.insertMeal(newMeal, username, date)
            Log.d("ListViewModel", "Meal inserted, reloading list...")
            
            // Reload meals immediately
            val reloadedMeals = repository.getMealsOnce(username, date)
            _meals.value = reloadedMeals
            Log.d("ListViewModel", "Meals reloaded: ${reloadedMeals.size} meals now in list")
        }
    }
    
    private fun fetchMeals() {
        viewModelScope.launch {
            val username = userPreferences.getUsernameSync() ?: tokenManager.getUsername() ?: "user"
            val date = _selectedDate.value
            Log.d("ListViewModel", "Fetching meals for user: $username, date: $date")
            
            // Load from Room database via repository
            _meals.value = repository.getMealsOnce(username, date)
            Log.d("ListViewModel", "Loaded ${_meals.value.size} meals from Room")
        }
    }
}
