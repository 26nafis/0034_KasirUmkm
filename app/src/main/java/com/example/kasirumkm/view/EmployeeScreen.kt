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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.EmployeeDto
import com.example.kasirumkm.repositori.EmployeeRequest
import com.example.kasirumkm.repositori.EmployeeUpdateRequest
import com.example.kasirumkm.ui.theme.*
import kotlinx.coroutines.launch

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

    var loading by remember { mutableStateOf(false) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }
    var deleteTarget by remember { mutableStateOf<EmployeeDto?>(null) }
    var employees by remember { mutableStateOf<List<EmployeeDto>>(emptyList()) }

    val createPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val bmp = decodeScaledBitmapFromUri(context, uri, 256)
            if (bmp != null) {
                createPhotoBitmap = bmp
                createPhotoPayload = encodeBitmapToDataUrl(bmp)
            } else {
                alertState = CrudAlertState("Gagal", "Gagal membaca foto yang dipilih.", isError = true)
            }
        }
    }

    val editPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val bmp = decodeScaledBitmapFromUri(context, uri, 256)
            if (bmp != null) {
                editPhotoBitmap = bmp
                editPhotoPayload = encodeBitmapToDataUrl(bmp)
            } else {
                alertState = CrudAlertState("Gagal", "Gagal membaca foto yang dipilih.", isError = true)
            }
        }
    }

    fun reloadEmployees() {
        val auth = authorization ?: return
        scope.launch {
            loading = true
            val response = runCatching { ApiClient.service.employees(auth) }.getOrNull()
            if (response?.isSuccessful == true) {
                employees = response.body().orEmpty()
            } else {
                val msg = parseCrudError(response?.errorBody()?.string(), "Gagal memuat data karyawan.")
                alertState = CrudAlertState("Gagal Memuat", msg, isError = true)
            }
            loading = false
        }
    }

    LaunchedEffect(authorization) {
        if (authorization != null) {
            reloadEmployees()
        }
    }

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
                    "Kelola Karyawan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "Kelola akun, foto, & password kasir",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
            Surface(
                color = IndomaretYellow,
                shape = RoundedCornerShape(50),
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Text(
                    text = "${employees.size} Akun",
                    color = DarkText,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }
        IndomaretStripeBar(bandHeight = 4.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = IndomaretBlue)
            Button(
                onClick = { showForm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = IndomaretBlue,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Tambah Akun Kasir", fontWeight = FontWeight.Bold)
            }

            Text(
                "Daftar Akun",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            if (employees.isEmpty() && !loading) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.People, contentDescription = null, tint = SecondaryText, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Belum ada akun karyawan", color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        val isOwnerAccount = account.role.equals("OWNER", ignoreCase = true)

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(IndomaretBlueSoft),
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
                                        Text(
                                            initials,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = IndomaretBlue
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = account.name,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = account.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Surface(
                                        color = if (isOwnerAccount) IndomaretYellow else IndomaretBlueSoft,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = account.role,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isOwnerAccount) DarkText else IndomaretBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (account.role == "KASIR") {
                                    Row {
                                        IconButton(onClick = {
                                            editTarget = account
                                            editName = account.name
                                            editPassword = ""
                                            editPasswordConfirm = ""
                                            editPhotoBitmap = avatarBitmap
                                            editPhotoPayload = null
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit karyawan", tint = IndomaretBlue)
                                        }
                                        IconButton(onClick = { deleteTarget = account }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Hapus kasir", tint = IndomaretRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        IndomaretFormDialog(
            title = "Buat Akun Kasir",
            subtitle = "Akun baru otomatis memiliki role KASIR",
            confirmText = "BUAT AKUN",
            onDismiss = { showForm = false },
            onConfirm = {
                when {
                    name.isBlank() -> {
                        alertState = CrudAlertState("Validasi Gagal", "Nama karyawan wajib diisi.", isError = true)
                    }
                    !email.contains("@") -> {
                        alertState = CrudAlertState("Validasi Gagal", "Format email tidak valid. Contoh: kasir@toko.com", isError = true)
                    }
                    password.length < 8 -> {
                        alertState = CrudAlertState("Validasi Gagal", "Password minimal 8 karakter.", isError = true)
                    }
                    authorization == null -> {
                        alertState = CrudAlertState("Gagal", "Sesi Owner tidak tersedia. Silakan login ulang.", isError = true)
                    }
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
                            reloadEmployees()
                            alertState = CrudAlertState("Berhasil", "Akun kasir \"$createdName\" berhasil dibuat.")
                        } else {
                            val msg = parseCrudError(response?.errorBody()?.string(), "Gagal membuat akun Kasir.")
                            alertState = CrudAlertState("Gagal Membuat Akun", msg, isError = true)
                        }
                    }
                }
            }
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(IndomaretBlueSoft),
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
                    Icon(Icons.Default.Image, contentDescription = null, tint = IndomaretBlue, modifier = Modifier.size(30.dp))
                }
            }
            OutlinedButton(
                onClick = { createPhotoPicker.launch("image/*") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Image, contentDescription = null, tint = IndomaretBlue)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (createPhotoBitmap == null) "Pilih Foto Karyawan" else "Ganti Foto Karyawan",
                    color = IndomaretBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Kasir") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Kasir") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password (min. 8 karakter)") },
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    editTarget?.let { target ->
        IndomaretFormDialog(
            title = "Edit Karyawan",
            subtitle = target.email,
            confirmText = "SIMPAN",
            onDismiss = { editTarget = null },
            onConfirm = {
                val trimmedName = editName.trim()
                when {
                    trimmedName.isBlank() -> {
                        alertState = CrudAlertState("Validasi Gagal", "Nama karyawan wajib diisi.", isError = true)
                    }
                    editPassword.isNotEmpty() && editPassword.length < 8 -> {
                        alertState = CrudAlertState("Validasi Gagal", "Password baru minimal 8 karakter.", isError = true)
                    }
                    editPassword.isNotEmpty() && editPassword != editPasswordConfirm -> {
                        alertState = CrudAlertState("Validasi Gagal", "Konfirmasi password baru tidak cocok.", isError = true)
                    }
                    authorization == null -> {
                        alertState = CrudAlertState("Gagal", "Sesi Owner tidak tersedia. Silakan login ulang.", isError = true)
                    }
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
                            reloadEmployees()
                            alertState = CrudAlertState("Berhasil", "Data karyawan \"$trimmedName\" berhasil diperbarui.")
                        } else {
                            val msg = parseCrudError(res?.errorBody()?.string(), "Gagal memperbarui data karyawan.")
                            alertState = CrudAlertState("Gagal Memperbarui", msg, isError = true)
                        }
                    }
                }
            }
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(IndomaretBlueSoft),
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
                    Icon(Icons.Default.Image, contentDescription = null, tint = IndomaretBlue, modifier = Modifier.size(30.dp))
                }
            }
            OutlinedButton(
                onClick = { editPhotoPicker.launch("image/*") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Image, contentDescription = null, tint = IndomaretBlue)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (editPhotoBitmap == null) "Tambah Foto Karyawan" else "Ganti Foto Karyawan",
                    color = IndomaretBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
            OutlinedTextField(
                value = editName,
                onValueChange = { editName = it },
                label = { Text("Nama Kasir") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = editPassword,
                onValueChange = { editPassword = it },
                label = { Text("Password Baru (opsional)") },
                placeholder = { Text("Minimal 8 karakter") },
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (editPassword.isNotEmpty()) {
                OutlinedTextField(
                    value = editPasswordConfirm,
                    onValueChange = { editPasswordConfirm = it },
                    label = { Text("Ulangi Password Baru") },
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    deleteTarget?.let { target ->
        IndomaretFormDialog(
            title = "Hapus Akun Kasir",
            subtitle = "Tindakan ini tidak dapat dibatalkan",
            confirmText = "HAPUS",
            isDestructive = true,
            onDismiss = { deleteTarget = null },
            onConfirm = {
                val auth = authorization ?: return@IndomaretFormDialog
                scope.launch {
                    val res = runCatching { ApiClient.service.deleteEmployee(auth, target.id) }.getOrNull()
                    deleteTarget = null
                    if (res?.isSuccessful == true) {
                        reloadEmployees()
                        alertState = CrudAlertState("Berhasil", "Akun kasir \"${target.name}\" berhasil dihapus.")
                    } else {
                        val msg = parseCrudError(res?.errorBody()?.string(), "Gagal menghapus akun kasir.")
                        alertState = CrudAlertState("Gagal Menghapus", msg, isError = true)
                    }
                }
            }
        ) {
            Text(
                text = "Yakin ingin menghapus akun kasir \"${target.name}\" (${target.email})?",
                style = MaterialTheme.typography.bodyMedium,
                color = DarkText
            )
        }
    }

    CrudAlertDialog(alert = alertState, onDismiss = { alertState = null })
}
