package com.example.nutritiontracker_android.data.network

import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(val username: String, val password: String)

data class LoginResponse(val token: String)

interface AuthService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse
}

object AuthApi {
    val retrofitService: AuthService by lazy {
        RetrofitClient.retrofit.create(AuthService::class.java)
    }
}
