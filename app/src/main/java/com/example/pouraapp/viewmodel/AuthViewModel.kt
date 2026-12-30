package com.example.pouraapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pouraapp.repositori.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isOwner: Boolean = false,
    val userName: String = "",
    val userEmail: String = "",
    val userRole: String = "",
    val errorMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(loadInitialSession())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private fun loadInitialSession(): AuthUiState = AuthUiState(
        isLoggedIn = authRepository.isLoggedIn(),
        isOwner = authRepository.isOwner(),
        userName = authRepository.getUserName(),
        userEmail = authRepository.getUserEmail(),
        userRole = authRepository.getUserRole()
    )

    fun refreshSessionSnapshot() {
        _uiState.value = loadInitialSession()
    }

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email dan kata sandi wajib diisi") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.login(cleanEmail, password)
            result.onSuccess { res ->
                _uiState.value = AuthUiState(
                    isLoading = false,
                    isLoggedIn = true,
                    isOwner = res.user.role.equals("owner", ignoreCase = true),
                    userName = res.user.name,
                    userEmail = res.user.email,
                    userRole = res.user.role.lowercase(),
                    errorMessage = null
                )
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = err.message ?: "Login gagal")
                }
            }
        }
    }

    fun register(name: String, email: String, password: String, role: String) {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        val emailValid = android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()

        if (cleanName.isEmpty() || !emailValid || password.length < 6) {
            _uiState.update {
                it.copy(
                    errorMessage = "Nama wajib diisi, format email harus valid, dan password minimal 6 karakter"
                )
            }
            return
        }
        if (cleanName.length > 100 || cleanEmail.length > 120 || password.length > 128) {
            _uiState.update {
                it.copy(errorMessage = "Panjang nama (maks 100), email (maks 120), atau kata sandi (maks 128) melebihi batas")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.register(cleanName, cleanEmail, password, role.lowercase())
            result.onSuccess { res ->
                _uiState.value = AuthUiState(
                    isLoading = false,
                    isLoggedIn = true,
                    isOwner = res.user.role.equals("owner", ignoreCase = true),
                    userName = res.user.name,
                    userEmail = res.user.email,
                    userRole = res.user.role.lowercase(),
                    errorMessage = null
                )
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = err.message ?: "Registrasi gagal")
                }
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.logout()
            _uiState.value = AuthUiState(isLoggedIn = false)
            onLoggedOut()
        }
    }

    fun forceLogoutOnExpiredSession() {
        _uiState.value = AuthUiState(
            isLoggedIn = false,
            errorMessage = "Sesi login telah berakhir, silakan masuk kembali"
        )
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
