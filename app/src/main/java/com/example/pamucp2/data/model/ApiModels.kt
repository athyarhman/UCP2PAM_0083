package com.example.pamucp2.data.model

import com.google.gson.annotations.SerializedName

// --- AUTH ---

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)
data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserDto
)

data class UserDto(
    val id: String,
    val username: String
)

// --- HEWAN (KATALOG TERNAK) ---
data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String // "tersedia" atau "terjual"
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<HewanDto>
)

data class HewanSingleResponse(
    val success: Boolean,
    val message: String,
    val data: HewanDto?
)

data class BasicResponse(
    val success: Boolean,
    val message: String?
)