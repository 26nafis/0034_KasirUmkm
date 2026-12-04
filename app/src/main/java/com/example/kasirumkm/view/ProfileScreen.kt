package com.example.kasirumkm.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(onBack: () -> Unit, onChangePassword: () -> Unit) {
    Scaffold(topBar = { TopAppBar({ Text("Profil & Pengaturan") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Kembali") } }) }) { padding ->
        Column(Modifier.padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("OT", style = MaterialTheme.typography.headlineLarge)
            Text("Owner Toko", style = MaterialTheme.typography.titleLarge)
            Text("owner@kasirumkm.id")
            OutlinedTextField("Kedai Kopi UMKM", {}, Modifier.fillMaxWidth(), label = { Text("Nama Toko") })
            OutlinedTextField("owner@kasirumkm.id", {}, Modifier.fillMaxWidth(), label = { Text("Email") })
            Button({}, Modifier.fillMaxWidth()) { Text("SIMPAN PERUBAHAN") }
            OutlinedButton(onChangePassword, Modifier.fillMaxWidth()) { Text("GANTI PASSWORD") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordScreen(onBack: () -> Unit, onSave: () -> Unit) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    Scaffold(topBar = { TopAppBar({ Text("Ganti Password") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Kembali") } }) }) { padding ->
        Column(Modifier.padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Buat Password Baru", style = MaterialTheme.typography.titleLarge)
            Text("Gunakan minimal 8 karakter")
            OutlinedTextField(oldPassword, { oldPassword = it }, Modifier.fillMaxWidth(), label = { Text("Password Lama") })
            OutlinedTextField(newPassword, { newPassword = it }, Modifier.fillMaxWidth(), label = { Text("Password Baru") })
            OutlinedTextField(confirmation, { confirmation = it }, Modifier.fillMaxWidth(), label = { Text("Ulangi Password Baru") })
            Button(onSave, Modifier.fillMaxWidth()) { Text("PERBARUI PASSWORD") }
        }
    }
}
