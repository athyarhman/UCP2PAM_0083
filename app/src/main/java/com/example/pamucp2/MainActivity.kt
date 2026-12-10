package com.example.pamucp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import com.example.pamucp2.data.local.TokenManager
import com.example.pamucp2.data.remote.RetrofitClient
import com.example.pamucp2.data.repository.AuthRepository
import com.example.pamucp2.data.repository.HewanRepository
import com.example.pamucp2.ui.navigation.AppNavHost
import com.example.pamucp2.viewmodel.AuthViewModel
import com.example.pamucp2.viewmodel.HewanViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenManager = TokenManager(applicationContext)
        val apiService = RetrofitClient.create(tokenManager)
        val authRepository = AuthRepository(apiService, tokenManager)
        val hewanRepository = HewanRepository(apiService)

        val authViewModel = AuthViewModel(authRepository)
        val hewanViewModel = HewanViewModel(hewanRepository)

        setContent {
            MaterialTheme {
                var startRoute by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(Unit) {
                    val savedToken = tokenManager.getToken()
                    startRoute = if (!savedToken.isNullOrBlank()) "home" else "login"
                }

                startRoute?.let { route ->
                    AppNavHost(
                        startDestination = route,
                        authViewModel = authViewModel,
                        hewanViewModel = hewanViewModel
                    )
                }
            }
        }
    }
}