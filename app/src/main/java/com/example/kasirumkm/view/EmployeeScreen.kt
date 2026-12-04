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
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.EmployeeDto
import com.example.kasirumkm.repositori.EmployeeRequest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeScreen(token: String? = null, onBack: () -> Unit) {
    var showForm by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var employees by remember { mutableStateOf<List<EmployeeDto>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val authorization = token?.let { "Bearer $it" }
    LaunchedEffect(authorization) {
        if (authorization != null) {
            val response = runCatching { ApiClient.service.employees(authorization) }.getOrNull()
            employees = response?.body().orEmpty()
            if (response == null || !response.isSuccessful) error = "Gagal memuat data karyawan"
        }
    }
    Scaffold(topBar = { TopAppBar(title = { Text("Kelola Karyawan") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Kembali") } }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Button(onClick = { showForm = true
error = null }, modifier = Modifier.fillMaxWidth()) { Text("+ Tambah Akun Kasir") }
            Spacer(Modifier.height(12.dp))
            Text("Daftar akun", style = MaterialTheme.typography.titleMedium)
            LazyColumn { items(employees) { account -> ListItem(headlineContent = { Text(account.name) }, supportingContent = { Text("${account.email} • ${account.role}") })
HorizontalDivider() } }
        }
    }
    if (showForm) AlertDialog(
        onDismissRequest = { showForm = false },
        title = { Text("Buat Akun Kasir") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Nama Kasir") }, singleLine = true)
            OutlinedTextField(email, { email = it }, label = { Text("Email Kasir") }, singleLine = true)
            OutlinedTextField(password, { password = it }, label = { Text("Password") }, singleLine = true)
            Text("Akun otomatis memiliki role KASIR", style = MaterialTheme.typography.bodySmall)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        } },
        confirmButton = { TextButton(onClick = { when {
            name.isBlank() -> error = "Nama wajib diisi"
            !email.contains("@") -> error = "Email tidak valid"
            password.length < 8 -> error = "Password minimal 8 karakter"
            authorization == null -> error = "Owner belum login ulang"
            else -> scope.launch {
                val response = runCatching { ApiClient.service.createEmployee(authorization, EmployeeRequest(name.trim(), email.trim(), password)) }.getOrNull()
                if (response?.isSuccessful == true) {
                    name = ""
email = ""
password = ""
showForm = false
                    val refreshed = ApiClient.service.employees(authorization)
                    employees = refreshed.body().orEmpty()
                } else error = response?.errorBody()?.string() ?: "Gagal membuat akun Kasir"
            }
        } }) { Text("BUAT AKUN") } },
        dismissButton = { TextButton(onClick = { showForm = false }) { Text("BATAL") } }
    )
}
