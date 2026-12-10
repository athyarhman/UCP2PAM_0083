package com.example.pamucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pamucp2.data.model.HewanDto
import com.example.pamucp2.data.model.HewanRequest
import com.example.pamucp2.data.repository.HewanRepository
import kotlinx.coroutines.launch

class HewanViewModel(private val hewanRepository: HewanRepository) : ViewModel() {
    private var allHewanList: List<HewanDto> = emptyList()

    var filteredHewanList by mutableStateOf<List<HewanDto>>(emptyList())
        private set
    var selectedHewan by mutableStateOf<HewanDto?>(null)
        private set
    var searchQuery by mutableStateOf("")
        private set
    var selectedStatusFilter by mutableStateOf("semua")
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var successMessage by mutableStateOf<String?>(null)
        private set

    val totalTernak: Int get() = allHewanList.size
    val totalTersedia: Int get() = allHewanList.count { it.status.equals("tersedia", ignoreCase = true) }
    val totalTerjual: Int get() = allHewanList.count { it.status.equals("terjual", ignoreCase = true) }

    fun loadAllHewan() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            hewanRepository.getAllHewan()
                .onSuccess { list ->
                    allHewanList = list
                    applyFilters()
                }
                .onFailure { errorMessage = it.message }
            isLoading = false
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        applyFilters()
    }

    fun onStatusFilterChange(status: String) {
        selectedStatusFilter = status
        applyFilters()
    }

    private fun applyFilters() {
        filteredHewanList = allHewanList.filter { hewan ->
            val matchStatus = selectedStatusFilter == "semua" ||
                    hewan.status.equals(selectedStatusFilter, ignoreCase = true)
            val matchQuery = searchQuery.isBlank() ||
                    hewan.nama.contains(searchQuery, ignoreCase = true) ||
                    hewan.jenis.contains(searchQuery, ignoreCase = true)
            matchStatus && matchQuery
        }
    }

    fun loadHewanDetail(id: Int) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            selectedHewan = null
            hewanRepository.getHewanById(id)
                .onSuccess { selectedHewan = it }
                .onFailure { errorMessage = it.message }
            isLoading = false
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        harga: Int,
        status: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggalLahir = formatTanggalIso(tanggalLahir),
                harga = harga,
                status = status
            )
            hewanRepository.createHewan(request)
                .onSuccess {
                    successMessage = it
                    loadAllHewan()
                    onSuccess()
                }
                .onFailure { errorMessage = it.message }
            isLoading = false
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        harga: Int,
        status: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggalLahir = formatTanggalIso(tanggalLahir),
                harga = harga,
                status = status
            )
            hewanRepository.updateHewan(id, request)
                .onSuccess {
                    successMessage = it
                    loadAllHewan()
                    onSuccess()
                }
                .onFailure { errorMessage = it.message }
            isLoading = false
        }
    }

    fun deleteHewan(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            hewanRepository.deleteHewan(id)
                .onSuccess {
                    successMessage = it
                    loadAllHewan()
                    onSuccess()
                }
                .onFailure { errorMessage = it.message }
            isLoading = false
        }
    }

    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }

    private fun formatTanggalIso(raw: String): String? {
        val clean = raw.trim()
        if (clean.isBlank()) return null
        val parts = clean.split("-")
        return if (parts.size == 3) {
            val year = parts[0].padStart(4, '0')
            val month = parts[1].padStart(2, '0')
            val day = parts[2].padStart(2, '0')
            "$year-$month-$day"
        } else {
            clean
        }
    }
}