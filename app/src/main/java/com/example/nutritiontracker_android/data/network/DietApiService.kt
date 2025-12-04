package com.example.nutritiontracker_android.data.network

import com.example.nutritiontracker_android.data.DietEntry
import com.example.nutritiontracker_android.data.Food
import com.example.nutritiontracker_android.data.Meal
import retrofit2.http.*

interface DietApiService {
    @GET("typicode/demo/posts") // Using a placeholder endpoint
    suspend fun getDietEntries(): List<DietEntry>
    
    // Meal endpoints
    @GET("meals")
    suspend fun getMeals(): List<Meal>
    
    @GET("meals/{id}")
    suspend fun getMeal(@Path("id") id: Int): Meal
    
    // Food endpoints
    @GET("meals/{mealId}/foods")
    suspend fun getFoodsForMeal(@Path("mealId") mealId: Int): List<Food>
    
    @POST("meals/{mealId}/foods")
    suspend fun addFood(@Path("mealId") mealId: Int, @Body food: Food): Food
    
    @DELETE("foods/{id}")
    suspend fun deleteFood(@Path("id") id: Int)
    
    @PUT("foods/{id}")
    suspend fun updateFood(@Path("id") id: Int, @Body food: Food): Food
}

object DietApi {
    val retrofitService: DietApiService by lazy {
        RetrofitClient.retrofit.create(DietApiService::class.java)
    }
}
