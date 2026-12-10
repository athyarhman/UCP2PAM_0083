package com.example.pamucp2.data.repository

import com.example.pamucp2.data.local.TokenManager
import com.example.pamucp2.data.model.LoginRequest
import com.example.pamucp2.data.model.LoginResponse
import com.example.pamucp2.data.model.RegisterRequest
import com.example.pamucp2.data.remote.ApiService
import org.json.JSONObject

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                tokenManager.saveSession(body.token, body.user.username)
                Result.success(body)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string(), "Email atau password salah")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<String> {
        return try {
            val response = apiService.register(RegisterRequest(username, email, password))
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Registrasi berhasil, silakan login")
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string(), "Registrasi gagal")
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
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            val json = JSONObject(errorBody)
            json.optString("message").ifBlank {
                json.optString("error").ifBlank { errorBody }
            }
        } catch (e: Exception) {
            errorBody
        }
    }
}