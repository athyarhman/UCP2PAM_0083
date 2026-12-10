package com.example.pamucp2.data.repository

import com.example.pamucp2.data.model.HewanDto
import com.example.pamucp2.data.model.HewanRequest
import com.example.pamucp2.data.remote.ApiService
import org.json.JSONObject

class HewanRepository(private val apiService: ApiService) {

    suspend fun getAllHewan(): Result<List<HewanDto>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun getHewanById(id: Int): Result<HewanDto> {
        return try {
            val response = apiService.getHewanById(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<String> {
        return try {
            val response = apiService.createHewan(request)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Data ternak berhasil ditambahkan")
            } else {
                Result.failure(Exception(parseError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<String> {
        return try {
            val response = apiService.updateHewan(id, request)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Data ternak berhasil diperbarui")
            } else {
                Result.failure(Exception(parseError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Data ternak berhasil dihapus")
            } else {
                Result.failure(Exception(parseError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    private fun parseError(code: Int, errorBody: String?): String {
        if (code == 401 || code == 403) return "Sesi habis atau akses ditolak ($code). Silakan login ulang."
        return try {
            if (!errorBody.isNullOrBlank()) {
                JSONObject(errorBody).optString("message", "Terjadi kesalahan ($code)")
            } else "Terjadi kesalahan ($code)"
        } catch (e: Exception) {
            "Terjadi kesalahan ($code)"
        }
    }
}