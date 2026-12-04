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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupplierScreen(onBack: () -> Unit) {
    val suppliers = remember { mutableStateListOf(
        "Sumber Tani" to "0812-5566-7788 • Beras · Minyak · Gula",
        "Maju Abadi" to "0857-1122-3344 • Snack · Minuman",
        "Makmur Sentosa" to "0896-1234-5678 • Produk kebersihan"
    ) }
    var showForm by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var products by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    Scaffold(topBar = { TopAppBar({ Text("Supplier") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Kembali") } }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Button(onClick = { showForm = true }, modifier = Modifier.fillMaxWidth()) { Text("+ Tambah Supplier") }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth(), placeholder = { Text("Cari nama supplier...") })
            LazyColumn { items(suppliers.filter { it.first.contains(search, true) }) { supplier -> ListItem({ Text(supplier.first) }, supportingContent = { Text(supplier.second) })
HorizontalDivider() } }
        }
    }
    if (showForm) AlertDialog(
        onDismissRequest = { showForm = false },
        title = { Text("Tambah Supplier") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Nama Supplier") }, singleLine = true)
            OutlinedTextField(phone, { phone = it }, label = { Text("Nomor Telepon") }, singleLine = true)
            OutlinedTextField(products, { products = it }, label = { Text("Produk yang Disediakan") }, singleLine = true)
        } },
        confirmButton = { TextButton(onClick = {
            if (name.isNotBlank() && phone.isNotBlank()) {
                suppliers.add(name.trim() to "${phone.trim()} • ${products.trim().ifBlank { "Belum diisi" }}")
                name = ""
phone = ""
products = ""
showForm = false
            }
        }) { Text("SIMPAN") } },
        dismissButton = { TextButton(onClick = { showForm = false }) { Text("BATAL") } }
    )
}
