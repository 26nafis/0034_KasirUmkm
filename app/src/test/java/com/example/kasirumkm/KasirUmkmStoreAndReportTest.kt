package com.example.kasirumkm

import com.example.kasirumkm.repositori.CategoryStore
import com.example.kasirumkm.repositori.CustomerStore
import com.example.kasirumkm.repositori.TransactionListDto
import com.example.kasirumkm.repositori.TransactionStore
import com.example.kasirumkm.room.CartItem
import com.example.kasirumkm.room.Product
import com.example.kasirumkm.view.buildSalesCsv
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KasirUmkmStoreAndReportTest {

    @Test
    fun transactionStore_completesCartAndCalculatesTotal() {
        val productA = Product("1", "Kopi Susu", "MNM-01", "Minuman", 15000L, 10)
        val productB = Product("2", "Roti Bakar", "MKN-01", "Makanan", 12000L, 5)
        val cart = listOf(CartItem(productA, 2), CartItem(productB, 1))

        val receipt = TransactionStore.complete(cart, "Kasir 1")

        assertEquals(42000L, receipt.total)
        assertEquals("Kasir 1", receipt.cashier)
        assertNotNull(TransactionStore.receipt(receipt.number))
    }

    @Test
    fun stores_haveInitialMasterEntries() {
        assertTrue(CategoryStore.categories.isNotEmpty())
        assertTrue(CustomerStore.customers.isNotEmpty())
    }

    @Test
    fun buildSalesCsv_containsSummaryAndTransactionRows() {
        val rows = listOf(
            TransactionListDto(1L, "TRX-100", 50000.0, "TUNAI", "SELESAI", "2026-12-23", "Owner", "Budi")
        )
        val csv = buildSalesCsv("Hari ini", rows, totalRevenue = 50000.0, totalExpense = 15000.0)

        assertTrue(csv.contains("Periode,Hari ini"))
        assertTrue(csv.contains("Total Omzet,50000"))
        assertTrue(csv.contains("Total Pengeluaran,15000"))
        assertTrue(csv.contains("Laba Bersih,35000"))
        assertTrue(csv.contains("TRX-100,Budi,2026-12-23,TUNAI,50000"))
    }
}
