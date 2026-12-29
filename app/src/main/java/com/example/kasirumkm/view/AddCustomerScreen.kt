package com.example.kasirumkm.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.Customer
import com.example.kasirumkm.repositori.CustomerRequest
import com.example.kasirumkm.repositori.CustomerStore
import com.example.kasirumkm.ui.theme.CrudAlertDialog
import com.example.kasirumkm.ui.theme.CrudAlertState
import com.example.kasirumkm.ui.theme.parseCrudError
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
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
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }
    var navigateOnDismiss by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tambah Pelanggan") },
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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (saving) LinearProgressIndicator(Modifier.fillMaxWidth())
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Nama Pelanggan") }, singleLine = true)
            OutlinedTextField(phone, { phone = it }, Modifier.fillMaxWidth(), label = { Text("Nomor Telepon") }, singleLine = true)
            OutlinedTextField(address, { address = it }, Modifier.fillMaxWidth().height(110.dp), label = { Text("Alamat") })
            OutlinedTextField(note, { note = it }, Modifier.fillMaxWidth(), label = { Text("Catatan") }, singleLine = true)
            errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                enabled = !saving,
                onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isBlank()) {
                        errorMessage = "Nama pelanggan wajib diisi"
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
                            errorMessage = null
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
                                errorMessage = msg
                                alertState = CrudAlertState("Gagal Menyimpan", msg, isError = true)
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("SIMPAN")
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
