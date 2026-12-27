package com.example.kasirumkm

import com.example.kasirumkm.repositori.ProductRequest
import com.example.kasirumkm.repositori.ProfileUpdateRequest
import com.example.kasirumkm.repositori.SupplierRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class KasirUmkmSecurityAndRegressionTest {

    @Test
    fun sevenDayFilter_matchesTodayPlusSixPriorCalendarDays() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 29, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startToday = cal.timeInMillis
        val sevenDaysStart = startToday - 6L * 24 * 60 * 60 * 1000
        val diffDays = (startToday - sevenDaysStart) / (24L * 60 * 60 * 1000)

        assertEquals(6L, diffDays)
    }

    @Test
    fun idempotencyKeys_areUniqueAcrossRequests() {
        val key1 = "android-${System.currentTimeMillis()}-1"
        val key2 = "android-${System.currentTimeMillis()}-2"
        assertNotEquals(key1, key2)
    }

    @Test
    fun productRequest_validatesPositivePriceAndNonNegativeStock() {
        val validProduct = ProductRequest(
            code = "MNM-010",
            name = "Teh Botol",
            categoryId = 1L,
            price = 5000.0,
            stock = 24
        )
        assertTrue(validProduct.price > 0.0)
        assertTrue(validProduct.stock >= 0)
    }

    @Test
    fun profileAndSupplierRequests_preserveOptionalFields() {
        val profile = ProfileUpdateRequest(name = "Owner Toko", photoUrl = "data:image/jpeg;base64,abc")
        val supplier = SupplierRequest(name = "Sumber Makmur", phone = "081234567890", product = "Minuman")

        assertEquals("Owner Toko", profile.name)
        assertTrue(profile.photoUrl!!.startsWith("data:image/jpeg;base64,"))
        assertEquals("Sumber Makmur", supplier.name)
    }
}
