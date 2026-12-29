package com.example.kasirumkm.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import com.example.kasirumkm.room.Product
import com.example.kasirumkm.repositori.CategoryStore
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.ProductRequest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormScreen(token: String?, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Minuman") }
    var categories by remember { mutableStateOf(listOf<com.example.kasirumkm.repositori.CategoryDto>()) }
    LaunchedEffect(token) {
        if (token != null) categories = runCatching { ApiClient.service.categories("Bearer $token") }.getOrNull()?.body().orEmpty()
    }
    var price by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var photoPayload by remember { mutableStateOf<String?>(null) }
    var photoBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val bmp = decodeScaledBitmapFromUri(context, uri, 256)
            if (bmp != null) {
                photoBitmap = bmp
                photoPayload = encodeBitmapToDataUrl(bmp)
                errorMessage = null
            } else {
                errorMessage = "Gagal membaca foto produk"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tambah Produk") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().height(140.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = photoBitmap
                    if (bmp != null) {
                        Image(bitmap = bmp.asImageBitmap(), contentDescription = "Foto produk", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        TextButton(onClick = { photoPicker.launch("image/*") }) { Text("PILIH FOTO PRODUK") }
                    }
                }
                if (photoBitmap != null) {
                    TextButton(onClick = { photoPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                        Text("GANTI FOTO PRODUK")
                    }
                }
            }
            item { OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Nama Produk") }, singleLine = true) }
            item { OutlinedTextField(code, { code = it }, Modifier.fillMaxWidth(), label = { Text("Kode Produk") }, singleLine = true) }
            item {
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded, { expanded = !expanded }) {
                    OutlinedTextField(category, {}, Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth(), readOnly = true, label = { Text("Kategori") })
                    ExposedDropdownMenu(expanded, { expanded = false }) {
                        categories.forEach { option ->
                            DropdownMenuItem(text = { Text(option.name) }, onClick = { category = option.name
expanded = false })
                        }
                    }
                }
            }
            item { OutlinedTextField(price, { price = it.filter(Char::isDigit) }, Modifier.fillMaxWidth(), label = { Text("Harga Jual") }, singleLine = true) }
            item { OutlinedTextField(stock, { stock = it.filter(Char::isDigit) }, Modifier.fillMaxWidth(), label = { Text("Stok") }, singleLine = true) }
            item { errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) } }
            item {
                Button(onClick = {
                    val priceValue = price.toLongOrNull()
                    val stockValue = stock.toIntOrNull()
                    when {
                        name.isBlank() -> errorMessage = "Nama produk wajib diisi"
                        code.isBlank() -> errorMessage = "Kode produk wajib diisi"
                        priceValue == null || priceValue <= 0 -> errorMessage = "Harga harus lebih dari 0"
                        stockValue == null || stockValue < 0 -> errorMessage = "Stok tidak valid"
                        else -> {
                            val currentToken = token
                            if (currentToken == null) {
                                errorMessage = "Sesi login tidak tersedia"
                            } else {
                                scope.launch {
                                    val response = runCatching { ApiClient.service.createProduct("Bearer $currentToken", ProductRequest(code.trim(), name.trim(), categories.firstOrNull { it.name == category }?.id, priceValue.toDouble(), stockValue, photoPayload)) }.getOrNull()
                                    if (response?.isSuccessful == true) onBack()
                                    else errorMessage = response?.errorBody()?.string() ?: "Produk gagal disimpan"
                                }
                            }
                        }
                    }
                }, Modifier.fillMaxWidth()) { Text("SIMPAN") }
            }
        }
    }
}
