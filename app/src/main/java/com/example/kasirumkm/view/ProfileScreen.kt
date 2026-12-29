package com.example.kasirumkm.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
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
import com.example.kasirumkm.ui.theme.CrudAlertDialog
import com.example.kasirumkm.ui.theme.CrudAlertState
import com.example.kasirumkm.ui.theme.parseCrudError
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

internal fun decodeScaledBitmapFromUri(context: Context, uri: Uri, maxDim: Int = 256): Bitmap? {
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val srcW = bounds.outWidth
        val srcH = bounds.outHeight
        if (srcW <= 0 || srcH <= 0) {
            return@runCatching context.contentResolver.openInputStream(uri)?.use(BitmapFactory::decodeStream)
        }
        var sample = 1
        while (max(srcW / sample, srcH / sample) > maxDim * 2) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val raw = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
            ?: return@runCatching null
        val largest = max(raw.width, raw.height)
        if (largest <= maxDim) {
            raw
        } else {
            val scale = maxDim.toFloat() / largest.toFloat()
            val w = max(1, (raw.width * scale).roundToInt())
            val h = max(1, (raw.height * scale).roundToInt())
            Bitmap.createScaledBitmap(raw, w, h, true)
        }
    }.getOrNull()
}

internal fun encodeBitmapToDataUrl(bitmap: Bitmap, quality: Int = 75): String {
    val out = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
    val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    return "data:image/jpeg;base64,$encoded"
}

internal fun decodeProfilePhoto(context: Context, rawPhotoUrl: String?): Bitmap? {
    if (rawPhotoUrl.isNullOrBlank()) return null
    val trimmed = rawPhotoUrl.trim()
    return runCatching {
        when {
            trimmed.startsWith("data:image", ignoreCase = true) && trimmed.contains(",") -> {
                val base64Part = trimmed.substringAfter(",")
                val bytes = Base64.decode(base64Part, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
            trimmed.startsWith("file://") -> {
                val path = Uri.parse(trimmed).path ?: return@runCatching null
                BitmapFactory.decodeFile(path)
            }
            trimmed.startsWith("/") -> BitmapFactory.decodeFile(trimmed)
            else -> decodeScaledBitmapFromUri(context, Uri.parse(trimmed), 256)
        }
    }.getOrNull()
}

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
    var photoPayload by remember { mutableStateOf<String?>(null) }
    var photoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }

    val cacheFile = remember(email) { File(context.filesDir, "profile_photo_${email.hashCode()}.jpg") }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val bmp = decodeScaledBitmapFromUri(context, uri, 256)
            if (bmp != null) {
                photoBitmap = bmp
                photoPayload = encodeBitmapToDataUrl(bmp)
                runCatching {
                    cacheFile.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 85, it) }
                }
                errorMessage = null
                statusMessage = "Foto dipilih. Tekan SIMPAN PERUBAHAN untuk menyimpan."
            } else {
                errorMessage = "Gagal membaca gambar yang dipilih"
            }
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
                val loaded = decodeProfilePhoto(context, dto.photoUrl)
                if (loaded != null) {
                    photoBitmap = loaded
                    photoPayload = dto.photoUrl
                } else if (cacheFile.exists()) {
                    photoBitmap = runCatching { BitmapFactory.decodeFile(cacheFile.absolutePath) }.getOrNull()
                }
            }
        } else if (cacheFile.exists()) {
            photoBitmap = runCatching { BitmapFactory.decodeFile(cacheFile.absolutePath) }.getOrNull()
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
                        alertState = CrudAlertState("Validasi Gagal", "Nama pengguna wajib diisi.", isError = true)
                        return@Button
                    }
                    val t = token
                    if (t == null) {
                        errorMessage = "Sesi login tidak tersedia"
                        alertState = CrudAlertState("Gagal", "Sesi login tidak tersedia.", isError = true)
                        return@Button
                    }
                    scope.launch {
                        loading = true
                        errorMessage = null
                        statusMessage = null
                        val res = runCatching {
                            ApiClient.service.updateProfile(
                                "Bearer $t",
                                ProfileUpdateRequest(name = trimmed, photoUrl = photoPayload)
                            )
                        }.getOrNull()
                        if (res?.isSuccessful == true) {
                            val updatedUrl = res.body()?.photoUrl
                            if (!updatedUrl.isNullOrBlank()) {
                                decodeProfilePhoto(context, updatedUrl)?.let { photoBitmap = it }
                            }
                            statusMessage = "Profil berhasil diperbarui"
                            alertState = CrudAlertState("Berhasil", "Profil berhasil diperbarui.")
                        } else {
                            val msg = parseCrudError(res?.errorBody()?.string(), "Gagal memperbarui profil.")
                            errorMessage = msg
                            alertState = CrudAlertState("Gagal Memperbarui", msg, isError = true)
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

    CrudAlertDialog(alert = alertState, onDismiss = { alertState = null })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordScreen(onBack: () -> Unit, onSave: () -> Unit) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }
    var finishOnDismiss by remember { mutableStateOf(false) }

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
                        oldPassword.isBlank() -> {
                            errorMessage = "Password lama wajib diisi"
                            alertState = CrudAlertState("Validasi Gagal", "Password lama wajib diisi.", isError = true)
                        }
                        newPassword.length < 8 -> {
                            errorMessage = "Password baru minimal 8 karakter"
                            alertState = CrudAlertState("Validasi Gagal", "Password baru minimal 8 karakter.", isError = true)
                        }
                        newPassword != confirmation -> {
                            errorMessage = "Konfirmasi password tidak cocok"
                            alertState = CrudAlertState("Validasi Gagal", "Konfirmasi password tidak cocok.", isError = true)
                        }
                        else -> {
                            errorMessage = null
                            finishOnDismiss = true
                            alertState = CrudAlertState("Berhasil", "Password berhasil diperbarui.")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("PERBARUI PASSWORD")
            }
        }
    }

    CrudAlertDialog(
        alert = alertState,
        onDismiss = {
            val shouldFinish = finishOnDismiss
            alertState = null
            finishOnDismiss = false
            if (shouldFinish) onSave()
        }
    )
}
