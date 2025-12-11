package com.example.nutritiontracker_android.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meals")
data class MealEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val mealType: String,
    val username: String,
    val date: String // yyyy-MM-dd format
)
