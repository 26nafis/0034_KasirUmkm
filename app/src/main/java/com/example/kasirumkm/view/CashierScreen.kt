package com.example.kasirumkm.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.CategoryStore
import com.example.kasirumkm.repositori.CustomerDto
import com.example.kasirumkm.room.CartItem
import com.example.kasirumkm.room.Product
import com.example.kasirumkm.ui.theme.*
import java.util.Locale

private fun formatCashierRupiah(value: Long): String =
    "Rp" + String.format(Locale.US, "%,d", value).replace(',', '.')

private val PAYMENT_METHODS = listOf("TUNAI", "QRIS", "DEBIT", "TRANSFER")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierScreen(
    token: String? = null,
    onPayment: (List<CartItem>, String, Long?, (Long, String) -> Unit, (String) -> Unit) -> Unit,
    onOpenReceipt: (Long) -> Unit = {}
) {
    val context = LocalContext.current
    var cart by remember { mutableStateOf(listOf<CartItem>()) }
    var showCartSheet by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var selectedPaymentMethod by remember { mutableStateOf("TUNAI") }
    var selectedCustomer by remember { mutableStateOf<CustomerDto?>(null) }
    var customerMenuExpanded by remember { mutableStateOf(false) }
    var customers by remember { mutableStateOf<List<CustomerDto>>(emptyList()) }
    var stockWarning by remember { mutableStateOf<String?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var paymentError by remember { mutableStateOf<String?>(null) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }
    var pendingReceiptId by remember { mutableStateOf<Long?>(null) }
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    val categories = listOf("Semua") + CategoryStore.categories

    LaunchedEffect(token) {
        if (token != null) {
            val result = runCatching { ApiClient.service.products("Bearer $token") }
            val response = result.getOrNull()
            if (response?.isSuccessful == true) {
                products = response.body().orEmpty().map { dto ->
                    Product(
                        dto.id.toString(),
                        dto.name,
                        dto.code,
                        dto.category ?: "Tanpa kategori",
                        dto.price.toLong(),
                        dto.stock,
                        dto.photoUrl
                    )
                }
                loadError = null
            } else {
                loadError = response?.errorBody()?.string()
                    ?: result.exceptionOrNull()?.message
                    ?: "Produk gagal dimuat"
            }
            val customerRes = runCatching { ApiClient.service.customers("Bearer $token") }.getOrNull()
            if (customerRes?.isSuccessful == true) {
                customers = customerRes.body().orEmpty()
            }
        } else {
            loadError = "Sesi login tidak tersedia"
        }
    }

    val filteredProducts = products.filter { product ->
        (product.name.contains(search, ignoreCase = true) || product.code.contains(search, ignoreCase = true)) &&
            (selectedCategory == "Semua" || product.category == selectedCategory)
    }
    val total = cart.sumOf { it.product.price * it.quantity }
    val totalItems = cart.sumOf { it.quantity }

    fun addToCart(product: Product) {
        val existing = cart.find { it.product.id == product.id }
        val currentQuantity = existing?.quantity ?: 0
        if (currentQuantity >= product.stock) {
            stockWarning = "Stok ${product.name} hanya tersedia ${product.stock} unit."
            return
        }
        stockWarning = null
        cart = if (existing == null) {
            cart + CartItem(product, 1)
        } else {
            cart.map {
                if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it
            }
        }
    }

    fun changeQuantity(productId: String, change: Int) {
        val item = cart.find { it.product.id == productId }
        if (item != null && change > 0 && item.quantity >= item.product.stock) {
            stockWarning = "Stok ${item.product.name} hanya tersedia ${item.product.stock} unit."
            return
        }
        stockWarning = null
        cart = cart.mapNotNull {
            if (it.product.id != productId) it
            else {
                val newQuantity = it.quantity + change
                if (newQuantity > 0) it.copy(quantity = newQuantity) else null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceGray)
    ) {
        // Header Biru Indomaret + Pita Merah-Kuning
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(IndomaretBlue)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Kasir",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { showCartSheet = !showCartSheet }) {
                BadgedBox(
                    badge = {
                        if (totalItems > 0) {
                            Badge(containerColor = IndomaretYellow, contentColor = DarkText) {
                                Text(totalItems.toString(), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Keranjang", tint = Color.White)
                }
            }
        }
        IndomaretStripeBar(bandHeight = 4.dp)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari", tint = SecondaryText) },
                placeholder = { Text("Cari produk...") },
                singleLine = true
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category, fontSize = 12.sp) }
                    )
                }
            }

            loadError?.let { message ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), modifier = Modifier.fillMaxWidth()) {
                    Text("Gagal memuat produk: $message", color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(10.dp))
                }
            }
            paymentError?.let { message ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), modifier = Modifier.fillMaxWidth()) {
                    Text("Transaksi gagal: $message", color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(10.dp))
                }
            }
            stockWarning?.let { message ->
                Card(colors = CardDefaults.cardColors(containerColor = IndomaretYellowSoft), modifier = Modifier.fillMaxWidth()) {
                    Text(message, color = DarkText, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
                }
            }

            if (showCartSheet && cart.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .heightIn(max = 150.dp)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(cart) { item ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.product.name, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${formatCashierRupiah(item.product.price)} × ${item.quantity}", color = SecondaryText, style = MaterialTheme.typography.bodySmall)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedButton(onClick = { changeQuantity(item.product.id, -1) }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("−") }
                                    Text(item.quantity.toString(), modifier = Modifier.padding(horizontal = 8.dp), fontWeight = FontWeight.Bold)
                                    OutlinedButton(onClick = { changeQuantity(item.product.id, 1) }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("+") }
                                }
                            }
                        }
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredProducts) { product ->
                    val inCartQty = cart.find { it.product.id == product.id }?.quantity ?: 0
                    val bmp = remember(product.photoUrl) { decodeProfilePhoto(context, product.photoUrl) }
                    Card(
                        onClick = { if (product.stock > 0) addToCart(product) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(84.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(IndomaretBlueSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = product.name,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Inventory2,
                                        contentDescription = null,
                                        tint = IndomaretBlue,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                if (inCartQty > 0) {
                                    Surface(
                                        color = IndomaretYellow,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                    ) {
                                        Text(
                                            "${inCartQty}x",
                                            color = DarkText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                product.name,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkText
                            )
                            Text(
                                if (product.stock > 0) "Stok: ${product.stock}" else "Stok habis",
                                color = if (product.stock > 0) SecondaryText else IndomaretRed,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    formatCashierRupiah(product.price),
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Surface(
                                    color = if (product.stock > 0) IndomaretBlue else BorderGray,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clickable(enabled = product.stock > 0) { addToCart(product) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = "Tambah",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bilah Checkout Biru Indomaret dengan tombol BAYAR Merah Indomaret
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(IndomaretBlue)
                .clickable(enabled = cart.isNotEmpty()) { showCartSheet = !showCartSheet }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$totalItems Item • Total ${formatCashierRupiah(total)}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                if (cart.isNotEmpty()) {
                    Text(
                        text = if (showCartSheet) "Ketuk untuk tutup rincian" else "Ketuk untuk ubah keranjang",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Button(
                onClick = {
                    paymentError = null
                    showCheckoutDialog = true
                },
                enabled = cart.isNotEmpty(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = IndomaretRed,
                    contentColor = Color.White,
                    disabledContainerColor = IndomaretRed.copy(alpha = 0.45f)
                )
            ) {
                Text("BAYAR", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showCheckoutDialog && cart.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { showCheckoutDialog = false },
            title = { Text("Konfirmasi Pembayaran", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "$totalItems item • Total ${formatCashierRupiah(total)}",
                        fontWeight = FontWeight.Bold,
                        color = IndomaretBlue,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Metode Pembayaran",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PAYMENT_METHODS.forEach { method ->
                            FilterChip(
                                selected = selectedPaymentMethod == method,
                                onClick = { selectedPaymentMethod = method },
                                label = { Text(method, fontSize = 12.sp) }
                            )
                        }
                    }
                    Text(
                        text = "Pelanggan (Opsional)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    ExposedDropdownMenuBox(
                        expanded = customerMenuExpanded,
                        onExpandedChange = { customerMenuExpanded = !customerMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCustomer?.name ?: "Umum (Tanpa Pelanggan)",
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = customerMenuExpanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = customerMenuExpanded,
                            onDismissRequest = { customerMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Umum (Tanpa Pelanggan)") },
                                onClick = {
                                    selectedCustomer = null
                                    customerMenuExpanded = false
                                }
                            )
                            customers.forEach { customer ->
                                DropdownMenuItem(
                                    text = {
                                        val detail = customer.phone?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
                                        Text("${customer.name}$detail")
                                    },
                                    onClick = {
                                        selectedCustomer = customer
                                        customerMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCheckoutDialog = false
                        paymentError = null
                        val usedMethod = selectedPaymentMethod
                        onPayment(
                            cart,
                            usedMethod,
                            selectedCustomer?.id,
                            { txId, txNumber ->
                                cart = emptyList()
                                showCartSheet = false
                                selectedPaymentMethod = "TUNAI"
                                selectedCustomer = null
                                pendingReceiptId = txId
                                alertState = CrudAlertState(
                                    title = "Transaksi Berhasil",
                                    message = "Pembayaran ($usedMethod) berhasil disimpan.\nNo. Transaksi: $txNumber"
                                )
                            },
                            { err ->
                                val clean = parseCrudError(err, "Transaksi gagal diproses.")
                                paymentError = clean
                                alertState = CrudAlertState("Transaksi Gagal", clean, isError = true)
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IndomaretRed,
                        contentColor = Color.White
                    )
                ) {
                    Text("PROSES BAYAR", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckoutDialog = false }) {
                    Text("BATAL")
                }
            }
        )
    }

    CrudAlertDialog(
        alert = alertState,
        onDismiss = {
            val targetId = pendingReceiptId
            alertState = null
            pendingReceiptId = null
            if (targetId != null && targetId > 0L) {
                onOpenReceipt(targetId)
            }
        }
    )
}
