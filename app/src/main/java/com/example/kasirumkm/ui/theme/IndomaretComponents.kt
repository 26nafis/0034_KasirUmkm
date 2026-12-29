package com.example.kasirumkm.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/**
 * Pita horizontal khas retail bergaya Indomaret:
 * Merah di atas, garis putih tipis di tengah, Kuning di bawah.
 */
@Composable
fun IndomaretStripeBar(
    bandHeight: Dp = 4.dp,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bandHeight)
                .background(IndomaretRed)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Color.White)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bandHeight)
                .background(IndomaretYellow)
        )
    }
}

/**
 * State pemberitahuan standar untuk setiap aksi CRUD (sukses maupun gagal).
 */
data class CrudAlertState(
    val title: String,
    val message: String,
    val isError: Boolean = false
)

/**
 * Mengekstrak pesan dari respons JSON backend dan menerjemahkan error teknis/bahasa Inggris
 * (MySQL, HTTP, jaringan) menjadi pesan bahasa Indonesia yang sopan dan mudah dipahami.
 */
fun parseCrudError(raw: String?, fallback: String): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isBlank()) return fallback
    val extracted = Regex("\"message\"\\s*:\\s*\"([^\"]+)\"")
        .find(trimmed)
        ?.groupValues
        ?.getOrNull(1)
        ?.takeIf { it.isNotBlank() }
        ?: trimmed

    val lower = extracted.lowercase()
    return when {
        lower.contains("duplicate entry") && (lower.contains("email") || lower.contains("users")) ->
            "Email sudah terdaftar. Silakan gunakan alamat email lain."
        lower.contains("duplicate entry") && (lower.contains("code") || lower.contains("products")) ->
            "Kode produk sudah digunakan. Silakan gunakan kode produk lain."
        lower.contains("duplicate entry") && lower.contains("categor") ->
            "Nama kategori sudah ada. Silakan gunakan nama kategori lain."
        lower.contains("duplicate entry") ->
            "Data yang dimasukkan sudah terdaftar. Silakan periksa kembali."
        lower.contains("foreign key constraint") || lower.contains("cannot delete or update a parent row") ->
            "Data tidak dapat dihapus karena masih digunakan oleh data lain."
        lower.contains("data too long") ->
            "Data terlalu panjang. Mohon perpendek teks atau pilih foto berukuran lebih kecil."
        lower.contains("failed to connect") || lower.contains("unable to resolve host") || lower.contains("econnrefused") ->
            "Tidak dapat terhubung ke server. Pastikan server aktif dan koneksi jaringan stabil."
        lower.contains("timeout") ->
            "Waktu koneksi ke server habis. Silakan coba beberapa saat lagi."
        lower.contains("unauthorized") ->
            "Sesi login Anda telah berakhir. Silakan masuk kembali."
        lower.contains("forbidden") ->
            "Anda tidak memiliki hak akses untuk melakukan tindakan ini."
        else -> extracted
    }
}

/**
 * Dialog alert pemberitahuan modern berbahasa Indonesia untuk seluruh aksi CRUD.
 */
@Composable
fun CrudAlertDialog(
    alert: CrudAlertState?,
    onDismiss: () -> Unit
) {
    if (alert == null) return
    val accentColor = if (alert.isError) IndomaretRed else SuccessGreen
    val badgeBg = if (alert.isError) Color(0xFFFDECEC) else Color(0xFFE7F6EC)
    val buttonColor = if (alert.isError) IndomaretRed else IndomaretBlue

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            tonalElevation = 6.dp,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                IndomaretStripeBar(bandHeight = 3.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (alert.isError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = alert.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (alert.isError) IndomaretRed else IndomaretBlue,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = alert.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonColor,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text(
                            text = if (alert.isError) "Mengerti" else "OK",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dialog form & konfirmasi modern bertema Indomaret untuk seluruh aksi Tambah/Ubah/Hapus.
 */
@Composable
fun IndomaretFormDialog(
    title: String,
    subtitle: String? = null,
    confirmText: String = "SIMPAN",
    dismissText: String = "BATAL",
    isDestructive: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val headerBg = if (isDestructive) IndomaretRed else IndomaretBlue
    val confirmBg = if (isDestructive) IndomaretRed else IndomaretBlue

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            tonalElevation = 6.dp,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBg)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
                IndomaretStripeBar(bandHeight = 3.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    content()
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text(dismissText, fontWeight = FontWeight.SemiBold, color = DarkText)
                        }
                        Button(
                            onClick = onConfirm,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = confirmBg,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text(confirmText, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
