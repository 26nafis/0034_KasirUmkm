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
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Phone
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
import com.example.kasirumkm.repositori.Customer
import com.example.kasirumkm.repositori.CustomerStore
import com.example.kasirumkm.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun CustomerScreen(
    token: String? = null,
    onBack: () -> Unit,
    onAddCustomer: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var search by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }

    LaunchedEffect(token) {
        val t = token ?: return@LaunchedEffect
        scope.launch {
            loading = true
            errorMessage = null
            val res = runCatching { ApiClient.service.customers("Bearer $t") }.getOrNull()
            if (res?.isSuccessful == true) {
                val list = res.body().orEmpty()
                CustomerStore.customers.clear()
                CustomerStore.customers.addAll(
                    list.map { dto ->
                        Customer(
                            name = dto.name,
                            phone = dto.phone ?: "-",
                            address = dto.address ?: "",
                            note = dto.address?.takeIf { it.isNotBlank() } ?: "Pelanggan terdaftar"
                        )
                    }
                )
            } else {
                val msg = parseCrudError(res?.errorBody()?.string(), "Gagal memuat pelanggan dari server.")
                errorMessage = msg
                alertState = CrudAlertState("Gagal Memuat", msg, isError = true)
            }
            loading = false
        }
    }

    val filtered = CustomerStore.customers.filter {
        val q = search.trim()
        q.isBlank() || it.name.contains(q, true) || it.phone.contains(q, true)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddCustomer,
                containerColor = IndomaretBlue,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah pelanggan")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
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
                        "Pelanggan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "Daftar pelanggan tetap toko",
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
                        text = "${filtered.size} Orang",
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

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    placeholder = { Text("Cari nama atau nomor telepon...") },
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
                            Icon(Icons.Default.People, contentDescription = null, tint = SecondaryText, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Belum ada data pelanggan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkText
                            )
                            Text(
                                "Ketuk tombol + di kanan bawah untuk menambahkan pelanggan baru.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filtered) { customer ->
                            val initials = customer.name
                                .split(" ")
                                .filter { it.isNotBlank() }
                                .take(2)
                                .joinToString("") { it.first().uppercase() }
                                .ifBlank { "PL" }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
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
                                        Text(
                                            initials,
                                            fontWeight = FontWeight.Bold,
                                            color = IndomaretBlue,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            customer.name,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Phone,
                                                contentDescription = null,
                                                tint = SecondaryText,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                customer.phone,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SecondaryText
                                            )
                                        }
                                        if (customer.note.isNotBlank()) {
                                            Text(
                                                customer.note,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SecondaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    CrudAlertDialog(alert = alertState, onDismiss = { alertState = null })
}
