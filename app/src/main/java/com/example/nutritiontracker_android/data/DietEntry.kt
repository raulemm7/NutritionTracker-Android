package com.example.nutritiontracker_android.data

import com.google.gson.annotations.SerializedName

data class DietEntry(
    val id: Int,
    @SerializedName("title")
    val name: String
)
