package com.example.kasirumkm.repositori

import androidx.compose.runtime.mutableStateListOf
import com.example.kasirumkm.room.CartItem
import com.example.kasirumkm.room.Transaction
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TransactionStore {
    val transactions = mutableStateListOf<Transaction>()
    val receipts = mutableStateListOf<ReceiptData>()
    var lastReceipt: ReceiptData? = null

    fun receipt(number: String): ReceiptData? = receipts.firstOrNull { it.number == number }

    fun complete(cart: List<CartItem>, cashierName: String): ReceiptData {
        val total = cart.sumOf { it.product.price * it.quantity }
        val number = "TRX-${SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())}-${(transactions.size + 1).toString().padStart(4, '0')}"
        val time = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val receipt = ReceiptData(number, time, cashierName, cart, total, total, 0)
        transactions.add(Transaction(number, "Umum", total, time))
        receipts.add(receipt)
        lastReceipt = receipt
        return receipt
    }
}

data class ReceiptData(
    val number: String,
    val time: String,
    val cashier: String,
    val items: List<CartItem>,
    val total: Long,
    val paid: Long,
    val change: Long
)
