package com.example.nutritiontracker_android.data.local.dao

import androidx.room.*
import com.example.nutritiontracker_android.data.local.entity.FoodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query("SELECT * FROM foods WHERE username = :username AND date = :date")
    fun getFoodsByUserAndDate(username: String, date: String): Flow<List<FoodEntity>>

    @Query("SELECT * FROM foods WHERE mealId = :mealId AND username = :username AND date = :date")
    fun getFoodsForMeal(mealId: Int, username: String, date: String): Flow<List<FoodEntity>>

    @Query("SELECT * FROM foods WHERE mealId = :mealId AND username = :username AND date = :date")
    suspend fun getFoodsForMealOnce(mealId: Int, username: String, date: String): List<FoodEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoods(foods: List<FoodEntity>)

    @Update
    suspend fun updateFood(food: FoodEntity)

    @Delete
    suspend fun deleteFood(food: FoodEntity)

    @Query("DELETE FROM foods WHERE id = :foodId")
    suspend fun deleteFoodById(foodId: Int)

    @Query("DELETE FROM foods WHERE username = :username")
    suspend fun deleteAllFoodsForUser(username: String)
}
