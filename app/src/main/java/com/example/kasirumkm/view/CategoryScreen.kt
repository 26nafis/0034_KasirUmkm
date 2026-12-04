package com.example.kasirumkm.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.CategoryStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(onBack: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    val categories = CategoryStore.categories
    val productCounts = mapOf(
        "Minuman" to "12 Produk",
        "Makanan" to "18 Produk",
        "Snack" to "9 Produk"
    )
    Scaffold(topBar = { TopAppBar({ Text("Kategori") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Kembali") } }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Button({ showDialog = true }, Modifier.fillMaxWidth()) { Text("+ Tambah Kategori") }
            categories.forEach { title ->
                val count = productCounts[title] ?: "0 Produk"
                ListItem({ Text(title) }, supportingContent = { Text(count) }, trailingContent = { Icon(Icons.Default.MoreVert, null) })
                HorizontalDivider()
            }
        }
    }
    if (showDialog) AlertDialog(onDismissRequest = { showDialog = false }, title = { Text("Tambah Kategori") }, text = { OutlinedTextField(name, { name = it }, label = { Text("Nama Kategori") }) }, confirmButton = { TextButton(onClick = {
            if (name.isNotBlank() && categories.none { it.equals(name.trim(), true) }) {
                if (!CategoryStore.categories.any { it.equals(name.trim(), true) }) {
                    CategoryStore.categories.add(name.trim())
                }
                name = ""
                showDialog = false
            }
        }) { Text("SIMPAN") } }, dismissButton = { TextButton({ showDialog = false }) { Text("BATAL") } })
}
