package com.example.pamucp2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pamucp2.viewmodel.HewanViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    hewanId: Int?,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit
) {
    val isEdit = hewanId != null
    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var hargaText by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var localValidationError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        hewanViewModel.clearMessages()
        if (isEdit && hewanId != null) {
            hewanViewModel.loadHewanDetail(hewanId)
        }
    }

    val existingHewan = hewanViewModel.selectedHewan
    LaunchedEffect(existingHewan) {
        if (isEdit && existingHewan != null && existingHewan.id == hewanId) {
            nama = existingHewan.nama
            jenis = existingHewan.jenis
            tanggalLahir = existingHewan.tanggalLahir ?: ""
            hargaText = existingHewan.harga.toString()
            status = existingHewan.status
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        tanggalLahir = sdf.format(Date(millis))
                    }
                    showDatePicker = false
                }) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Data Ternak" else "Tambah Data Ternak") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama Hewan (misal: Sapi Limosin)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text("Jenis Hewan (misal: Sapi / Kambing)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = { tanggalLahir = it },
                label = { Text("Tanggal Lahir (YYYY-MM-DD)") },
                placeholder = { Text("2025-05-12") },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Pilih Tanggal")
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = hargaText,
                onValueChange = { hargaText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Harga (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(text = "Status Ternak", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = status == "tersedia",
                    onClick = { status = "tersedia" },
                    label = { Text("Tersedia") }
                )
                FilterChip(
                    selected = status == "terjual",
                    onClick = { status = "terjual" },
                    label = { Text("Terjual") }
                )
            }

            (localValidationError ?: hewanViewModel.errorMessage)?.let { err ->
                Text(
                    text = err,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val harga = hargaText.toIntOrNull()
                    if (nama.isBlank() || jenis.isBlank() || harga == null) {
                        localValidationError = "Nama, jenis, dan harga wajib diisi dengan benar"
                        return@Button
                    }
                    localValidationError = null
                    if (isEdit && hewanId != null) {
                        hewanViewModel.updateHewan(
                            id = hewanId,
                            nama = nama,
                            jenis = jenis,
                            tanggalLahir = tanggalLahir,
                            harga = harga,
                            status = status,
                            onSuccess = onNavigateBack
                        )
                    } else {
                        hewanViewModel.createHewan(
                            nama = nama,
                            jenis = jenis,
                            tanggalLahir = tanggalLahir,
                            harga = harga,
                            status = status,
                            onSuccess = onNavigateBack
                        )
                    }
                },
                enabled = !hewanViewModel.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(if (isEdit) "Simpan Perubahan" else "Simpan Data")
            }
        }
    }
}