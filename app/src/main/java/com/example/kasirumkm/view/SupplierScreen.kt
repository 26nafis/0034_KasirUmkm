package com.example.kasirumkm.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.SupplierDto
import com.example.kasirumkm.repositori.SupplierRequest
import com.example.kasirumkm.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SupplierScreen(token: String? = null, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var suppliers by remember { mutableStateOf<List<SupplierDto>>(emptyList()) }
    var showForm by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<SupplierDto?>(null) }
    var editName by remember { mutableStateOf("") }
    var editPhone by remember { mutableStateOf("") }
    var editProducts by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<SupplierDto?>(null) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var products by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }

    fun reload() {
        val t = token ?: return
        scope.launch {
            loading = true
            errorMessage = null
            val res = runCatching { ApiClient.service.suppliers("Bearer $t") }.getOrNull()
            if (res?.isSuccessful == true) {
                suppliers = res.body().orEmpty()
            } else {
                errorMessage = parseCrudError(res?.errorBody()?.string(), "Gagal memuat data supplier.")
            }
            loading = false
        }
    }

    LaunchedEffect(token) { reload() }

    val filtered = suppliers.filter { s ->
        val q = search.trim()
        q.isBlank() ||
            s.name.contains(q, ignoreCase = true) ||
            (s.phone ?: "").contains(q, ignoreCase = true) ||
            (s.product ?: "").contains(q, ignoreCase = true)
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
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Supplier",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "Kelola pemasok barang toko",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
            Surface(
                color = IndomaretYellow,
                shape = RoundedCornerShape(50),
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Text(
                    text = "${filtered.size} Mitra",
                    color = DarkText,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }
        IndomaretStripeBar(bandHeight = 4.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = IndomaretBlue)
            errorMessage?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFDECEC)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(msg, color = IndomaretRed, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                }
            }
            Button(
                onClick = { showForm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = IndomaretBlue,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Tambah Supplier", fontWeight = FontWeight.Bold)
            }
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                placeholder = { Text("Cari nama, telepon, atau produk...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari", tint = SecondaryText) },
                singleLine = true
            )
            if (filtered.isEmpty() && !loading) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                        Icon(Icons.Default.LocalShipping, contentDescription = null, tint = SecondaryText, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Data supplier tidak ditemukan", color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtered, key = { it.id }) { supplier ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(IndomaretBlueSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.LocalShipping,
                                        contentDescription = null,
                                        tint = IndomaretBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = supplier.name,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = supplier.phone?.takeIf { it.isNotBlank() } ?: "Tanpa nomor telepon",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText
                                    )
                                    supplier.product?.takeIf { it.isNotBlank() }?.let { prod ->
                                        Spacer(Modifier.height(4.dp))
                                        Surface(
                                            color = IndomaretYellowSoft,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = prod,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = DarkText,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                Row {
                                    IconButton(onClick = {
                                        editTarget = supplier
                                        editName = supplier.name
                                        editPhone = supplier.phone.orEmpty()
                                        editProducts = supplier.product.orEmpty()
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Ubah supplier", tint = IndomaretBlue)
                                    }
                                    IconButton(onClick = { deleteTarget = supplier }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus supplier", tint = IndomaretRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        IndomaretFormDialog(
            title = "Tambah Supplier",
            subtitle = "Masukkan informasi pemasok baru",
            confirmText = "SIMPAN",
            onDismiss = { showForm = false },
            onConfirm = {
                val trimmedName = name.trim()
                if (trimmedName.isBlank()) {
                    alertState = CrudAlertState("Validasi Gagal", "Nama supplier wajib diisi.", isError = true)
                    return@IndomaretFormDialog
                }
                val t = token
                if (t == null) {
                    alertState = CrudAlertState("Gagal", "Sesi login tidak tersedia.", isError = true)
                    return@IndomaretFormDialog
                }
                scope.launch {
                    val res = runCatching {
                        ApiClient.service.createSupplier(
                            "Bearer $t",
                            SupplierRequest(
                                name = trimmedName,
                                phone = phone.trim().ifBlank { null },
                                product = products.trim().ifBlank { null }
                            )
                        )
                    }.getOrNull()
                    if (res?.isSuccessful == true) {
                        name = ""
                        phone = ""
                        products = ""
                        showForm = false
                        reload()
                        alertState = CrudAlertState("Berhasil", "Supplier \"$trimmedName\" berhasil ditambahkan.")
                    } else {
                        val msg = parseCrudError(res?.errorBody()?.string(), "Gagal menyimpan supplier.")
                        errorMessage = msg
                        alertState = CrudAlertState("Gagal Menyimpan", msg, isError = true)
                    }
                }
            }
        ) {
            OutlinedTextField(name, { name = it }, label = { Text("Nama Supplier") }, shape = RoundedCornerShape(12.dp), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(phone, { phone = it }, label = { Text("Nomor Telepon") }, shape = RoundedCornerShape(12.dp), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(products, { products = it }, label = { Text("Produk yang Disediakan") }, shape = RoundedCornerShape(12.dp), singleLine = true, modifier = Modifier.fillMaxWidth())
        }
    }

    editTarget?.let { target ->
        IndomaretFormDialog(
            title = "Ubah Supplier",
            subtitle = "Perbarui informasi pemasok",
            confirmText = "SIMPAN",
            onDismiss = { editTarget = null },
            onConfirm = {
                val trimmedName = editName.trim()
                if (trimmedName.isBlank()) {
                    alertState = CrudAlertState("Validasi Gagal", "Nama supplier wajib diisi.", isError = true)
                    return@IndomaretFormDialog
                }
                val t = token
                if (t == null) {
                    alertState = CrudAlertState("Gagal", "Sesi login tidak tersedia.", isError = true)
                    return@IndomaretFormDialog
                }
                scope.launch {
                    val res = runCatching {
                        ApiClient.service.updateSupplier(
                            "Bearer $t",
                            target.id,
                            SupplierRequest(
                                name = trimmedName,
                                phone = editPhone.trim().ifBlank { null },
                                product = editProducts.trim().ifBlank { null }
                            )
                        )
                    }.getOrNull()
                    if (res?.isSuccessful == true) {
                        editTarget = null
                        reload()
                        alertState = CrudAlertState("Berhasil", "Data supplier \"$trimmedName\" berhasil diperbarui.")
                    } else {
                        val msg = parseCrudError(res?.errorBody()?.string(), "Gagal mengubah supplier.")
                        errorMessage = msg
                        alertState = CrudAlertState("Gagal Mengubah", msg, isError = true)
                    }
                }
            }
        ) {
            OutlinedTextField(editName, { editName = it }, label = { Text("Nama Supplier") }, shape = RoundedCornerShape(12.dp), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(editPhone, { editPhone = it }, label = { Text("Nomor Telepon") }, shape = RoundedCornerShape(12.dp), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(editProducts, { editProducts = it }, label = { Text("Produk yang Disediakan") }, shape = RoundedCornerShape(12.dp), singleLine = true, modifier = Modifier.fillMaxWidth())
        }
    }

    deleteTarget?.let { target ->
        IndomaretFormDialog(
            title = "Hapus Supplier",
            subtitle = "Tindakan ini tidak dapat dibatalkan",
            confirmText = "HAPUS",
            isDestructive = true,
            onDismiss = { deleteTarget = null },
            onConfirm = {
                val t = token ?: return@IndomaretFormDialog
                scope.launch {
                    val res = runCatching {
                        ApiClient.service.deleteSupplier("Bearer $t", target.id)
                    }.getOrNull()
                    deleteTarget = null
                    if (res?.isSuccessful == true) {
                        reload()
                        alertState = CrudAlertState("Berhasil", "Supplier \"${target.name}\" berhasil dihapus.")
                    } else {
                        val msg = parseCrudError(res?.errorBody()?.string(), "Supplier tidak dapat dihapus.")
                        errorMessage = msg
                        alertState = CrudAlertState("Gagal Menghapus", msg, isError = true)
                    }
                }
            }
        ) {
            Text(
                text = "Yakin ingin menghapus supplier \"${target.name}\"?",
                style = MaterialTheme.typography.bodyMedium,
                color = DarkText
            )
        }
    }

    CrudAlertDialog(alert = alertState, onDismiss = { alertState = null })
}
