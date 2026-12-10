package com.example.pamucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pamucp2.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var isLoginSuccess by mutableStateOf(false)
        private set

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            errorMessage = "Username dan password wajib diisi"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val result = authRepository.login(username.trim(), password)
            isLoading = false
            result.onSuccess {
                isLoginSuccess = true
            }.onFailure {
                errorMessage = it.message
            }
        }
    }

    fun resetLoginState() {
        isLoginSuccess = false
        errorMessage = null
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            isLoginSuccess = false
            onLoggedOut()
        }
    }
}