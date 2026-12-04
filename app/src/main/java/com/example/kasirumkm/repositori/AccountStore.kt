package com.example.kasirumkm.repositori

import androidx.compose.runtime.mutableStateListOf
import com.example.kasirumkm.room.User
import com.example.kasirumkm.room.UserRole

object AccountStore {
    val accounts = mutableStateListOf(
        UserAccount("Owner Toko", "owner@kasirumkm.id", "Yogyakarta24#")
    )

    fun addCashier(name: String, email: String, password: String): Boolean {
        if (accounts.any { it.email.equals(email.trim(), ignoreCase = true) }) return false
        accounts.add(UserAccount(name.trim(), email.trim(), password))
        return true
    }

    fun login(email: String, password: String): User? {
        val account = accounts.firstOrNull {
            it.email.equals(email.trim(), ignoreCase = true) && it.password == password
        } ?: return null
        return User(
            name = account.name,
            email = account.email,
            role = if (account.email.equals("owner@kasirumkm.id", true)) UserRole.OWNER else UserRole.KASIR
        )
    }
}

data class UserAccount(
    val name: String,
    val email: String,
    val password: String
)
