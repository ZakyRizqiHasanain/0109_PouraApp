package com.example.pouraapp.apiservice

import com.example.pouraapp.local.SessionManager
import com.example.pouraapp.modeldata.RefreshRequest
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object ApiConfig {
    const val BASE_URL = "http://10.0.2.2:3000/api/"

    val jsonSerializer: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    fun createPlainRetrofit(isDebug: Boolean = false): Retrofit {
        val logging = HttpLoggingInterceptor().apply {
            level = if (isDebug) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            redactHeader("Authorization")
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(jsonSerializer.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    fun createAuthenticatedRetrofit(
        sessionManager: SessionManager,
        authApiService: AuthApiService,
        isDebug: Boolean = false,
        onSessionExpired: () -> Unit
    ): Retrofit {
        val logging = HttpLoggingInterceptor().apply {
            level = if (isDebug) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            redactHeader("Authorization")
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .authenticator(TokenAuthenticator(sessionManager, authApiService, onSessionExpired))
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(jsonSerializer.asConverterFactory("application/json".toMediaType()))
            .build()
    }
}

private class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val isAuthRoute = original.url.encodedPath.contains("/auth/")
        val token = sessionManager.getAccessToken()

        val request = if (!isAuthRoute && !token.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        return chain.proceed(request)
    }
}

private class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val authApiService: AuthApiService,
    private val onSessionExpired: () -> Unit
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.url.encodedPath.contains("/auth/")) return null

        val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")?.trim()

        synchronized(this) {
            val currentToken = sessionManager.getAccessToken()
            if (!currentToken.isNullOrBlank() && currentToken != failedToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val refreshToken = sessionManager.getRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                sessionManager.clearSession()
                onSessionExpired()
                return null
            }

            return try {
                val refreshed = runBlocking {
                    authApiService.refresh(RefreshRequest(refreshToken))
                }
                sessionManager.saveSession(
                    accessToken = refreshed.accessToken,
                    refreshToken = refreshed.refreshToken,
                    userId = refreshed.user.id,
                    userName = refreshed.user.name,
                    userEmail = refreshed.user.email,
                    userRole = refreshed.user.role
                )
                response.request.newBuilder()
                    .header("Authorization", "Bearer ${refreshed.accessToken}")
                    .build()
            } catch (_: Exception) {
                sessionManager.clearSession()
                onSessionExpired()
                null
            }
        }
    }
}
