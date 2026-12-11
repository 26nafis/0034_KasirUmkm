package com.example.kasirumkm.view

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.ProfileUpdateRequest
import com.example.kasirumkm.room.User
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: User? = null,
    token: String? = null,
    onBack: () -> Unit,
    onChangePassword: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var displayName by remember(user) { mutableStateOf(user?.name ?: "Owner Toko") }
    var email by remember(user) { mutableStateOf(user?.email ?: "-") }
    var roleLabel by remember(user) { mutableStateOf(user?.role?.name ?: "OWNER") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var photoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        photoUri = uri
        photoBitmap = uri?.let { selected ->
            runCatching { context.contentResolver.openInputStream(selected)?.use(BitmapFactory::decodeStream) }.getOrNull()
        }
    }

    LaunchedEffect(token) {
        val t = token ?: return@LaunchedEffect
        loading = true
        val res = runCatching { ApiClient.service.profile("Bearer $t") }.getOrNull()
        if (res?.isSuccessful == true) {
            res.body()?.let { dto ->
                displayName = dto.name
                email = dto.email
                roleLabel = dto.role
            }
        }
        loading = false
    }

    val initials = displayName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "KU" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil & Pengaturan") },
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
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = photoBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Foto profil",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(initials, style = MaterialTheme.typography.headlineSmall)
                    }
                }
                Column {
                    Text(displayName, style = MaterialTheme.typography.titleLarge)
                    Text("$email • $roleLabel", style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = { photoPicker.launch("image/*") }) {
                        Text("Ganti Foto Profil")
                    }
                }
            }
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nama Pengguna") },
                singleLine = true
            )
            OutlinedTextField(
                value = email,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email") },
                readOnly = true,
                singleLine = true
            )
            errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            statusMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            Button(
                onClick = {
                    val trimmed = displayName.trim()
                    if (trimmed.isBlank()) {
                        errorMessage = "Nama pengguna wajib diisi"
                        statusMessage = null
                        return@Button
                    }
                    val t = token
                    if (t == null) {
                        errorMessage = "Sesi login tidak tersedia"
                        return@Button
                    }
                    scope.launch {
                        loading = true
                        errorMessage = null
                        statusMessage = null
                        val res = runCatching {
                            ApiClient.service.updateProfile(
                                "Bearer $t",
                                ProfileUpdateRequest(name = trimmed, photoUrl = photoUri?.toString())
                            )
                        }.getOrNull()
                        if (res?.isSuccessful == true) {
                            statusMessage = "Profil berhasil diperbarui"
                        } else {
                            errorMessage = res?.errorBody()?.string() ?: "Gagal memperbarui profil"
                        }
                        loading = false
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("SIMPAN PERUBAHAN")
            }
            OutlinedButton(onClick = onChangePassword, modifier = Modifier.fillMaxWidth()) {
                Text("GANTI PASSWORD")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordScreen(onBack: () -> Unit, onSave: () -> Unit) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ganti Password") },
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
            Text("Buat Password Baru", style = MaterialTheme.typography.titleLarge)
            Text("Gunakan minimal 8 karakter")
            OutlinedTextField(oldPassword, { oldPassword = it }, Modifier.fillMaxWidth(), label = { Text("Password Lama") }, singleLine = true)
            OutlinedTextField(newPassword, { newPassword = it }, Modifier.fillMaxWidth(), label = { Text("Password Baru") }, singleLine = true)
            OutlinedTextField(confirmation, { confirmation = it }, Modifier.fillMaxWidth(), label = { Text("Ulangi Password Baru") }, singleLine = true)
            errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = {
                    when {
                        oldPassword.isBlank() -> errorMessage = "Password lama wajib diisi"
                        newPassword.length < 8 -> errorMessage = "Password baru minimal 8 karakter"
                        newPassword != confirmation -> errorMessage = "Konfirmasi password tidak cocok"
                        else -> {
                            errorMessage = null
                            onSave()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("PERBARUI PASSWORD")
            }
        }
    }
}
