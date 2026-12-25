package com.example.kasirumkm.view

import androidx.compose.runtime.*
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.LoginRequest
import com.example.kasirumkm.room.*
import com.example.kasirumkm.ui.navigation.AppNavigation

@Composable
fun KasirUmkmApp() {
    var user by remember { mutableStateOf<User?>(null) }
    var authToken by remember { mutableStateOf<String?>(null) }
    AppNavigation(
        authToken = authToken,
        user = user,
        onLogin = { email, password ->
            runCatching {
                val response = ApiClient.service.login(LoginRequest(email.trim(), password))
                if (!response.isSuccessful) {
                    val message = response.errorBody()?.string()?.take(200)
                    error(if (response.code() == 401) "Email atau password salah" else "API ${response.code()}: $message")
                }
                authToken = response.body()?.token ?: error("Token login tidak tersedia")
                val apiUser = response.body()?.user ?: error("Response login tidak berisi user")
                val loggedInUser = User(
                    apiUser.name,
                    apiUser.email,
                    runCatching { UserRole.valueOf(apiUser.role.uppercase()) }.getOrDefault(UserRole.KASIR)
                )
                user = loggedInUser
            }
        },
        onLogout = {
            authToken = null
            user = null
        }
    )
}
