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
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import com.example.kasirumkm.repositori.CategoryDto
import com.example.kasirumkm.repositori.CategoryRequest
import com.example.kasirumkm.repositori.CategoryStore
import com.example.kasirumkm.ui.theme.*
import kotlinx.coroutines.launch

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
                errorMessage = parseCrudError(res?.errorBody()?.string(), "Gagal memuat kategori dari server.")
            }
            loading = false
        }
    }

    LaunchedEffect(token) { reload() }

    val filtered = categories.filter { it.name.contains(search.trim(), ignoreCase = true) }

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
                    "Kategori Produk",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "Kelompokkan produk agar mudah dicari",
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
                    text = "${filtered.size} Item",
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
                onClick = { showDialog = true },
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
                Text("Tambah Kategori", fontWeight = FontWeight.Bold)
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
                placeholder = { Text("Cari nama kategori...") },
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
                        Icon(Icons.Default.Category, contentDescription = null, tint = SecondaryText, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Data kategori tidak ditemukan", color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtered, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(IndomaretBlueSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Category,
                                        contentDescription = null,
                                        tint = IndomaretBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = item.name,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkText,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row {
                                    IconButton(onClick = {
                                        editTarget = item
                                        editName = item.name
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Ubah kategori", tint = IndomaretBlue)
                                    }
                                    IconButton(onClick = { deleteTarget = item }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus kategori", tint = IndomaretRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        IndomaretFormDialog(
            title = "Tambah Kategori",
            subtitle = "Buat kategori produk baru",
            confirmText = "SIMPAN",
            onDismiss = { showDialog = false },
            onConfirm = {
                val trimmed = name.trim()
                if (trimmed.isBlank()) {
                    alertState = CrudAlertState("Validasi Gagal", "Nama kategori wajib diisi.", isError = true)
                    return@IndomaretFormDialog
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
            }
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Kategori") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    editTarget?.let { target ->
        IndomaretFormDialog(
            title = "Ubah Kategori",
            subtitle = "Perbarui nama kategori produk",
            confirmText = "SIMPAN",
            onDismiss = { editTarget = null },
            onConfirm = {
                val trimmed = editName.trim()
                if (trimmed.isBlank()) {
                    alertState = CrudAlertState("Validasi Gagal", "Nama kategori wajib diisi.", isError = true)
                    return@IndomaretFormDialog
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
            }
        ) {
            OutlinedTextField(
                value = editName,
                onValueChange = { editName = it },
                label = { Text("Nama Kategori") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    deleteTarget?.let { target ->
        IndomaretFormDialog(
            title = "Hapus Kategori",
            subtitle = "Tindakan ini tidak dapat dibatalkan",
            confirmText = "HAPUS",
            isDestructive = true,
            onDismiss = { deleteTarget = null },
            onConfirm = {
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
            }
        ) {
            Text(
                text = "Yakin ingin menghapus kategori \"${target.name}\"?",
                style = MaterialTheme.typography.bodyMedium,
                color = DarkText
            )
        }
    }

    CrudAlertDialog(alert = alertState, onDismiss = { alertState = null })
}
