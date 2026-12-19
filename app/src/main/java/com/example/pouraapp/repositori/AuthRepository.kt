package com.example.pouraapp.repositori

import com.example.pouraapp.apiservice.AuthApiService
import com.example.pouraapp.local.SessionManager
import com.example.pouraapp.modeldata.AuthResponse
import com.example.pouraapp.modeldata.LoginRequest
import com.example.pouraapp.modeldata.LogoutRequest
import com.example.pouraapp.modeldata.RegisterRequest
import com.example.pouraapp.modeldata.runSafeApiCall

interface AuthRepository {
    suspend fun register(name: String, email: String, password: String, role: String): Result<AuthResponse>
    suspend fun login(email: String, password: String): Result<AuthResponse>
    suspend fun logout(): Result<Unit>
    fun isLoggedIn(): Boolean
    fun isOwner(): Boolean
    fun getUserName(): String
    fun getUserEmail(): String
    fun getUserRole(): String
}

class NetworkAuthRepository(
    private val authApiService: AuthApiService,
    private val sessionManager: SessionManager
) : AuthRepository {

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        role: String
    ): Result<AuthResponse> = runSafeApiCall {
        val response = authApiService.register(
            RegisterRequest(name = name, email = email, password = password, role = role)
        )
        persistSession(response)
        response
    }

    override suspend fun login(email: String, password: String): Result<AuthResponse> = runSafeApiCall {
        val response = authApiService.login(LoginRequest(email = email, password = password))
        persistSession(response)
        response
    }

    override suspend fun logout(): Result<Unit> {
        val refreshToken = sessionManager.getRefreshToken()
        return try {
            if (!refreshToken.isNullOrBlank()) {
                authApiService.logout(LogoutRequest(refreshToken))
            }
            sessionManager.clearSession()
            Result.success(Unit)
        } catch (_: Exception) {
            // Sesi lokal tetap dibersihkan meski server offline agar pengguna tidak terjebak
            sessionManager.clearSession()
            Result.success(Unit)
        }
    }

    override fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    override fun isOwner(): Boolean = sessionManager.isOwner()

    override fun getUserName(): String = sessionManager.getUserName()

    override fun getUserEmail(): String = sessionManager.getUserEmail()

    override fun getUserRole(): String = sessionManager.getUserRole()

    private fun persistSession(response: AuthResponse) {
        sessionManager.saveSession(
            accessToken = response.accessToken,
            refreshToken = response.refreshToken,
            userId = response.user.id,
            userName = response.user.name,
            userEmail = response.user.email,
            userRole = response.user.role
        )
    }
}
