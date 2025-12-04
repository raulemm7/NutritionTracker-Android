package com.example.nutritiontracker_android.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.nutritiontracker_android.data.Food
import com.example.nutritiontracker_android.data.Meal
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class LocalDatabase(context: Context) {
    private val prefs: SharedPreferences = 
        context.getSharedPreferences("nutrition_db", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val MEALS_KEY = "meals"
        private const val FOODS_KEY = "foods"
    }
    
    // Meal operations
    fun getMeals(): List<Meal> {
        val json = prefs.getString(MEALS_KEY, null)
        return if (json != null) {
            val type = object : TypeToken<List<Meal>>() {}.type
            gson.fromJson(json, type)
        } else {
            // Initialize with default meals
            val defaultMeals = listOf(
                Meal(1, "Breakfast", "breakfast"),
                Meal(2, "Lunch", "lunch"),
                Meal(3, "Dinner", "dinner")
            )
            saveMeals(defaultMeals)
            defaultMeals
        }
    }
    
    fun getMeal(id: Int): Meal? {
        return getMeals().find { it.id == id }
    }
    
    private fun saveMeals(meals: List<Meal>) {
        val json = gson.toJson(meals)
        prefs.edit().putString(MEALS_KEY, json).apply()
    }
    
    // Food operations
    fun getFoods(): List<Food> {
        val json = prefs.getString(FOODS_KEY, null)
        return if (json != null) {
            val type = object : TypeToken<List<Food>>() {}.type
            gson.fromJson(json, type)
        } else {
            // Initialize with sample foods
            val defaultFoods = listOf(
                Food(1, "Oatmeal", 150, 1),
                Food(2, "Banana", 105, 1),
                Food(3, "Coffee", 2, 1),
                Food(4, "Chicken Salad", 350, 2),
                Food(5, "Apple", 95, 2),
                Food(6, "Water", 0, 2),
                Food(7, "Grilled Salmon", 450, 3),
                Food(8, "Broccoli", 55, 3),
                Food(9, "Brown Rice", 215, 3)
            )
            saveFoods(defaultFoods)
            defaultFoods
        }
    }
    
    fun getFoodsForMeal(mealId: Int): List<Food> {
        return getFoods().filter { it.mealId == mealId }
    }
    
    fun addFood(food: Food): Food {
        val foods = getFoods().toMutableList()
        val newId = (foods.maxOfOrNull { it.id } ?: 0) + 1
        val newFood = food.copy(id = newId)
        foods.add(newFood)
        saveFoods(foods)
        return newFood
    }
    
    fun updateFood(food: Food): Food {
        val foods = getFoods().toMutableList()
        val index = foods.indexOfFirst { it.id == food.id }
        if (index != -1) {
            foods[index] = food
            saveFoods(foods)
        }
        return food
    }
    
    fun deleteFood(foodId: Int) {
        val foods = getFoods().filter { it.id != foodId }
        saveFoods(foods)
    }
    
    private fun saveFoods(foods: List<Food>) {
        val json = gson.toJson(foods)
        prefs.edit().putString(FOODS_KEY, json).apply()
    }
    
    // Clear all data (useful for testing)
    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
