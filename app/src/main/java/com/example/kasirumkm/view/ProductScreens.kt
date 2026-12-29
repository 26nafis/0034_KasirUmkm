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
import com.example.kasirumkm.repositori.CategoryDto
import com.example.kasirumkm.repositori.CategoryStore
import com.example.kasirumkm.repositori.ProductRequest
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.example.kasirumkm.ui.theme.BorderGray
import com.example.kasirumkm.ui.theme.CrudAlertDialog
import com.example.kasirumkm.ui.theme.CrudAlertState
import com.example.kasirumkm.ui.theme.DarkText
import com.example.kasirumkm.ui.theme.IndomaretBlue
import com.example.kasirumkm.ui.theme.IndomaretBlueSoft
import com.example.kasirumkm.ui.theme.IndomaretFormDialog
import com.example.kasirumkm.ui.theme.IndomaretRed
import com.example.kasirumkm.ui.theme.IndomaretStripeBar
import com.example.kasirumkm.ui.theme.IndomaretYellow
import com.example.kasirumkm.ui.theme.IndomaretYellowSoft
import com.example.kasirumkm.ui.theme.PrimaryBlue
import com.example.kasirumkm.ui.theme.SecondaryText
import com.example.kasirumkm.ui.theme.SuccessGreen
import com.example.kasirumkm.ui.theme.SurfaceGray
import com.example.kasirumkm.ui.theme.parseCrudError
import java.util.Locale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.launch

private fun formatProductRupiah(value: Long): String =
    "Rp" + String.format(Locale.US, "%,d", value).replace(',', '.')

