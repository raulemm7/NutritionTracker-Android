package com.example.nutritiontracker_android.data

import com.google.gson.annotations.SerializedName

data class Food(
    val id: Int,
    val name: String,
    val calories: Int,
    @SerializedName("meal_id")
    val mealId: Int,
    val imagePath: String? = null
)
