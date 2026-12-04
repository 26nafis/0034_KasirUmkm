package com.example.kasirumkm.repositori

import androidx.compose.runtime.mutableStateListOf

data class Customer(val name: String, val phone: String, val address: String, val note: String)

object CustomerStore {
    val customers = mutableStateListOf(
        Customer("Andi Pratama", "0812-8899-1234", "", "14 Transaksi • Rp450.000"),
        Customer("Rina Lestari", "0857-4433-2211", "", "8 Transaksi • Rp210.000"),
        Customer("Budi Cahyono", "0896-9988-7766", "", "1 Transaksi • Rp35.000")
    )
}
