package com.example.nutritiontracker_android.data

import com.google.gson.annotations.SerializedName

data class Meal(
    val id: Int,
    val name: String,
    @SerializedName("meal_type")
    val mealType: String // "breakfast", "lunch", "dinner"
)
