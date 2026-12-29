package com.example.kasirumkm.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.Customer
import com.example.kasirumkm.repositori.CustomerStore
import com.example.kasirumkm.ui.theme.CrudAlertDialog
import com.example.kasirumkm.ui.theme.CrudAlertState
import com.example.kasirumkm.ui.theme.parseCrudError
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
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
        topBar = {
            TopAppBar(
                title = { Text("Pelanggan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddCustomer) { Text("+") }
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
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari nama atau nomor telepon...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                singleLine = true
            )
            if (filtered.isEmpty() && !loading) {
                Text("Data pelanggan tidak ditemukan", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                LazyColumn {
                    items(filtered) { customer ->
                        ListItem(
                            headlineContent = { Text(customer.name) },
                            supportingContent = { Text("${customer.phone} • ${customer.note}") }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    CrudAlertDialog(alert = alertState, onDismiss = { alertState = null })
}
