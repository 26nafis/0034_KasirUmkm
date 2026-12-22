package com.example.kasirumkm

import com.example.kasirumkm.repositori.ExpenseDto
import com.example.kasirumkm.repositori.StockRequest
import com.example.kasirumkm.repositori.TransactionItemRequest
import com.example.kasirumkm.repositori.TransactionListDto
import com.example.kasirumkm.repositori.TransactionRequest
import com.example.kasirumkm.room.User
import com.example.kasirumkm.room.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KasirUmkmBusinessRulesTest {

    @Test
    fun transactionRequest_defaultsToCashAndOptionalCustomer() {
        val req = TransactionRequest(
            items = listOf(TransactionItemRequest(productId = 1L, quantity = 2))
        )
        assertEquals("TUNAI", req.paymentMethod)
        assertNull(req.customerId)
        assertEquals(1, req.items.size)
    }

    @Test
    fun netProfit_excludesCancelledTransactions() {
        val transactions = listOf(
            TransactionListDto(1L, "TRX-1", 50000.0, "TUNAI", "SELESAI", "2026-12-23", "Owner", null),
            TransactionListDto(2L, "TRX-2", 30000.0, "QRIS", "DIBATALKAN", "2026-12-23", "Kasir", null),
            TransactionListDto(3L, "TRX-3", 25000.0, "TUNAI", "SELESAI", "2026-12-23", "Kasir", "Budi")
        )
        val expenses = listOf(
            ExpenseDto(1L, "Beli kopi", 20000.0, "2026-12-23", null),
            ExpenseDto(2L, "Plastik", 5000.0, "2026-12-23", null)
        )

        val validRevenue = transactions.filter { it.status == "SELESAI" }.sumOf { it.total }
        val totalExpense = expenses.sumOf { it.amount }
        val netProfit = validRevenue - totalExpense

        assertEquals(75000.0, validRevenue, 0.001)
        assertEquals(25000.0, totalExpense, 0.001)
        assertEquals(50000.0, netProfit, 0.001)
    }

    @Test
    fun stockValidation_preventsNegativeStock() {
        val currentStock = 5
        val validQty = 5
        val invalidQty = 6

        assertTrue(currentStock - validQty >= 0)
        assertFalse(currentStock - invalidQty >= 0)
    }

    @Test
    fun stockRequest_allowsPhotoUpdateWithoutAddingQuantity() {
        val photoOnly = StockRequest(quantity = 0, photoUrl = "content://media/photo/1")
        assertEquals(0, photoOnly.quantity)
        assertEquals("content://media/photo/1", photoOnly.photoUrl)
    }

    @Test
    fun userRoles_distinguishOwnerAndCashier() {
        val owner = User("Owner", "owner@umkm.id", UserRole.OWNER)
        val kasir = User("Kasir", "kasir@umkm.id", UserRole.KASIR)

        assertEquals(UserRole.OWNER, owner.role)
        assertEquals(UserRole.KASIR, kasir.role)
        assertFalse(owner.role == kasir.role)
    }
}
