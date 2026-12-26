package com.example.kasirumkm.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.room.*
import com.example.kasirumkm.repositori.CategoryStore
import com.example.kasirumkm.ui.theme.IndomaretBlue
import com.example.kasirumkm.ui.theme.IndomaretStripeBar
import com.example.kasirumkm.ui.theme.PrimaryBlue
import com.example.kasirumkm.ui.theme.SurfaceGray
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.launch

val sampleProducts = mutableStateListOf(
    Product("1", "Kopi Susu Gula Aren", "MNM-001", "Minuman", 15000, 48),
    Product("2", "Es Teh Manis", "MNM-002", "Minuman", 5000, 80),
    Product("3", "Nasi Goreng", "MKN-001", "Makanan", 15000, 4),
    Product("4", "Keripik Singkong", "SNK-001", "Snack", 7000, 3),
    Product("5", "Americano", "MNM-003", "Minuman", 12000, 40)
)

@Composable
fun ProductListScreen(
    user: User,
    token: String? = null,
    onAdd: () -> Unit
) {
    var apiProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
    LaunchedEffect(token) {
        if (token != null) {
            apiProducts = runCatching { com.example.kasirumkm.repositori.ApiClient.service.products("Bearer $token") }.getOrNull()?.body().orEmpty().map { dto ->
                Product(dto.id.toString(), dto.name, dto.code, dto.category ?: "Tanpa kategori", dto.price.toLong(), dto.stock, dto.photoUrl)
            }
        }
    }
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Semua") }
    val categories = listOf("Semua") + CategoryStore.categories
    val sourceProducts = if (token != null) apiProducts else emptyList()
    val filtered = sourceProducts.filter {
        (it.name.contains(search, true) || it.code.contains(search, true)) &&
            (category == "Semua" || it.category == category)
    }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var deleteProduct by remember { mutableStateOf<Product?>(null) }
    var stockInput by remember { mutableStateOf("") }
    var stockPhotoUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var stockPhotoBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var stockError by remember { mutableStateOf<String?>(null) }
    var deleteError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val stockPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        stockPhotoUri = uri
        stockPhotoBitmap = uri?.let { selected -> runCatching { context.contentResolver.openInputStream(selected)?.use(BitmapFactory::decodeStream) }.getOrNull() }
    }

    val isOwner = user.role == UserRole.OWNER

    Scaffold(
        floatingActionButton = {
            if (isOwner) {
                FloatingActionButton(
                    onClick = onAdd,
                    containerColor = PrimaryBlue,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah produk"
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().background(SurfaceGray)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(IndomaretBlue)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Produk",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (!isOwner) {
                    Text(
                        "Mode Kasir",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            IndomaretStripeBar(bandHeight = 4.dp)
            Spacer(Modifier.height(10.dp))
            deleteError?.let { msg ->
                Text(
                    msg,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = { Text("Cari nama / kode produk...") },
                leadingIcon = { Icon(Icons.Default.Search, "Cari") },
                singleLine = true
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach {
                    FilterChip(
                        selected = category == it,
                        onClick = { category = it },
                        label = { Text(it) }
                    )
                }
            }
            LazyColumn { items(filtered) { product ->
                ProductRow(
                    product = product,
                    onAddStock = {
                        selectedProduct = product
                        stockInput = ""
                    },
                    onDelete = { if (isOwner) deleteProduct = product },
                    showManagementActions = isOwner
                )
            } }
        }
    }

    deleteProduct?.let { product ->
        AlertDialog(
            onDismissRequest = { deleteProduct = null },
            title = { Text("Hapus Produk") },
            text = { Text("Yakin ingin menghapus ${product.name}?") },
            confirmButton = {
                TextButton(onClick = {
                    val t = token
                    if (t == null) {
                        deleteError = "Sesi login tidak tersedia"
                        deleteProduct = null
                    } else {
                        scope.launch {
                            val res = runCatching {
                                com.example.kasirumkm.repositori.ApiClient.service.deleteProduct("Bearer $t", product.id.toLong())
                            }.getOrNull()
                            deleteProduct = null
                            if (res?.isSuccessful == true) {
                                deleteError = null
                                val refreshed = runCatching {
                                    com.example.kasirumkm.repositori.ApiClient.service.products("Bearer $t")
                                }.getOrNull()?.body().orEmpty()
                                apiProducts = refreshed.map { dto ->
                                    Product(dto.id.toString(), dto.name, dto.code, dto.category ?: "Tanpa kategori", dto.price.toLong(), dto.stock, dto.photoUrl)
                                }
                            } else {
                                deleteError = res?.errorBody()?.string() ?: "Produk tidak dapat dihapus (kemungkinan sudah dipakai transaksi)"
                            }
                        }
                    }
                }) { Text("HAPUS", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteProduct = null }) { Text("BATAL") }
            }
        )
    }

    selectedProduct?.let { product ->
        AlertDialog(
            onDismissRequest = { selectedProduct = null },
            title = { Text("Tambah Stok") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(product.name)
                    Text("Stok saat ini: ${product.stock}")
                    if (stockPhotoBitmap != null) {
                        Image(bitmap = stockPhotoBitmap!!.asImageBitmap(), contentDescription = "Foto produk", modifier = Modifier.fillMaxWidth().height(140.dp), contentScale = ContentScale.Crop)
                    }
                    OutlinedButton(onClick = { stockPhotoPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Image, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (stockPhotoUri == null) "Pilih / Ganti Foto Produk" else "Foto Dipilih")
                    }
                    stockError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    OutlinedTextField(
                        value = stockInput,
                        onValueChange = { stockInput = it.filter(Char::isDigit) },
                        label = { Text("Jumlah stok") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amount = stockInput.toIntOrNull() ?: 0
                    if (amount <= 0 && stockPhotoUri == null) {
                        stockError = "Isi jumlah stok atau pilih foto"
                    } else if (token == null) {
                        stockError = "Sesi login tidak tersedia"
                    } else {
                        scope.launch {
                            val result = runCatching {
                                com.example.kasirumkm.repositori.ApiClient.service.addStock(
                                    "Bearer $token", product.id.toLong(), com.example.kasirumkm.repositori.StockRequest(amount, stockPhotoUri?.toString())
                                )
                            }.getOrNull()
                            if (result?.isSuccessful == true) {
                                val refreshed = runCatching { com.example.kasirumkm.repositori.ApiClient.service.products("Bearer $token") }.getOrNull()?.body().orEmpty()
                                apiProducts = refreshed.map { dto -> Product(dto.id.toString(), dto.name, dto.code, dto.category ?: "Tanpa kategori", dto.price.toLong(), dto.stock, dto.photoUrl) }
                                stockPhotoUri = null
                                stockPhotoBitmap = null
                                stockError = null
                                selectedProduct = null
                            } else {
                                stockError = result?.errorBody()?.string()
                                    ?: "Gagal menyimpan stok/foto. Periksa koneksi dan hak akses Owner."
                            }
                        }
                    }
                }) { Text("TAMBAH") }
            },
            dismissButton = {
                TextButton(onClick = { selectedProduct = null }) { Text("BATAL") }
            }
        )
    }
}

@Composable
private fun ProductRow(
    product: Product,
    onAddStock: () -> Unit,
    onDelete: () -> Unit,
    showManagementActions: Boolean
) {
    ListItem(
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                val context = LocalContext.current
                val bitmap = remember(product.photoUrl) {
                    product.photoUrl?.let { url ->
                        runCatching { context.contentResolver.openInputStream(android.net.Uri.parse(url))?.use(BitmapFactory::decodeStream) }.getOrNull()
                    }
                }
                if (bitmap != null) {
                    Image(bitmap = bitmap.asImageBitmap(), contentDescription = "Foto ${product.name}", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Text("IMG")
                }
            }
        },
        headlineContent = { Text(product.name) },
        supportingContent = {
            Text("${product.code} • Stok ${product.stock}")
        },
        trailingContent = {
            Column(horizontalAlignment = Alignment.End) {
                Text("Rp${product.price}")
                if (showManagementActions) {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onAddStock,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Tambah Stok")
                    }
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = onDelete,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        modifier = Modifier.height(36.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Hapus")
                    }
                }
            }
        }
    )
    HorizontalDivider()
}

