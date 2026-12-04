package com.example.kasirumkm.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.room.CartItem
import com.example.kasirumkm.room.Product
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.CategoryStore
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

@Composable
fun CashierScreen(token: String? = null, onPayment: (List<CartItem>, () -> Unit, (String) -> Unit) -> Unit) {
    var cart by remember { mutableStateOf(listOf<CartItem>()) }
    var stockWarning by remember { mutableStateOf<String?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var paymentError by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val categories = listOf("Semua") + CategoryStore.categories
    LaunchedEffect(token) {
        if (token != null) {
            val result = runCatching { ApiClient.service.products("Bearer $token") }
            val response = result.getOrNull()
            if (response?.isSuccessful == true) {
                products = response.body().orEmpty().map { dto ->
                    Product(dto.id.toString(), dto.name, dto.code, dto.category ?: "Tanpa kategori", dto.price.toLong(), dto.stock)
                }
                loadError = null
            } else {
                loadError = response?.errorBody()?.string() ?: result.exceptionOrNull()?.message ?: "Produk gagal dimuat"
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

    fun addToCart(product: com.example.kasirumkm.room.Product) {
        val existing = cart.find { it.product.id == product.id }
        val currentQuantity = existing?.quantity ?: 0
        if (currentQuantity >= product.stock) {
            stockWarning = "Stok ${product.name} hanya tersedia ${product.stock} unit. Pesanan tidak dapat ditambah lagi."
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
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .navigationBarsPadding()
    ) {
        Text("Kasir", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(
            "Pilih barang untuk dimasukkan ke keranjang",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Cari nama / kode produk...") },
            singleLine = true
        )
        Spacer(Modifier.height(8.dp))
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
                Text("Gagal memuat produk: $message", color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
            }
            Spacer(Modifier.height(8.dp))
        }
        paymentError?.let { message ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), modifier = Modifier.fillMaxWidth()) {
                Text("Transaksi gagal: $message", color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
            }
            Spacer(Modifier.height(8.dp))
        }
        stockWarning?.let { message ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "⚠ $message",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
        }
        LazyVerticalGrid(
            GridCells.Fixed(2),
            Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredProducts) { product ->
                Card(onClick = { if (product.stock > 0) addToCart(product) }) {
                    Column(Modifier.padding(16.dp)) {
                        Text(product.name, maxLines = 2)
                        Text("Rp${product.price}")
                        Text(
                            if (product.stock > 0) "Tersedia: ${product.stock} stok" else "Stok habis",
                            color = if (product.stock > 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = { addToCart(product) },
                            enabled = product.stock > 0
                        ) { Text(if (product.stock > 0) "TAMBAH" else "HABIS") }
                    }
                }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Keranjang (${cart.sumOf { it.quantity }} barang)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                if (cart.isEmpty()) {
                    Text(
                        "Belum ada barang dipilih",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 180.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(cart) { item ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.product.name, maxLines = 1)
                                    Text("Rp${item.product.price} × ${item.quantity}")
                                }
                                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    OutlinedButton(onClick = { changeQuantity(item.product.id, -1) }) { Text("−") }
                                    Spacer(Modifier.width(4.dp))
                                    Text(item.quantity.toString())
                                    Spacer(Modifier.width(4.dp))
                                    OutlinedButton(onClick = { changeQuantity(item.product.id, 1) }) { Text("+") }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("TOTAL Rp$total", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        paymentError = null
                        onPayment(cart, { cart = emptyList() }, { paymentError = it })
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    enabled = cart.isNotEmpty()
                ) { Text("BUAT TRANSAKSI") }
            }
        }
    }
}
