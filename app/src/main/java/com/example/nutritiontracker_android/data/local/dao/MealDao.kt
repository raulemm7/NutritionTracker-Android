package com.example.nutritiontracker_android.data.local.dao

import androidx.room.*
import com.example.nutritiontracker_android.data.local.entity.MealEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {
    @Query("SELECT * FROM meals WHERE username = :username AND date = :date")
    fun getMealsByUserAndDate(username: String, date: String): Flow<List<MealEntity>>
    
    @Query("SELECT * FROM meals WHERE username = :username AND date = :date")
    suspend fun getMealsByUserAndDateOnce(username: String, date: String): List<MealEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeals(meals: List<MealEntity>)
    
    @Delete
    suspend fun deleteMeal(meal: MealEntity)
    
    @Query("DELETE FROM meals WHERE username = :username")
    suspend fun deleteAllMealsForUser(username: String)
}
