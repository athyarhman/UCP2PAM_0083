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
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var successMessage by mutableStateOf<String?>(null)
        private set

    fun loadAllHewan() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            hewanRepository.getAllHewan()
                .onSuccess { list ->
                    allHewanList = list
                    applySearchFilter(searchQuery)
                }
                .onFailure { errorMessage = it.message }
            isLoading = false
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        applySearchFilter(query)
    }

    private fun applySearchFilter(query: String) {
        filteredHewanList = if (query.isBlank()) {
            allHewanList
        } else {
            allHewanList.filter {
                it.nama.contains(query, ignoreCase = true) ||
                        it.jenis.contains(query, ignoreCase = true) ||
                        it.status.contains(query, ignoreCase = true)
            }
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
                tanggalLahir = tanggalLahir.trim().ifBlank { null },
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
                tanggalLahir = tanggalLahir.trim().ifBlank { null },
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
}