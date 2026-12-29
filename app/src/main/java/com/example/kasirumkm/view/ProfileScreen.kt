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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.ProfileUpdateRequest
import com.example.kasirumkm.room.User
import com.example.kasirumkm.ui.theme.*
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
                alertState = CrudAlertState("Foto Dipilih", "Tekan SIMPAN PERUBAHAN untuk menyimpan foto profil baru.")
            } else {
                alertState = CrudAlertState("Gagal", "Gagal membaca gambar yang dipilih.", isError = true)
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
                    "Profil & Pengaturan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "Kelola identitas akun & keamanan",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
        IndomaretStripeBar(bandHeight = 4.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = IndomaretBlue)

            // Kartu Foto & Identitas
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .border(3.dp, IndomaretYellow, CircleShape)
                            .background(IndomaretBlueSoft),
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
                            Text(
                                initials,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = IndomaretBlue
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        displayName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(email, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    Spacer(Modifier.height(6.dp))
                    Surface(color = IndomaretYellow, shape = RoundedCornerShape(50)) {
                        Text(
                            text = roleLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { photoPicker.launch("image/*") },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = IndomaretBlue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Ganti Foto Profil", color = IndomaretBlue, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Kartu Form Edit Profil
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Informasi Akun",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text("Nama Pengguna") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text("Email") },
                        readOnly = true,
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val trimmed = displayName.trim()
                            if (trimmed.isBlank()) {
                                alertState = CrudAlertState("Validasi Gagal", "Nama pengguna wajib diisi.", isError = true)
                                return@Button
                            }
                            val t = token
                            if (t == null) {
                                alertState = CrudAlertState("Gagal", "Sesi login tidak tersedia.", isError = true)
                                return@Button
                            }
                            scope.launch {
                                loading = true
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
                                    alertState = CrudAlertState("Berhasil", "Profil berhasil diperbarui.")
                                } else {
                                    val msg = parseCrudError(res?.errorBody()?.string(), "Gagal memperbarui profil.")
                                    alertState = CrudAlertState("Gagal Memperbarui", msg, isError = true)
                                }
                                loading = false
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IndomaretBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("SIMPAN PERUBAHAN", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onChangePassword,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = IndomaretBlue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("GANTI PASSWORD", color = IndomaretBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    CrudAlertDialog(alert = alertState, onDismiss = { alertState = null })
}

@Composable
fun ChangePasswordScreen(onBack: () -> Unit, onSave: () -> Unit) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }
    var finishOnDismiss by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceGray)
    ) {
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
                    "Ganti Password",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "Gunakan minimal 8 karakter",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
        IndomaretStripeBar(bandHeight = 4.dp)

        Column(modifier = Modifier.padding(16.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Buat Password Baru", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkText)
                    OutlinedTextField(
                        value = oldPassword,
                        onValueChange = { oldPassword = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text("Password Lama") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text("Password Baru") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = confirmation,
                        onValueChange = { confirmation = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text("Ulangi Password Baru") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            when {
                                oldPassword.isBlank() -> {
                                    alertState = CrudAlertState("Validasi Gagal", "Password lama wajib diisi.", isError = true)
                                }
                                newPassword.length < 8 -> {
                                    alertState = CrudAlertState("Validasi Gagal", "Password baru minimal 8 karakter.", isError = true)
                                }
                                newPassword != confirmation -> {
                                    alertState = CrudAlertState("Validasi Gagal", "Konfirmasi password tidak cocok.", isError = true)
                                }
                                else -> {
                                    finishOnDismiss = true
                                    alertState = CrudAlertState("Berhasil", "Password berhasil diperbarui.")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IndomaretBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Text("PERBARUI PASSWORD", fontWeight = FontWeight.Bold)
                    }
                }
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
