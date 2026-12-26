package com.example.kasirumkm

import com.example.kasirumkm.repositori.ApiService
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.http.Header

class KasirUmkmApiContractTest {

    @Test
    fun allProtectedEndpoints_requireAuthorizationHeader() {
        val methods = ApiService::class.java.declaredMethods
            .filter { !it.isSynthetic && !it.name.contains("$") }
        assertTrue("ApiService harus memiliki endpoint", methods.size >= 20)

        for (method in methods) {
            if (method.name == "login") continue
            val hasAuthHeader = method.parameterAnnotations.any { paramAnns ->
                paramAnns.any { ann ->
                    ann is Header && ann.value.equals("Authorization", ignoreCase = true)
                }
            }
            assertTrue(
                "Endpoint ${method.name} wajib menyertakan @Header(\"Authorization\")",
                hasAuthHeader
            )
        }
    }

    @Test
    fun createTransactionEndpoint_requiresIdempotencyKeyHeader() {
        val method = ApiService::class.java.declaredMethods.first { it.name == "createTransaction" }
        val hasIdempotency = method.parameterAnnotations.any { paramAnns ->
            paramAnns.any { ann ->
                ann is Header && ann.value.equals("Idempotency-Key", ignoreCase = true)
            }
        }
        assertTrue("createTransaction wajib menyertakan @Header(\"Idempotency-Key\")", hasIdempotency)
    }
}
