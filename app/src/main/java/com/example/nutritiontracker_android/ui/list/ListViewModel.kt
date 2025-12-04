package com.example.nutritiontracker_android.ui.list

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutritiontracker_android.data.Meal
import com.example.nutritiontracker_android.data.network.DietApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ListViewModel : ViewModel() {

    private val _meals = MutableStateFlow<List<Meal>>(emptyList())
    val meals: StateFlow<List<Meal>> = _meals

    init {
        fetchMeals()
    }

    private fun fetchMeals() {
        viewModelScope.launch {
            try {
                _meals.value = DietApi.retrofitService.getMeals()
            } catch (e: Exception) {
                Log.e("ListViewModel", "Failed to fetch meals, loading sample data.", e)
                _meals.value = getSampleMeals()
            }
        }
    }

    private fun getSampleMeals(): List<Meal> {
        return listOf(
            Meal(1, "Breakfast", "breakfast"),
            Meal(2, "Lunch", "lunch"),
            Meal(3, "Dinner", "dinner")
        )
    }
}
