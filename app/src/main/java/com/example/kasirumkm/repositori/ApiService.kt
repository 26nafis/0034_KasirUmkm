package com.example.kasirumkm.repositori

import retrofit2.Response
import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.Headers
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class LoginRequest(val email: String, val password: String)
data class ApiUser(val id: Long, val name: String, val email: String, val role: String)
data class LoginResponse(val token: String, val user: ApiUser)
data class CategoryDto(val id: Long, val name: String)
data class CategoryRequest(val name: String)
data class ProfileDto(
    val id: Long,
    val name: String,
    val email: String,
    val role: String,
    val photoUrl: String? = null
)
data class ProfileUpdateRequest(val name: String, val photoUrl: String? = null)
data class CustomerDto(
    val id: Long,
    val name: String,
    val phone: String? = null,
    val address: String? = null
)
data class CustomerRequest(
    val name: String,
    val phone: String? = null,
    val address: String? = null
)
data class ProductDto(
    val id: Long,
    val code: String,
    val name: String,
    val category: String?,
    val price: Double,
    val stock: Int,
    @SerializedName("photo_url") val photoUrl: String? = null
)
data class EmployeeRequest(
    val name: String,
    val email: String,
    val password: String,
    val photoUrl: String? = null
)
data class EmployeeUpdateRequest(
    val name: String? = null,
    val password: String? = null,
    val photoUrl: String? = null
)
data class StockRequest(
    val quantity: Int,
    @SerializedName("photoUrl") val photoUrl: String? = null,
    val note: String? = null
)

data class ProductRequest(
    val code: String,
    val name: String,
    val categoryId: Long? = null,
    val price: Double,
    val stock: Int,
    val photoUrl: String? = null
)
data class ProductMutationResponse(
    val id: Long,
    val code: String,
    val name: String,
    val categoryId: Long?,
    val price: Double,
    val stock: Int
)
data class EmployeeDto(
    val id: Long,
    val name: String,
    val email: String,
    val role: String,
    val photoUrl: String? = null
)
data class EmployeeResponse(
    val id: Long,
    val name: String,
    val email: String,
    val role: String,
    val photoUrl: String? = null
)
data class TransactionItemRequest(val productId: Long, val quantity: Int)
data class TransactionRequest(
    val items: List<TransactionItemRequest>,
    val customerId: Long? = null,
    val paymentMethod: String = "TUNAI"
)
data class ExpenseDto(
    val id: Long = 0L,
    val title: String? = null,
    val amount: Double = 0.0,
    @SerializedName(value = "expenseDate", alternate = ["expense_date"]) val expenseDate: String? = null,
    val note: String? = null
)
data class ExpenseRequest(
    val title: String,
    val amount: Double,
    val expenseDate: String,
    val note: String? = null
)
data class StockMovementDto(
    val id: Long,
    val product: String,
    val user: String,
    val quantity: Int,
    val type: String,
    val note: String?,
    val created_at: String?
)
data class TransactionResponse(val id: Long, val number: String, val total: Double)
data class TransactionListDto(
    val id: Long,
    val number: String,
    val total: Double,
    val payment_method: String?,
    val status: String?,
    val created_at: String?,
    val cashier: String?,
    val customer: String?
)
data class TransactionItemDto(
    val id: Long,
    val product_id: Long,
    val name: String,
    val code: String,
    val quantity: Int,
    val price: Double,
    val subtotal: Double
)
data class TransactionDetailDto(
    val id: Long,
    val number: String,
    val total: Double,
    val payment_method: String?,
    val status: String?,
    val created_at: String?,
    val cashier: String?,
    val customer: String?,
    val items: List<TransactionItemDto>
)
data class StatusRequest(val status: String)
data class DashboardLowStockDto(val id: Long, val code: String, val name: String, val stock: Int)
data class DashboardDailyDto(val date: String, val total: Double, val transactions: Int)
data class DashboardDto(
    val omzetHariIni: Double,
    val jumlahTransaksi: Int,
    val totalProduk: Int,
    val lowStock: List<DashboardLowStockDto>,
    val daily: List<DashboardDailyDto>
)
data class SalesSummaryDto(val transactionCount: Int, val totalSales: Double)
data class SalesReportDto(
    val from: String,
    val to: String,
    val summary: SalesSummaryDto,
    val daily: List<DashboardDailyDto>
)
data class SupplierDto(val id: Long, val name: String, val phone: String?, val product: String?)
data class SupplierRequest(val name: String, val phone: String?, val product: String?)

