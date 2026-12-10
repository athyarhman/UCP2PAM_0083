package com.example.pamucp2.data.repository

import com.example.pamucp2.data.local.TokenManager
import com.example.pamucp2.data.model.LoginRequest
import com.example.pamucp2.data.model.LoginResponse
import com.example.pamucp2.data.remote.ApiService
import org.json.JSONObject

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(username: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(username, password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                tokenManager.saveSession(body.token, body.user.username)
                Result.success(body)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string(), "Username atau password salah")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }

    private fun parseErrorMessage(errorBody: String?, fallback: String): String {
        return try {
            if (!errorBody.isNullOrBlank()) {
                JSONObject(errorBody).optString("message", fallback)
            } else fallback
        } catch (e: Exception) {
            fallback
        }
    }
}