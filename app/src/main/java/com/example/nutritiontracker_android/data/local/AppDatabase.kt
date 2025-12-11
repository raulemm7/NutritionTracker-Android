package com.example.nutritiontracker_android.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.nutritiontracker_android.data.local.dao.FoodDao
import com.example.nutritiontracker_android.data.local.dao.MealDao
import com.example.nutritiontracker_android.data.local.entity.FoodEntity
import com.example.nutritiontracker_android.data.local.entity.MealEntity

@Database(
    entities = [MealEntity::class, FoodEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mealDao(): MealDao
    abstract fun foodDao(): FoodDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nutrition_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