val sampleProducts = mutableStateListOf(
    Product("1", "Kopi Susu Gula Aren", "MNM-001", "Minuman", 15000, 48),
    Product("2", "Es Teh Manis", "MNM-002", "Minuman", 5000, 80),
    Product("3", "Nasi Goreng", "MKN-001", "Makanan", 15000, 4),
    Product("4", "Keripik Singkong", "SNK-001", "Snack", 7000, 3),
    Product("5", "Americano", "MNM-003", "Minuman", 12000, 40)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    user: User,
    token: String? = null,
    onAdd: () -> Unit
) {
    var apiProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
    var apiCategories by remember { mutableStateOf<List<CategoryDto>>(emptyList()) }
    LaunchedEffect(token) {
        if (token != null) {
            apiProducts = runCatching { com.example.kasirumkm.repositori.ApiClient.service.products("Bearer $token") }.getOrNull()?.body().orEmpty().map { dto ->
                Product(dto.id.toString(), dto.name, dto.code, dto.category ?: "Tanpa kategori", dto.price.toLong(), dto.stock, dto.photoUrl)
            }
            val catRes = runCatching { com.example.kasirumkm.repositori.ApiClient.service.categories("Bearer $token") }.getOrNull()
            if (catRes?.isSuccessful == true) {
                apiCategories = catRes.body().orEmpty()
                if (apiCategories.isNotEmpty()) {
                    CategoryStore.categories.clear()
                    CategoryStore.categories.addAll(apiCategories.map { it.name })
                }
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
    var editProduct by remember { mutableStateOf<Product?>(null) }
    var editCode by remember { mutableStateOf("") }
    var editName by remember { mutableStateOf("") }
    var editPrice by remember { mutableStateOf("") }
    var editCategoryId by remember { mutableStateOf<Long?>(null) }
    var editCategoryName by remember { mutableStateOf("Tanpa kategori") }
    var editCategoryExpanded by remember { mutableStateOf(false) }
    var editError by remember { mutableStateOf<String?>(null) }
    var deleteProduct by remember { mutableStateOf<Product?>(null) }
    var stockInput by remember { mutableStateOf("") }
    var stockPhotoPayload by remember { mutableStateOf<String?>(null) }
    var stockPhotoBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var stockError by remember { mutableStateOf<String?>(null) }
    var deleteError by remember { mutableStateOf<String?>(null) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val stockPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val bmp = decodeScaledBitmapFromUri(context, uri, 256)
            if (bmp != null) {
                stockPhotoBitmap = bmp
                stockPhotoPayload = encodeBitmapToDataUrl(bmp)
                stockError = null
            } else {
                stockError = "Gagal membaca foto produk"
            }
        }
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
                Column {
                    Text(
                        "Produk",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        if (isOwner) "Kelola katalog, harga, & stok" else "Mode Kasir • Lihat katalog",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Surface(
                    color = IndomaretYellow,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${filtered.size} Produk",
                        color = DarkText,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
            IndomaretStripeBar(bandHeight = 4.dp)
            Spacer(Modifier.height(12.dp))
            deleteError?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFDECEC)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        msg,
                        color = IndomaretRed,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                placeholder = { Text("Cari nama atau kode produk...") },
                leadingIcon = { Icon(Icons.Default.Search, "Cari", tint = SecondaryText) },
                singleLine = true
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach {
                    FilterChip(
                        selected = category == it,
                        onClick = { category = it },
                        label = { Text(it, fontWeight = if (category == it) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IndomaretBlue,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White
                        )
                    )
                }
            }
            if (filtered.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Inventory2, contentDescription = null, tint = SecondaryText, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Produk tidak ditemukan", fontWeight = FontWeight.SemiBold, color = DarkText)
                        Text("Ubah kata kunci pencarian atau tambah produk baru.", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { product ->
                        ProductRow(
                            product = product,
                            onAddStock = {
                                selectedProduct = product
                                stockInput = ""
                            },
                            onEdit = {
                                if (isOwner) {
                                    editProduct = product
                                    editCode = product.code
                                    editName = product.name
                                    editPrice = product.price.toString()
                                    val matchedCategory = apiCategories.find { it.name.equals(product.category, ignoreCase = true) }
                                    editCategoryId = matchedCategory?.id
                                    editCategoryName = matchedCategory?.name ?: "Tanpa kategori"
                                    editError = null
                                }
                            },
                            onDelete = { if (isOwner) deleteProduct = product },
                            showManagementActions = isOwner
                        )
                    }
                }
            }
        }
    }

    editProduct?.let { product ->
        IndomaretFormDialog(
            title = "Ubah Produk",
            subtitle = "Perbarui informasi produk",
            confirmText = "SIMPAN",
            onDismiss = { editProduct = null },
            onConfirm = {
                val trimmedCode = editCode.trim()
                val trimmedName = editName.trim()
                val parsedPrice = editPrice.toDoubleOrNull() ?: 0.0
                if (trimmedCode.isBlank() || trimmedName.isBlank() || parsedPrice <= 0.0) {
                    editError = "Kode, nama, dan harga (> 0) wajib diisi"
                    alertState = CrudAlertState("Validasi Gagal", "Kode, nama, dan harga (> 0) wajib diisi.", isError = true)
                    return@IndomaretFormDialog
                }
                val t = token
                if (t == null) {
                    editError = "Sesi login tidak tersedia"
                    alertState = CrudAlertState("Gagal", "Sesi login tidak tersedia.", isError = true)
                    return@IndomaretFormDialog
                }
                scope.launch {
                    val res = runCatching {
                        com.example.kasirumkm.repositori.ApiClient.service.updateProduct(
                            "Bearer $t",
                            product.id.toLong(),
                            ProductRequest(
                                code = trimmedCode,
                                name = trimmedName,
                                categoryId = editCategoryId,
                                price = parsedPrice,
                                stock = product.stock,
                                photoUrl = product.photoUrl
                            )
                        )
                    }.getOrNull()
                    if (res?.isSuccessful == true) {
                        val refreshed = runCatching {
                            com.example.kasirumkm.repositori.ApiClient.service.products("Bearer $t")
                        }.getOrNull()?.body().orEmpty()
                        apiProducts = refreshed.map { dto ->
                            Product(dto.id.toString(), dto.name, dto.code, dto.category ?: "Tanpa kategori", dto.price.toLong(), dto.stock, dto.photoUrl)
                        }
                        editError = null
                        editProduct = null
                        alertState = CrudAlertState("Berhasil", "Produk \"$trimmedName\" berhasil diperbarui.")
                    } else {
                        val msg = parseCrudError(res?.errorBody()?.string(), "Gagal mengubah produk.")
                        editError = msg
                        alertState = CrudAlertState("Gagal Mengubah", msg, isError = true)
                    }
                }
            }
        ) {
            OutlinedTextField(
                value = editCode,
                onValueChange = { editCode = it },
                label = { Text("Kode Produk") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = editName,
                onValueChange = { editName = it },
                label = { Text("Nama Produk") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = editPrice,
                onValueChange = { editPrice = it.filter(Char::isDigit) },
                label = { Text("Harga (Rp)") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            ExposedDropdownMenuBox(
                expanded = editCategoryExpanded,
                onExpandedChange = { editCategoryExpanded = !editCategoryExpanded }
            ) {
                OutlinedTextField(
                    value = editCategoryName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Kategori") },
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = editCategoryExpanded)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    singleLine = true
                )
                ExposedDropdownMenu(
                    expanded = editCategoryExpanded,
                    onDismissRequest = { editCategoryExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Tanpa kategori") },
                        onClick = {
                            editCategoryId = null
                            editCategoryName = "Tanpa kategori"
                            editCategoryExpanded = false
                        }
                    )
                    apiCategories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.name) },
                            onClick = {
                                editCategoryId = cat.id
                                editCategoryName = cat.name
                                editCategoryExpanded = false
                            }
                        )
                    }
                }
            }
        }
    }

    deleteProduct?.let { product ->
        IndomaretFormDialog(
            title = "Hapus Produk",
            subtitle = "Tindakan ini tidak dapat dibatalkan",
            confirmText = "HAPUS",
            isDestructive = true,
            onDismiss = { deleteProduct = null },
            onConfirm = {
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
                            alertState = CrudAlertState("Berhasil", "Produk \"${product.name}\" berhasil dihapus.")
                        } else {
                            val msg = parseCrudError(res?.errorBody()?.string(), "Produk tidak dapat dihapus (kemungkinan sudah dipakai transaksi).")
                            deleteError = msg
                            alertState = CrudAlertState("Gagal Menghapus", msg, isError = true)
                        }
                    }
                }
            }
        ) {
            Text(
                text = "Yakin ingin menghapus produk \"${product.name}\"?",
                style = MaterialTheme.typography.bodyMedium,
                color = DarkText
            )
        }
    }

    selectedProduct?.let { product ->
        IndomaretFormDialog(
            title = "Tambah Stok & Foto",
            subtitle = "${product.name} • Stok saat ini: ${product.stock}",
            confirmText = "TAMBAH",
            onDismiss = { selectedProduct = null },
            onConfirm = {
                val amount = stockInput.toIntOrNull() ?: 0
                if (amount <= 0 && stockPhotoPayload == null) {
                    stockError = "Isi jumlah stok atau pilih foto"
                    alertState = CrudAlertState("Validasi Gagal", "Isi jumlah stok atau pilih foto produk.", isError = true)
                } else if (token == null) {
                    stockError = "Sesi login tidak tersedia"
                    alertState = CrudAlertState("Gagal", "Sesi login tidak tersedia.", isError = true)
                } else {
                    scope.launch {
                        val result = runCatching {
                            com.example.kasirumkm.repositori.ApiClient.service.addStock(
                                "Bearer $token", product.id.toLong(), com.example.kasirumkm.repositori.StockRequest(amount, stockPhotoPayload)
                            )
                        }.getOrNull()
                        if (result?.isSuccessful == true) {
                            val refreshed = runCatching { com.example.kasirumkm.repositori.ApiClient.service.products("Bearer $token") }.getOrNull()?.body().orEmpty()
                            apiProducts = refreshed.map { dto -> Product(dto.id.toString(), dto.name, dto.code, dto.category ?: "Tanpa kategori", dto.price.toLong(), dto.stock, dto.photoUrl) }
                            val savedPhoto = stockPhotoPayload != null
                            stockPhotoPayload = null
                            stockPhotoBitmap = null
                            stockError = null
                            selectedProduct = null
                            val detailMsg = when {
                                amount > 0 && savedPhoto -> "Stok (+$amount) dan foto produk \"${product.name}\" berhasil diperbarui."
                                amount > 0 -> "Stok produk \"${product.name}\" berhasil ditambah sebanyak $amount."
                                else -> "Foto produk \"${product.name}\" berhasil diperbarui."
                            }
                            alertState = CrudAlertState("Berhasil", detailMsg)
                        } else {
                            val msg = parseCrudError(result?.errorBody()?.string(), "Gagal menyimpan stok/foto. Periksa koneksi dan hak akses Owner.")
                            stockError = msg
                            alertState = CrudAlertState("Gagal Menyimpan", msg, isError = true)
                        }
                    }
                }
            }
        ) {
            if (stockPhotoBitmap != null) {
                Image(
                    bitmap = stockPhotoBitmap!!.asImageBitmap(),
                    contentDescription = "Foto produk",
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    contentScale = ContentScale.Crop
                )
            }
            OutlinedButton(
                onClick = { stockPhotoPicker.launch("image/*") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Image, contentDescription = null, tint = IndomaretBlue)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (stockPhotoPayload == null) "Pilih / Ganti Foto Produk" else "Foto Dipilih",
                    color = IndomaretBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
            OutlinedTextField(
                value = stockInput,
                onValueChange = { stockInput = it.filter(Char::isDigit) },
                label = { Text("Jumlah Tambahan Stok") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Kosongkan jumlah jika hanya ingin mengganti foto produk.",
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )
        }
    }

    CrudAlertDialog(alert = alertState, onDismiss = { alertState = null })
}

@Composable
private fun ProductRow(
    product: Product,
    onAddStock: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    showManagementActions: Boolean
) {
    val context = LocalContext.current
    val bitmap = remember(product.photoUrl) {
        decodeProfilePhoto(context, product.photoUrl)
    }
    val stockColor = when {
        product.stock <= 0 -> IndomaretRed
        product.stock <= 5 -> Color(0xFFB45309)
        else -> SuccessGreen
    }
    val stockBg = when {
        product.stock <= 0 -> Color(0xFFFDECEC)
        product.stock <= 5 -> IndomaretYellowSoft
        else -> Color(0xFFE7F6EC)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(IndomaretBlueSoft),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Foto ${product.name}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            Icons.Default.Inventory2,
                            contentDescription = null,
                            tint = IndomaretBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${product.code} • ${product.category}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatProductRupiah(product.price),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = IndomaretBlue
                        )
                        Surface(
                            color = stockBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (product.stock > 0) "Stok ${product.stock}" else "Stok Habis",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = stockColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            if (showManagementActions) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = BorderGray)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAddStock,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IndomaretBlue,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(38.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Stok", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = IndomaretBlue, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ubah", fontSize = 12.sp, color = IndomaretBlue, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onDelete,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = IndomaretRed
                        )
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Hapus", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