interface ApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/categories")
    suspend fun categories(@Header("Authorization") token: String): Response<List<CategoryDto>>

    @POST("api/categories")
    suspend fun createCategory(
        @Header("Authorization") token: String,
        @Body request: CategoryRequest
    ): Response<CategoryDto>

    @PUT("api/categories/{id}")
    suspend fun updateCategory(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: CategoryRequest
    ): Response<Unit>

    @DELETE("api/categories/{id}")
    suspend fun deleteCategory(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Response<Unit>

    @GET("api/profile")
    suspend fun profile(@Header("Authorization") token: String): Response<ProfileDto>

    @PUT("api/profile")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: ProfileUpdateRequest
    ): Response<ProfileDto>

    @GET("api/customers")
    suspend fun customers(@Header("Authorization") token: String): Response<List<CustomerDto>>

    @POST("api/customers")
    suspend fun createCustomer(
        @Header("Authorization") token: String,
        @Body request: CustomerRequest
    ): Response<CustomerDto>

    @GET("api/products")
    suspend fun products(@Header("Authorization") token: String): Response<List<ProductDto>>

    @POST("api/products")
    suspend fun createProduct(
        @Header("Authorization") token: String,
        @Body request: ProductRequest
    ): Response<ProductMutationResponse>

    @PUT("api/products/{id}")
    suspend fun updateProduct(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: ProductRequest
    ): Response<Unit>

    @DELETE("api/products/{id}")
    suspend fun deleteProduct(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Response<Unit>

    @POST("api/products/{id}/stock")
    suspend fun addStock(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: StockRequest
    ): Response<Unit>

    @GET("api/employees")
    suspend fun employees(@Header("Authorization") token: String): Response<List<EmployeeDto>>

    @POST("api/employees")
    suspend fun createEmployee(
        @Header("Authorization") token: String,
        @Body request: EmployeeRequest
    ): Response<EmployeeResponse>

    @PUT("api/employees/{id}")
    suspend fun updateEmployee(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: EmployeeUpdateRequest
    ): Response<EmployeeDto>

    @DELETE("api/employees/{id}")
    suspend fun deleteEmployee(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Response<Unit>

    @POST("api/transactions")
    suspend fun createTransaction(
        @Header("Authorization") token: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: TransactionRequest
    ): Response<TransactionResponse>

    @GET("api/expenses")
    suspend fun expenses(@Header("Authorization") token: String): Response<List<ExpenseDto>>

    @POST("api/expenses")
    suspend fun createExpense(
        @Header("Authorization") token: String,
        @Body request: ExpenseRequest
    ): Response<ExpenseDto>

    @GET("api/stock-movements")
    suspend fun stockMovements(
        @Header("Authorization") token: String,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<List<StockMovementDto>>

    @GET("api/dashboard")
    suspend fun dashboard(@Header("Authorization") token: String): Response<DashboardDto>

    @GET("api/reports/sales")
    suspend fun salesReport(
        @Header("Authorization") token: String,
        @Query("from") from: String,
        @Query("to") to: String
    ): Response<SalesReportDto>

    @GET("api/suppliers")
    suspend fun suppliers(@Header("Authorization") token: String): Response<List<SupplierDto>>

    @POST("api/suppliers")
    suspend fun createSupplier(
        @Header("Authorization") token: String,
        @Body request: SupplierRequest
    ): Response<SupplierDto>

    @PUT("api/suppliers/{id}")
    suspend fun updateSupplier(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: SupplierRequest
    ): Response<Unit>

    @DELETE("api/suppliers/{id}")
    suspend fun deleteSupplier(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Response<Unit>

    @GET("api/transactions")
    suspend fun transactions(
        @Header("Authorization") token: String,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<List<TransactionListDto>>

    @GET("api/transactions/{id}/receipt")
    suspend fun transactionDetail(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Response<TransactionDetailDto>

    @PUT("api/transactions/{id}/status")
    suspend fun updateTransactionStatus(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: StatusRequest
    ): Response<Unit>
}
