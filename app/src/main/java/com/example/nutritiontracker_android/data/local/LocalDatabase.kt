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
    
    // Meal operations
    fun getMeals(username: String, date: String): List<Meal> {
        val mealsKey = "${username}_${date}_meals"
        android.util.Log.d("LocalDatabase", "getMeals - key: $mealsKey")
        val json = prefs.getString(mealsKey, null)
        return if (json != null) {
            val type = object : TypeToken<List<Meal>>() {}.type
            gson.fromJson(json, type)
        } else {
            // Initialize with user-specific default meals
            android.util.Log.d("LocalDatabase", "No meals found for $mealsKey, creating defaults")
            val defaultMeals = getDefaultMealsForUser(username)
            saveMeals(username, date, defaultMeals)
            defaultMeals
        }
    }
    
    private fun getDefaultMealsForUser(username: String): List<Meal> {
        return when (username) {
            "admin" -> listOf(
                Meal(1, "Morning Meal", "breakfast"),
                Meal(2, "Afternoon Meal", "lunch"),
                Meal(3, "Evening Meal", "dinner")
            )
            "test" -> listOf(
                Meal(1, "First Meal", "breakfast"),
                Meal(2, "Second Meal", "lunch"),
                Meal(3, "Third Meal", "dinner")
            )
            else -> listOf(
                Meal(1, "Breakfast", "breakfast"),
                Meal(2, "Lunch", "lunch"),
                Meal(3, "Dinner", "dinner")
            )
        }
    }
    
    fun getMeal(username: String, date: String, id: Int): Meal? {
        return getMeals(username, date).find { it.id == id }
    }
    
    private fun saveMeals(username: String, date: String, meals: List<Meal>) {
        val mealsKey = "${username}_${date}_meals"
        val json = gson.toJson(meals)
        prefs.edit().putString(mealsKey, json).apply()
    }
    
    // Food operations
    fun getFoods(username: String, date: String): List<Food> {
        val foodsKey = "${username}_${date}_foods"
        android.util.Log.d("LocalDatabase", "getFoods - key: $foodsKey")
        val json = prefs.getString(foodsKey, null)
        return if (json != null) {
            val type = object : TypeToken<List<Food>>() {}.type
            val foods = gson.fromJson<List<Food>>(json, type)
            android.util.Log.d("LocalDatabase", "Found ${foods.size} foods in storage")
            foods
        } else {
            // Check if this is the first time user logs in (use today's date as sample)
            val todayDate = getCurrentDate()
            val isFirstLogin = !prefs.contains("${username}_first_login")
            
            val foods = if (isFirstLogin && date == todayDate) {
                // First login on current day - provide sample data
                android.util.Log.d("LocalDatabase", "First login detected for $username, creating sample data")
                prefs.edit().putBoolean("${username}_first_login", true).apply()
                getDefaultFoodsForUser(username)
            } else {
                // New day - start with empty list
                android.util.Log.d("LocalDatabase", "No foods found for $foodsKey, initializing empty list")
                emptyList()
            }
            
            saveFoods(username, date, foods)
            foods
        }
    }
    
    private fun getCurrentDate(): String {
        val formatter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        return formatter.format(java.util.Date())
    }
    
    private fun getDefaultFoodsForUser(username: String): List<Food> {
        return when (username) {
            "admin" -> listOf(
                Food(1, "Greek Yogurt", 100, 1),
                Food(2, "Granola", 200, 1),
                Food(3, "Green Tea", 0, 1),
                Food(4, "Caesar Salad", 400, 2),
                Food(5, "Orange Juice", 110, 2),
                Food(6, "Steak", 500, 3),
                Food(7, "Sweet Potato", 180, 3),
                Food(8, "Asparagus", 40, 3)
            )
            "test" -> listOf(
                Food(1, "Pancakes", 350, 1),
                Food(2, "Maple Syrup", 52, 1),
                Food(3, "Orange", 62, 1),
                Food(4, "Pizza Slice", 285, 2),
                Food(5, "Coke", 140, 2),
                Food(6, "Burger", 540, 3),
                Food(7, "Fries", 365, 3),
                Food(8, "Milkshake", 420, 3)
            )
            else -> listOf(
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
        }
    }
    
    fun getFoodsForMeal(username: String, date: String, mealId: Int): List<Food> {
        val allFoods = getFoods(username, date)
        val filteredFoods = allFoods.filter { it.mealId == mealId }
        android.util.Log.d("LocalDatabase", "getFoodsForMeal - mealId: $mealId, found ${filteredFoods.size} foods out of ${allFoods.size} total")
        return filteredFoods
    }
    
    fun addFood(username: String, date: String, food: Food): Food {
        val foods = getFoods(username, date).toMutableList()
        val newId = (foods.maxOfOrNull { it.id } ?: 0) + 1
        val newFood = food.copy(id = newId)
        foods.add(newFood)
        saveFoods(username, date, foods)
        return newFood
    }
    
    fun updateFood(username: String, date: String, food: Food): Food {
        val foods = getFoods(username, date).toMutableList()
        val index = foods.indexOfFirst { it.id == food.id }
        if (index != -1) {
            foods[index] = food
            saveFoods(username, date, foods)
        }
        return food
    }
    
    fun deleteFood(username: String, date: String, foodId: Int) {
        val foods = getFoods(username, date).filter { it.id != foodId }
        saveFoods(username, date, foods)
    }
    
    private fun saveFoods(username: String, date: String, foods: List<Food>) {
        val foodsKey = "${username}_${date}_foods"
        val json = gson.toJson(foods)
        prefs.edit().putString(foodsKey, json).apply()
    }
    
    // Clear all data (useful for testing)
    fun clearAll() {
        prefs.edit().clear().apply()
        android.util.Log.d("LocalDatabase", "Cleared all data")
    }
    
    // Clear data for a specific user
    fun clearUserData(username: String) {
        val editor = prefs.edit()
        prefs.all.keys.forEach { key ->
            if (key.startsWith(username)) {
                editor.remove(key)
            }
        }
        editor.apply()
        android.util.Log.d("LocalDatabase", "Cleared all data for user: $username")
    }
}
