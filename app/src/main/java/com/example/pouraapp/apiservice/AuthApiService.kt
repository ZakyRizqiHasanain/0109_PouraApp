package com.example.pouraapp.apiservice

import com.example.pouraapp.modeldata.ApiMessageResponse
import com.example.pouraapp.modeldata.AuthResponse
import com.example.pouraapp.modeldata.LoginRequest
import com.example.pouraapp.modeldata.LogoutRequest
import com.example.pouraapp.modeldata.RefreshRequest
import com.example.pouraapp.modeldata.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): AuthResponse

    @POST("auth/logout")
    suspend fun logout(@Body request: LogoutRequest): ApiMessageResponse
}
