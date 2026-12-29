package com.example.kasirumkm.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.Customer
import com.example.kasirumkm.repositori.CustomerRequest
import com.example.kasirumkm.repositori.CustomerStore
import com.example.kasirumkm.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AddCustomerScreen(
    token: String? = null,
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }
    var navigateOnDismiss by remember { mutableStateOf(false) }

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
                    "Tambah Pelanggan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "Lengkapi data pelanggan baru",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
        IndomaretStripeBar(bandHeight = 4.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (saving) LinearProgressIndicator(Modifier.fillMaxWidth(), color = IndomaretBlue)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text("Nama Pelanggan") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text("Nomor Telepon") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text("Alamat") }
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text("Catatan") },
                        singleLine = true
                    )
                    Button(
                        enabled = !saving,
                        onClick = {
                            val trimmedName = name.trim()
                            if (trimmedName.isBlank()) {
                                alertState = CrudAlertState("Validasi Gagal", "Nama pelanggan wajib diisi.", isError = true)
                                return@Button
                            }
                            val t = token
                            if (t == null) {
                                CustomerStore.customers.add(
                                    Customer(trimmedName, phone.trim().ifBlank { "-" }, address.trim(), note.trim().ifBlank { "Pelanggan terdaftar" })
                                )
                                navigateOnDismiss = true
                                alertState = CrudAlertState("Berhasil", "Pelanggan \"$trimmedName\" berhasil ditambahkan.")
                            } else {
                                scope.launch {
                                    saving = true
                                    val res = runCatching {
                                        ApiClient.service.createCustomer(
                                            "Bearer $t",
                                            CustomerRequest(
                                                name = trimmedName,
                                                phone = phone.trim().ifBlank { null },
                                                address = address.trim().ifBlank { null }
                                            )
                                        )
                                    }.getOrNull()
                                    saving = false
                                    if (res?.isSuccessful == true) {
                                        CustomerStore.customers.add(
                                            Customer(trimmedName, phone.trim().ifBlank { "-" }, address.trim(), note.trim().ifBlank { "Pelanggan terdaftar" })
                                        )
                                        navigateOnDismiss = true
                                        alertState = CrudAlertState("Berhasil", "Pelanggan \"$trimmedName\" berhasil ditambahkan.")
                                    } else {
                                        val msg = parseCrudError(res?.errorBody()?.string(), "Gagal menyimpan pelanggan.")
                                        alertState = CrudAlertState("Gagal Menyimpan", msg, isError = true)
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
                        Text("SIMPAN PELANGGAN", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    CrudAlertDialog(
        alert = alertState,
        onDismiss = {
            val shouldSave = navigateOnDismiss
            alertState = null
            navigateOnDismiss = false
            if (shouldSave) onSave()
        }
    )
}
