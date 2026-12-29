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
import com.example.kasirumkm.repositori.CategoryDto
import com.example.kasirumkm.repositori.CategoryRequest
import com.example.kasirumkm.repositori.CategoryStore
import com.example.kasirumkm.ui.theme.CrudAlertDialog
import com.example.kasirumkm.ui.theme.CrudAlertState
import com.example.kasirumkm.ui.theme.parseCrudError
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(token: String? = null, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<CategoryDto?>(null) }
    var editName by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<CategoryDto?>(null) }
    var name by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var categories by remember { mutableStateOf<List<CategoryDto>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }

    fun reload() {
        val t = token
        if (t == null) {
            categories = CategoryStore.categories.mapIndexed { i, s -> CategoryDto((i + 1).toLong(), s) }
            return
        }
        scope.launch {
            loading = true
            errorMessage = null
            val res = runCatching { ApiClient.service.categories("Bearer $t") }.getOrNull()
            if (res?.isSuccessful == true) {
                val list = res.body().orEmpty()
                categories = list
                CategoryStore.categories.clear()
                CategoryStore.categories.addAll(list.map { it.name })
            } else {
                errorMessage = res?.errorBody()?.string() ?: "Gagal memuat kategori dari server"
            }
            loading = false
        }
    }

    LaunchedEffect(token) { reload() }

    val filtered = categories.filter { it.name.contains(search.trim(), ignoreCase = true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kategori") },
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
            Button(onClick = { showDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text("+ Tambah Kategori")
            }
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari nama kategori...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                singleLine = true
            )
            if (filtered.isEmpty() && !loading) {
                Text("Data kategori tidak ditemukan", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                LazyColumn {
                    items(filtered, key = { it.id }) { item ->
                        ListItem(
                            headlineContent = { Text(item.name) },
                            trailingContent = {
                                Row {
                                    IconButton(onClick = {
                                        editTarget = item
                                        editName = item.name
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Ubah kategori")
                                    }
                                    IconButton(onClick = { deleteTarget = item }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus kategori")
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

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Tambah Kategori") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Kategori") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isBlank()) {
                        alertState = CrudAlertState("Validasi Gagal", "Nama kategori wajib diisi.", isError = true)
                        return@TextButton
                    }
                    val t = token
                    if (t == null) {
                        if (CategoryStore.categories.none { it.equals(trimmed, true) }) {
                            CategoryStore.categories.add(trimmed)
                        }
                        name = ""
                        showDialog = false
                        reload()
                        alertState = CrudAlertState("Berhasil", "Kategori \"$trimmed\" berhasil ditambahkan.")
                    } else {
                        scope.launch {
                            val res = runCatching {
                                ApiClient.service.createCategory("Bearer $t", CategoryRequest(trimmed))
                            }.getOrNull()
                            if (res?.isSuccessful == true) {
                                name = ""
                                showDialog = false
                                reload()
                                alertState = CrudAlertState("Berhasil", "Kategori \"$trimmed\" berhasil ditambahkan.")
                            } else {
                                val msg = parseCrudError(res?.errorBody()?.string(), "Gagal menambah kategori.")
                                errorMessage = msg
                                alertState = CrudAlertState("Gagal Menambah", msg, isError = true)
                            }
                        }
                    }
                }) { Text("SIMPAN") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("BATAL") }
            }
        )
    }

    editTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { editTarget = null },
            title = { Text("Ubah Kategori") },
            text = {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Nama Kategori") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val trimmed = editName.trim()
                    if (trimmed.isBlank()) {
                        alertState = CrudAlertState("Validasi Gagal", "Nama kategori wajib diisi.", isError = true)
                        return@TextButton
                    }
                    val t = token
                    if (t == null) {
                        val idx = CategoryStore.categories.indexOfFirst { it.equals(target.name, true) }
                        if (idx >= 0) CategoryStore.categories[idx] = trimmed
                        editTarget = null
                        reload()
                        alertState = CrudAlertState("Berhasil", "Kategori berhasil diperbarui menjadi \"$trimmed\".")
                    } else {
                        scope.launch {
                            val res = runCatching {
                                ApiClient.service.updateCategory("Bearer $t", target.id, CategoryRequest(trimmed))
                            }.getOrNull()
                            if (res?.isSuccessful == true) {
                                editTarget = null
                                reload()
                                alertState = CrudAlertState("Berhasil", "Kategori berhasil diperbarui menjadi \"$trimmed\".")
                            } else {
                                val msg = parseCrudError(res?.errorBody()?.string(), "Gagal mengubah kategori.")
                                errorMessage = msg
                                alertState = CrudAlertState("Gagal Mengubah", msg, isError = true)
                            }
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
            title = { Text("Hapus Kategori") },
            text = { Text("Yakin ingin menghapus kategori \"${target.name}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    val t = token
                    if (t == null) {
                        CategoryStore.categories.removeAll { it.equals(target.name, true) }
                        deleteTarget = null
                        reload()
                        alertState = CrudAlertState("Berhasil", "Kategori \"${target.name}\" berhasil dihapus.")
                    } else {
                        scope.launch {
                            val res = runCatching {
                                ApiClient.service.deleteCategory("Bearer $t", target.id)
                            }.getOrNull()
                            deleteTarget = null
                            if (res?.isSuccessful == true) {
                                reload()
                                alertState = CrudAlertState("Berhasil", "Kategori \"${target.name}\" berhasil dihapus.")
                            } else {
                                val msg = parseCrudError(res?.errorBody()?.string(), "Kategori tidak dapat dihapus.")
                                errorMessage = msg
                                alertState = CrudAlertState("Gagal Menghapus", msg, isError = true)
                            }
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
