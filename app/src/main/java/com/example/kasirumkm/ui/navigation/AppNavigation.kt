package com.example.kasirumkm.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import com.example.kasirumkm.room.User
import com.example.kasirumkm.repositori.TransactionStore
import com.example.kasirumkm.ui.theme.IndomaretBlue
import com.example.kasirumkm.ui.theme.IndomaretYellow
import com.example.kasirumkm.ui.theme.SecondaryText
import com.example.kasirumkm.view.*
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.TransactionItemRequest
import com.example.kasirumkm.repositori.TransactionRequest
import kotlinx.coroutines.launch

enum class Route(val value: String) {
    Login("login"), Home("home"),
    Products("products"), ProductForm("product_form"),
    Cashier("cashier"), Transactions("transactions"),
    More("more"), Receipts("receipts"), ReceiptDetail("receipt_detail"), Customers("customers"),
    AddCustomer("add_customer"), Categories("categories"), Suppliers("suppliers"),
    SalesReport("sales_report"), Employees("employees"), Profile("profile"),
    ChangePassword("change_password"), Expense("expense"), StockMovements("stock_movements")
 }

data class BottomItem(
    val route: Route,
    val label: String,
    val icon: ImageVector
)

@Composable
fun AppNavigation(
    authToken: String?,
    user: User?,
    onLogin: suspend (String, String) -> Result<Unit>,
    onLogout: () -> Unit
) {
    val nav = rememberNavController()
    val transactionScope = rememberCoroutineScope()
    val entry by nav.currentBackStackEntryAsState()
    val current = entry?.destination?.route
    LaunchedEffect(user) {
        if (user != null && current == Route.Login.value) {
            nav.navigate(Route.Home.value) {
                popUpTo(Route.Login.value) { inclusive = true }
            }
        }
    }
    val bottom = listOf(
        BottomItem(Route.Home, "Beranda", Icons.Default.Home),
        BottomItem(Route.Products, "Produk", Icons.Default.Inventory),
        BottomItem(Route.Cashier, "Kasir", Icons.Default.ShoppingCart),
        BottomItem(Route.Transactions, "Transaksi", Icons.AutoMirrored.Filled.ReceiptLong),
        BottomItem(Route.More, "Lainnya", Icons.Default.MoreHoriz)
    )
    val showBottom = user != null && bottom.any { it.route.value == current }
    Scaffold(
        bottomBar = {
            if (showBottom) {
                NavigationBar(containerColor = Color.White, tonalElevation = 4.dp) {
                    bottom.forEach { item ->
                        NavigationBarItem(
                            selected = current == item.route.value,
                            onClick = {
                                nav.navigate(item.route.value) {
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, item.label) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = IndomaretBlue,
                                selectedTextColor = IndomaretBlue,
                                indicatorColor = IndomaretYellow,
                                unselectedIconColor = SecondaryText,
                                unselectedTextColor = SecondaryText
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = nav,
            modifier = Modifier.padding(innerPadding),
            startDestination = if (user == null) {
                Route.Login.value
            } else {
                Route.Home.value
            }
        ) {
            composable(Route.Login.value) {
                LoginScreen(
                    onLogin = { email, password ->
                        val result = onLogin(email, password)
                        if (result.isSuccess) {
                            nav.navigate(Route.Home.value) {
                                popUpTo(Route.Login.value) { inclusive = true }
                            }
                        }
                        result
                    }
                )
            }
            composable(Route.Home.value) {
                DashboardScreen(user ?: return@composable, authToken)
            }
            composable(Route.Products.value) {
                ProductListScreen(
                                    user = user ?: return@composable,
                                    token = authToken,
                                    onAdd = { nav.navigate(Route.ProductForm.value) }
                )
            }
            composable(Route.ProductForm.value) {
                ProductFormScreen(token = authToken, onBack = { nav.popBackStack() })
            }
            composable(Route.Cashier.value) {
                CashierScreen(
                    token = authToken,
                    onPayment = { cart, paymentMethod, customerId, onSuccess, showError ->
                        val token = authToken
                        if (token == null) {
                            showError("Sesi login tidak tersedia")
                        } else {
                            transactionScope.launch {
                                val ids = cart.map { it.product.id.toLongOrNull() ?: 0L }
                                if (ids.any { it <= 0L }) {
                                    showError("ID produk tidak valid. Muat ulang produk dari database.")
                                    return@launch
                                }
                                val request = TransactionRequest(
                                    items = cart.map { item -> TransactionItemRequest(item.product.id.toLong(), item.quantity) },
                                    customerId = customerId,
                                    paymentMethod = paymentMethod
                                )
                                val response = runCatching { ApiClient.service.createTransaction("Bearer $token", "android-${System.currentTimeMillis()}", request) }.getOrNull()
                                if (response?.isSuccessful == true) {
                                    val body = response.body()
                                    onSuccess(body?.id ?: 0L, body?.number ?: "-")
                                } else {
                                    showError(response?.errorBody()?.string() ?: "API tidak dapat membuat transaksi")
                                }
                            }
                        }
                    },
                    onOpenReceipt = { id ->
                        nav.navigate("${Route.ReceiptDetail.value}/$id")
                    }
                )
            }
            composable(Route.Transactions.value) {
                TransactionScreen(token = authToken) { number ->
                                    nav.navigate("${Route.ReceiptDetail.value}/$number")
                                }
            }
            composable("${Route.ReceiptDetail.value}/{number}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("number")?.toLongOrNull() ?: 0L
                TransactionDetailScreen(
                    token = authToken,
                    id = id,
                    onBack = { nav.popBackStack() }
                )
            }
            composable(Route.ReceiptDetail.value) {
                ReceiptScreen(
                    receipt = TransactionStore.lastReceipt,
                    onBack = { nav.popBackStack() },
                    onNewTransaction = {
                        nav.navigate(Route.Cashier.value) {
                            popUpTo(Route.Cashier.value) { inclusive = true }
                        }
                    }
                )
            }
            composable(Route.More.value) {
                MoreScreen(
                    user = user ?: return@composable,
                    token = authToken,
                    onReceipts = { nav.navigate(Route.Receipts.value) },
                    onCustomers = { nav.navigate(Route.Customers.value) },
                    onCategories = { nav.navigate(Route.Categories.value) },
                    onSuppliers = { nav.navigate(Route.Suppliers.value) },
                    onSalesReport = { nav.navigate(Route.SalesReport.value) },
                    onExpenses = { nav.navigate(Route.Expense.value) },
                    onStockMovements = { nav.navigate(Route.StockMovements.value) },
                    onEmployees = { nav.navigate(Route.Employees.value) },
                    onProfile = { nav.navigate(Route.Profile.value) },
                    onLogout = {
                        onLogout()
                        nav.navigate(Route.Login.value) { popUpTo(0) }
                    }
                )
            }
            composable(Route.Receipts.value) {
                ReceiptHistoryScreen(
                    token = authToken,
                    onBack = { nav.popBackStack() },
                    onOpenReceipt = { id -> nav.navigate("${Route.ReceiptDetail.value}/$id") }
                )
            }
            composable(Route.Customers.value) {
                CustomerScreen(token = authToken, onBack = { nav.popBackStack() }) {
                    nav.navigate(Route.AddCustomer.value)
                }
            }
            composable(Route.AddCustomer.value) {
                AddCustomerScreen(token = authToken, onBack = { nav.popBackStack() }) {
                    nav.popBackStack()
                }
            }
            composable(Route.Categories.value) { CategoryScreen(token = authToken) { nav.popBackStack() } }
            composable(Route.Suppliers.value) { SupplierScreen(token = authToken) { nav.popBackStack() } }
            composable(Route.SalesReport.value) { SalesReportScreen(authToken) { nav.popBackStack() } }
            composable(Route.Employees.value) {
                EmployeeScreen(
                    token = authToken,
                    onBack = { nav.popBackStack() }
                )
            }
            composable(Route.Profile.value) {
                ProfileScreen(
                    user = user,
                    token = authToken,
                    onBack = { nav.popBackStack() },
                    onChangePassword = { nav.navigate(Route.ChangePassword.value) }
                )
            }
            composable(Route.ChangePassword.value) { ChangePasswordScreen({ nav.popBackStack() }) { nav.popBackStack() } }
            composable(Route.Expense.value) { ExpenseScreen(authToken) { nav.popBackStack() } }
            composable(Route.StockMovements.value) { StockMovementScreen(authToken) { nav.popBackStack() } }
        }
    }
}
