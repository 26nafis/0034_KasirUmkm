package com.example.kasirumkm.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.SupplierDto
import com.example.kasirumkm.repositori.SupplierRequest
import com.example.kasirumkm.ui.theme.CrudAlertDialog
import com.example.kasirumkm.ui.theme.CrudAlertState
import com.example.kasirumkm.ui.theme.parseCrudError
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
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
                errorMessage = res?.errorBody()?.string() ?: "Gagal memuat data supplier"
            }
            loading = false
        }
    }

    LaunchedEffect(token) { reload() }

    val filtered = suppliers.filter { s ->
        val q = search.trim()
        q.isBlank() ||
            s.name.contains(q, ignoreCase = true) ||
            (s.phone ?: "").contains(q, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Supplier") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = { showForm = true }, modifier = Modifier.fillMaxWidth()) {
                Text("+ Tambah Supplier")
            }
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari nama atau nomor telepon supplier...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                singleLine = true
            )
            if (filtered.isEmpty() && !loading) {
                Text("Data supplier tidak ditemukan", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                LazyColumn {
                    items(filtered, key = { it.id }) { supplier ->
                        val info = listOfNotNull(
                            supplier.phone?.takeIf { it.isNotBlank() },
                            supplier.product?.takeIf { it.isNotBlank() }
                        ).joinToString(" • ").ifBlank { "Tidak ada detail kontak" }
                        ListItem(
                            headlineContent = { Text(supplier.name) },
                            supportingContent = { Text(info) },
                            trailingContent = {
                                Row {
                                    IconButton(onClick = {
                                        editTarget = supplier
                                        editName = supplier.name
                                        editPhone = supplier.phone.orEmpty()
                                        editProducts = supplier.product.orEmpty()
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Ubah supplier")
                                    }
                                    IconButton(onClick = { deleteTarget = supplier }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus supplier")
                                    }
                                }
                            }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    if (showForm) {
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text("Tambah Supplier") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Nama Supplier") }, singleLine = true)
                    OutlinedTextField(phone, { phone = it }, label = { Text("Nomor Telepon") }, singleLine = true)
                    OutlinedTextField(products, { products = it }, label = { Text("Produk yang Disediakan") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isBlank()) {
                        alertState = CrudAlertState("Validasi Gagal", "Nama supplier wajib diisi.", isError = true)
                        return@TextButton
                    }
                    val t = token
                    if (t == null) {
                        alertState = CrudAlertState("Gagal", "Sesi login tidak tersedia.", isError = true)
                        return@TextButton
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
                }) { Text("SIMPAN") }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("BATAL") }
            }
        )
    }

    editTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { editTarget = null },
            title = { Text("Ubah Supplier") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(editName, { editName = it }, label = { Text("Nama Supplier") }, singleLine = true)
                    OutlinedTextField(editPhone, { editPhone = it }, label = { Text("Nomor Telepon") }, singleLine = true)
                    OutlinedTextField(editProducts, { editProducts = it }, label = { Text("Produk yang Disediakan") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val trimmedName = editName.trim()
                    if (trimmedName.isBlank()) {
                        alertState = CrudAlertState("Validasi Gagal", "Nama supplier wajib diisi.", isError = true)
                        return@TextButton
                    }
                    val t = token
                    if (t == null) {
                        alertState = CrudAlertState("Gagal", "Sesi login tidak tersedia.", isError = true)
                        return@TextButton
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
                }) { Text("SIMPAN") }
            },
            dismissButton = {
                TextButton(onClick = { editTarget = null }) { Text("BATAL") }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus Supplier") },
            text = { Text("Yakin ingin menghapus supplier \"${target.name}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    val t = token ?: return@TextButton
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
                }) { Text("HAPUS") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("BATAL") }
            }
        )
    }

    CrudAlertDialog(alert = alertState, onDismiss = { alertState = null })
}
