package com.example.kasirumkm.view

import androidx.compose.foundation.layout.*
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
fun AddCustomerScreen(onBack: () -> Unit, onSave: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    Scaffold(topBar = { TopAppBar({ Text("Tambah Pelanggan") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Kembali") } }) }) { padding ->
        Column(Modifier.padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Nama Pelanggan") })
            OutlinedTextField(phone, { phone = it }, Modifier.fillMaxWidth(), label = { Text("Nomor Telepon") })
            OutlinedTextField(address, { address = it }, Modifier.fillMaxWidth().height(110.dp), label = { Text("Alamat") })
            OutlinedTextField(note, { note = it }, Modifier.fillMaxWidth(), label = { Text("Catatan") })
            Button(onClick = {
                if (name.isNotBlank() && phone.isNotBlank()) {
                    CustomerStore.customers.add(Customer(name.trim(), phone.trim(), address.trim(), note.trim().ifBlank { "0 Transaksi • Rp0" }))
                    onSave()
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("SIMPAN") }
        }
    }
}
