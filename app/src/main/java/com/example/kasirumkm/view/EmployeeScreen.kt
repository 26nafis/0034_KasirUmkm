package com.example.kasirumkm.view

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.EmployeeDto
import com.example.kasirumkm.repositori.EmployeeRequest
import com.example.kasirumkm.repositori.EmployeeUpdateRequest
import com.example.kasirumkm.ui.theme.CrudAlertDialog
import com.example.kasirumkm.ui.theme.CrudAlertState
import com.example.kasirumkm.ui.theme.parseCrudError
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeScreen(token: String? = null, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authorization = token?.let { "Bearer $it" }

    var showForm by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var createPhotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var createPhotoPayload by remember { mutableStateOf<String?>(null) }

    var editTarget by remember { mutableStateOf<EmployeeDto?>(null) }
    var editName by remember { mutableStateOf("") }
    var editPassword by remember { mutableStateOf("") }
    var editPasswordConfirm by remember { mutableStateOf("") }
    var editPhotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var editPhotoPayload by remember { mutableStateOf<String?>(null) }
    var editError by remember { mutableStateOf<String?>(null) }

    var error by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }
    var deleteTarget by remember { mutableStateOf<EmployeeDto?>(null) }
    var employees by remember { mutableStateOf<List<EmployeeDto>>(emptyList()) }

    val createPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val bmp = decodeScaledBitmapFromUri(context, uri, 256)
            if (bmp != null) {
                createPhotoBitmap = bmp
                createPhotoPayload = encodeBitmapToDataUrl(bmp)
                error = null
            } else {
                error = "Gagal membaca foto yang dipilih"
            }
        }
    }

    val editPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val bmp = decodeScaledBitmapFromUri(context, uri, 256)
            if (bmp != null) {
                editPhotoBitmap = bmp
                editPhotoPayload = encodeBitmapToDataUrl(bmp)
                editError = null
            } else {
                editError = "Gagal membaca foto yang dipilih"
            }
        }
    }

    fun reloadEmployees() {
        val auth = authorization ?: return
        scope.launch {
            val response = runCatching { ApiClient.service.employees(auth) }.getOrNull()
            if (response?.isSuccessful == true) {
                employees = response.body().orEmpty()
                error = null
            } else {
                error = response?.errorBody()?.string() ?: "Gagal memuat data karyawan"
            }
        }
    }

    LaunchedEffect(authorization) {
        if (authorization != null) {
            reloadEmployees()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Karyawan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Button(
                onClick = {
                    showForm = true
                    error = null
                    statusMessage = null
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Tambah Akun Kasir")
            }
            Spacer(Modifier.height(10.dp))
            statusMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
            }
            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
            }
            Text("Daftar akun", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            LazyColumn {
                items(employees, key = { it.id }) { account ->
                    val avatarBitmap = remember(account.photoUrl) {
                        decodeProfilePhoto(context, account.photoUrl)
                    }
                    val initials = account.name
                        .split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercase() }
                        .ifBlank { "KR" }

                    ListItem(
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                if (avatarBitmap != null) {
                                    Image(
                                        bitmap = avatarBitmap.asImageBitmap(),
                                        contentDescription = "Foto ${account.name}",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text(initials, style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        },
                        headlineContent = { Text(account.name) },
                        supportingContent = { Text("${account.email} • ${account.role}") },
                        trailingContent = {
                            if (account.role == "KASIR") {
                                Row {
                                    IconButton(onClick = {
                                        editTarget = account
                                        editName = account.name
                                        editPassword = ""
                                        editPasswordConfirm = ""
                                        editPhotoBitmap = avatarBitmap
                                        editPhotoPayload = null
                                        editError = null
                                        statusMessage = null
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Ubah password & foto kasir")
                                    }
                                    IconButton(onClick = { deleteTarget = account }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus kasir")
                                    }
                                }
                            }
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    if (showForm) {
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text("Buat Akun Kasir") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = createPhotoBitmap
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Foto karyawan",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Default.Image, contentDescription = null)
                        }
                    }
                    OutlinedButton(
                        onClick = { createPhotoPicker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (createPhotoBitmap == null) "Pilih Foto Karyawan" else "Ganti Foto Karyawan")
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Kasir") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Kasir") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password (min. 8 karakter)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Akun otomatis memiliki role KASIR", style = MaterialTheme.typography.bodySmall)
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    when {
                        name.isBlank() -> error = "Nama wajib diisi"
                        !email.contains("@") -> error = "Email tidak valid"
                        password.length < 8 -> error = "Password minimal 8 karakter"
                        authorization == null -> error = "Owner belum login ulang"
                        else -> scope.launch {
                            val response = runCatching {
                                ApiClient.service.createEmployee(
                                    authorization,
                                    EmployeeRequest(
                                        name = name.trim(),
                                        email = email.trim(),
                                        password = password,
                                        photoUrl = createPhotoPayload
                                    )
                                )
                            }.getOrNull()
                            if (response?.isSuccessful == true) {
                                val createdName = name.trim()
                                name = ""
                                email = ""
                                password = ""
                                createPhotoBitmap = null
                                createPhotoPayload = null
                                showForm = false
                                statusMessage = "Akun kasir berhasil dibuat"
                                reloadEmployees()
                                alertState = CrudAlertState("Berhasil", "Akun kasir \"$createdName\" berhasil dibuat.")
                            } else {
                                val msg = parseCrudError(response?.errorBody()?.string(), "Gagal membuat akun Kasir.")
                                error = msg
                                alertState = CrudAlertState("Gagal Membuat Akun", msg, isError = true)
                            }
                        }
                    }
                }) { Text("BUAT AKUN") }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("BATAL") }
            }
        )
    }

    editTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { editTarget = null },
            title = { Text("Edit Karyawan") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = editPhotoBitmap
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Foto ${target.name}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Default.Image, contentDescription = null)
                        }
                    }
                    OutlinedButton(
                        onClick = { editPhotoPicker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (editPhotoBitmap == null) "Tambah Foto Karyawan" else "Ganti Foto Karyawan")
                    }
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Nama Kasir") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editPassword,
                        onValueChange = { editPassword = it },
                        label = { Text("Password Baru (opsional)") },
                        placeholder = { Text("Minimal 8 karakter") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (editPassword.isNotEmpty()) {
                        OutlinedTextField(
                            value = editPasswordConfirm,
                            onValueChange = { editPasswordConfirm = it },
                            label = { Text("Ulangi Password Baru") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    editError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val trimmedName = editName.trim()
                    when {
                        trimmedName.isBlank() -> editError = "Nama karyawan wajib diisi"
                        editPassword.isNotEmpty() && editPassword.length < 8 -> editError = "Password baru minimal 8 karakter"
                        editPassword.isNotEmpty() && editPassword != editPasswordConfirm -> editError = "Konfirmasi password tidak cocok"
                        authorization == null -> editError = "Sesi Owner tidak tersedia"
                        else -> scope.launch {
                            val res = runCatching {
                                ApiClient.service.updateEmployee(
                                    authorization,
                                    target.id,
                                    EmployeeUpdateRequest(
                                        name = trimmedName,
                                        password = editPassword.ifEmpty { null },
                                        photoUrl = editPhotoPayload
                                    )
                                )
                            }.getOrNull()
                            if (res?.isSuccessful == true) {
                                editTarget = null
                                editError = null
                                statusMessage = "Data karyawan \"${trimmedName}\" berhasil diperbarui"
                                reloadEmployees()
                                alertState = CrudAlertState("Berhasil", "Data karyawan \"$trimmedName\" berhasil diperbarui.")
                            } else {
                                val msg = parseCrudError(res?.errorBody()?.string(), "Gagal memperbarui data karyawan.")
                                editError = msg
                                alertState = CrudAlertState("Gagal Memperbarui", msg, isError = true)
                            }
                        }
                    }
                }) { Text("SIMPAN") }
            },
            dismissButton = {
                TextButton(onClick = { editTarget = null }) { Text("BATAL") }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus Akun Kasir") },
            text = { Text("Yakin ingin menghapus akun kasir \"${target.name}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    val auth = authorization ?: return@TextButton
                    scope.launch {
                        val res = runCatching { ApiClient.service.deleteEmployee(auth, target.id) }.getOrNull()
                        deleteTarget = null
                        if (res?.isSuccessful == true) {
                            statusMessage = "Akun kasir berhasil dihapus"
                            reloadEmployees()
                            alertState = CrudAlertState("Berhasil", "Akun kasir \"${target.name}\" berhasil dihapus.")
                        } else {
                            val msg = parseCrudError(res?.errorBody()?.string(), "Gagal menghapus akun kasir.")
                            error = msg
                            alertState = CrudAlertState("Gagal Menghapus", msg, isError = true)
                        }
                    }
                }) { Text("HAPUS") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("BATAL") } }
        )
    }

    CrudAlertDialog(alert = alertState, onDismiss = { alertState = null })
}
