package com.example.kasirumkm.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.Customer
import com.example.kasirumkm.repositori.CustomerStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerScreen(onBack: () -> Unit, onAddCustomer: () -> Unit) {
    var search by remember { mutableStateOf("") }
    Scaffold(topBar = { TopAppBar({ Text("Pelanggan") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Kembali") } }) }, floatingActionButton = { FloatingActionButton(onClick = onAddCustomer) { Text("+") } }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth(), placeholder = { Text("Cari nama atau nomor telepon...") }, singleLine = true)
            Spacer(Modifier.height(12.dp))
            LazyColumn { items(CustomerStore.customers.filter { it.name.contains(search, true) || it.phone.contains(search, true) }) { customer -> ListItem({ Text(customer.name) }, supportingContent = { Text("${customer.phone} • ${customer.note}") })
HorizontalDivider() } }
        }
    }
}
