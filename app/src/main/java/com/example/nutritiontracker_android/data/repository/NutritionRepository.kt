package com.example.nutritiontracker_android.data.repository

import android.util.Log
import com.example.nutritiontracker_android.data.Food
import com.example.nutritiontracker_android.data.Meal
import com.example.nutritiontracker_android.data.local.dao.FoodDao
import com.example.nutritiontracker_android.data.local.dao.MealDao
import com.example.nutritiontracker_android.data.local.entity.FoodEntity
import com.example.nutritiontracker_android.data.local.entity.MealEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NutritionRepository(
    private val mealDao: MealDao,
    private val foodDao: FoodDao
) {

    // Meals
    fun getMeals(username: String, date: String): Flow<List<Meal>> {
        return mealDao.getMealsByUserAndDate(username, date).map { entities ->
            entities.map { it.toMeal() }
        }
    }

    suspend fun getMealsOnce(username: String, date: String): List<Meal> {
        val entities = mealDao.getMealsByUserAndDateOnce(username, date)
        Log.d("NutritionRepository", "Loaded ${entities.size} meals for $username on $date")

        // If no meals exist, create default ones
        if (entities.isEmpty()) {
            val defaultMeals = listOf(
                MealEntity(1, "Breakfast", "breakfast", username, date),
                MealEntity(2, "Lunch", "lunch", username, date),
                MealEntity(3, "Dinner", "dinner", username, date)
            )
            mealDao.insertMeals(defaultMeals)
            Log.d("NutritionRepository", "Created default meals for $username on $date")
            return defaultMeals.map { it.toMeal() }
        }

        return entities.map { it.toMeal() }
    }

    suspend fun insertMeal(meal: Meal, username: String, date: String) {
        val entity = meal.toEntity(username, date)
        Log.d("NutritionRepository", "Inserting meal: ${entity.name} (id=${entity.id}) for user=$username, date=$date")
        mealDao.insertMeal(entity)
        Log.d("NutritionRepository", "Meal inserted successfully")
    }

    // Foods
    fun getFoods(username: String, date: String): Flow<List<Food>> {
        return foodDao.getFoodsByUserAndDate(username, date).map { entities ->
            entities.map { it.toFood() }
        }
    }

    fun getFoodsForMeal(mealId: Int, username: String, date: String): Flow<List<Food>> {
        return foodDao.getFoodsForMeal(mealId, username, date).map { entities ->
            entities.map { it.toFood() }
        }
    }

    suspend fun getFoodsForMealOnce(mealId: Int, username: String, date: String): List<Food> {
        return foodDao.getFoodsForMealOnce(mealId, username, date).map { it.toFood() }
    }

    suspend fun insertFood(food: Food, username: String, date: String) {
        foodDao.insertFood(food.toEntity(username, date))
        Log.d("NutritionRepository", "Inserted food: ${food.name} for meal ${food.mealId}")
    }

    suspend fun updateFood(food: Food, username: String, date: String) {
        foodDao.updateFood(food.toEntity(username, date))
        Log.d("NutritionRepository", "Updated food: ${food.name} for meal ${food.mealId}")
    }

    suspend fun deleteFood(foodId: Int) {
        foodDao.deleteFoodById(foodId)
        Log.d("NutritionRepository", "Deleted food with id: $foodId")
    }

    suspend fun clearUserData(username: String) {
        mealDao.deleteAllMealsForUser(username)
        foodDao.deleteAllFoodsForUser(username)
        Log.d("NutritionRepository", "Cleared all data for user: $username")
    }

    // Extension functions for mapping
    private fun MealEntity.toMeal() = Meal(
        id = id,
        name = name,
        mealType = mealType
    )

    private fun Meal.toEntity(username: String, date: String) = MealEntity(
        id = id,
        name = name,
        mealType = mealType,
        username = username,
        date = date
    )

    private fun FoodEntity.toFood() = Food(
        id = id,
        name = name,
        calories = calories,
        mealId = mealId,
        imagePath = imagePath
    )

    private fun Food.toEntity(username: String, date: String) = FoodEntity(
        id = id,
        name = name,
        calories = calories,
        mealId = mealId,
        username = username,
        date = date,
        imagePath = imagePath
    )
}
