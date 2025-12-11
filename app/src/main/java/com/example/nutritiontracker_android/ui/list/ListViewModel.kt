package com.example.nutritiontracker_android.ui.list

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutritiontracker_android.data.Meal
import com.example.nutritiontracker_android.data.local.LocalDatabase
import com.example.nutritiontracker_android.data.network.DietApi
import com.example.nutritiontracker_android.data.network.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ListViewModel(
    private val localDatabase: LocalDatabase,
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

    private fun fetchMeals() {
        viewModelScope.launch {
            val username = tokenManager.getUsername() ?: "user"
            val date = _selectedDate.value
            
            try {
                // Try API first
                val apiMeals = DietApi.retrofitService.getMeals()
                _meals.value = apiMeals
                Log.d("ListViewModel", "Loaded meals from API for user: $username, date: $date")
            } catch (e: Exception) {
                // Fallback to local database with user-specific data
                Log.d("ListViewModel", "Loading meals from local database for user: $username, date: $date")
                _meals.value = localDatabase.getMeals(username, date)
            }
        }
    }
}
