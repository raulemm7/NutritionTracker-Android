package com.example.nutritiontracker_android.data.network

import android.content.Context
import android.content.SharedPreferences

class TokenManager(context: Context) {
    private val prefs: SharedPreferences = 
        context.getSharedPreferences("nutrition_tracker_prefs", Context.MODE_PRIVATE)
    
    companion object {
        private const val TOKEN_KEY = "jwt_token"
        private const val USERNAME_KEY = "current_username"
    }
    
    fun saveToken(token: String) {
        prefs.edit().putString(TOKEN_KEY, token).apply()
    }
    
    fun getToken(): String? {
        return prefs.getString(TOKEN_KEY, null)
    }
    
    fun saveUsername(username: String) {
        prefs.edit().putString(USERNAME_KEY, username).apply()
    }
    
    fun getUsername(): String? {
        return prefs.getString(USERNAME_KEY, null)
    }
    
    fun clearToken() {
        prefs.edit()
            .remove(TOKEN_KEY)
            .remove(USERNAME_KEY)
            .apply()
    }
    
    fun hasToken(): Boolean {
        return getToken() != null
    }
}
