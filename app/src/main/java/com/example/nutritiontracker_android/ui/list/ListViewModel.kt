package com.example.nutritiontracker_android.ui.list

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutritiontracker_android.data.Meal
import com.example.nutritiontracker_android.data.local.LocalDatabase
import com.example.nutritiontracker_android.data.network.DietApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ListViewModel(private val localDatabase: LocalDatabase) : ViewModel() {

    private val _meals = MutableStateFlow<List<Meal>>(emptyList())
    val meals: StateFlow<List<Meal>> = _meals

    init {
        fetchMeals()
    }

    private fun fetchMeals() {
        viewModelScope.launch {
            try {
                // Try API first
                val apiMeals = DietApi.retrofitService.getMeals()
                _meals.value = apiMeals
                Log.d("ListViewModel", "Loaded meals from API")
            } catch (e: Exception) {
                // Fallback to local database
                Log.d("ListViewModel", "Loading meals from local database")
                _meals.value = localDatabase.getMeals()
            }
        }
    }
}
