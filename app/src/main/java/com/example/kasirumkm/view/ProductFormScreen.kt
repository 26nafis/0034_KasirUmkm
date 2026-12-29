package com.example.kasirumkm.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Save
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
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.ProductRequest
import com.example.kasirumkm.ui.theme.*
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
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }
    var navigateBackOnDismiss by remember { mutableStateOf(false) }
    var photoPayload by remember { mutableStateOf<String?>(null) }
    var photoBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val bmp = decodeScaledBitmapFromUri(context, uri, 256)
            if (bmp != null) {
                photoBitmap = bmp
                photoPayload = encodeBitmapToDataUrl(bmp)
            } else {
                alertState = CrudAlertState("Gagal", "Gagal membaca foto produk.", isError = true)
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
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Tambah Produk",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "Lengkapi detail produk & foto",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
        IndomaretStripeBar(bandHeight = 4.dp)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(IndomaretBlueSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            val bmp = photoBitmap
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Foto produk",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = IndomaretBlue, modifier = Modifier.size(34.dp))
                                    Spacer(Modifier.height(6.dp))
                                    Text("Belum ada foto produk", color = IndomaretBlue, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = { photoPicker.launch("image/*") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = IndomaretBlue, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (photoBitmap == null) "PILIH FOTO PRODUK" else "GANTI FOTO PRODUK",
                                color = IndomaretBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            label = { Text("Nama Produk") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = code,
                            onValueChange = { code = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            label = { Text("Kode Produk") },
                            singleLine = true
                        )
                        var expanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded, { expanded = !expanded }) {
                            OutlinedTextField(
                                value = category,
                                onValueChange = {},
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
                                    .fillMaxWidth(),
                                readOnly = true,
                                shape = RoundedCornerShape(12.dp),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                label = { Text("Kategori") }
                            )
                            ExposedDropdownMenu(expanded, { expanded = false }) {
                                categories.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.name) },
                                        onClick = {
                                            category = option.name
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = price,
                            onValueChange = { price = it.filter(Char::isDigit) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            label = { Text("Harga Jual (Rp)") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = stock,
                            onValueChange = { stock = it.filter(Char::isDigit) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            label = { Text("Stok Awal") },
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                val priceValue = price.toLongOrNull()
                                val stockValue = stock.toIntOrNull()
                                when {
                                    name.isBlank() -> {
                                        alertState = CrudAlertState("Validasi Gagal", "Nama produk wajib diisi.", isError = true)
                                    }
                                    code.isBlank() -> {
                                        alertState = CrudAlertState("Validasi Gagal", "Kode produk wajib diisi.", isError = true)
                                    }
                                    priceValue == null || priceValue <= 0 -> {
                                        alertState = CrudAlertState("Validasi Gagal", "Harga harus lebih dari 0.", isError = true)
                                    }
                                    stockValue == null || stockValue < 0 -> {
                                        alertState = CrudAlertState("Validasi Gagal", "Stok tidak valid.", isError = true)
                                    }
                                    else -> {
                                        val currentToken = token
                                        if (currentToken == null) {
                                            alertState = CrudAlertState("Gagal", "Sesi login tidak tersedia.", isError = true)
                                        } else {
                                            scope.launch {
                                                val response = runCatching {
                                                    ApiClient.service.createProduct(
                                                        "Bearer $currentToken",
                                                        ProductRequest(
                                                            code.trim(),
                                                            name.trim(),
                                                            categories.firstOrNull { it.name == category }?.id,
                                                            priceValue.toDouble(),
                                                            stockValue,
                                                            photoPayload
                                                        )
                                                    )
                                                }.getOrNull()
                                                if (response?.isSuccessful == true) {
                                                    navigateBackOnDismiss = true
                                                    alertState = CrudAlertState("Berhasil", "Produk \"${name.trim()}\" berhasil ditambahkan.")
                                                } else {
                                                    val msg = parseCrudError(response?.errorBody()?.string(), "Produk gagal disimpan.")
                                                    alertState = CrudAlertState("Gagal Menyimpan", msg, isError = true)
                                                }
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = IndomaretBlue,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("SIMPAN PRODUK", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    CrudAlertDialog(
        alert = alertState,
        onDismiss = {
            val shouldPop = navigateBackOnDismiss
            alertState = null
            navigateBackOnDismiss = false
            if (shouldPop) onBack()
        }
    )
}
