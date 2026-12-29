package com.example.kasirumkm.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.TransactionDetailDto
import com.example.kasirumkm.ui.theme.CrudAlertDialog
import com.example.kasirumkm.ui.theme.CrudAlertState
import com.example.kasirumkm.ui.theme.IndomaretBlue
import com.example.kasirumkm.ui.theme.IndomaretStripeBar
import com.example.kasirumkm.ui.theme.SurfaceGray
import java.io.File
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun TransactionDetailScreen(token: String?, id: Long, onBack: () -> Unit) {
    var detail by remember { mutableStateOf<TransactionDetailDto?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var printMessage by remember { mutableStateOf<String?>(null) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(id, token) {
        if (token != null) {
            if (id <= 0L) {
                error = "ID transaksi tidak valid: $id"
            } else {
                val result = runCatching { ApiClient.service.transactionDetail("Bearer $token", id) }
                val response = result.getOrNull()
                detail = response?.takeIf { it.isSuccessful }?.body()
                if (detail == null) {
                    error = response?.errorBody()?.string()?.let { "Gagal memuat detail ($it)" }
                        ?: result.exceptionOrNull()?.message
                        ?: "Detail transaksi tidak ditemukan"
                }
            }
        }
    }
    val rupiah = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")) }
    rupiah.maximumFractionDigits = 0
    Column(Modifier.fillMaxSize().background(SurfaceGray).padding(horizontal = 18.dp)) {
        TextButton(onClick = onBack, modifier = Modifier.padding(top = 6.dp)) { Text("← Kembali") }
        if (error != null) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text(error!!, modifier = Modifier.padding(14.dp), color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
        detail?.let { t ->
            Text("Detail Pembelian", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Ringkasan transaksi", color = Color(0xFF667085))
            Spacer(Modifier.height(16.dp))
            Card(shape = RoundedCornerShape(22.dp), elevation = CardDefaults.cardElevation(2.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                IndomaretStripeBar(bandHeight = 3.dp)
                Column(Modifier.padding(20.dp)) {
                    Text("KASIRUMKM", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = IndomaretBlue)
                    Text("Struk Pembayaran", color = Color(0xFF667085))
                    HorizontalDivider(Modifier.padding(vertical = 14.dp))
                    Text(t.number, fontWeight = FontWeight.SemiBold)
                    Text(t.created_at ?: "-", color = Color(0xFF667085))
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        AssistChip(onClick = {}, label = { Text(t.payment_method ?: "TUNAI") })
                        Text(t.status ?: "SELESAI", color = Color(0xFF16803C), fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(16.dp))
                    t.items.forEach { item ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) { Text(item.name, fontWeight = FontWeight.SemiBold)
Text("${item.quantity} x ${rupiah.format(item.price)}", color = Color(0xFF667085)) }
                            Text(rupiah.format(item.subtotal), fontWeight = FontWeight.SemiBold)
                        }
                    }
                    HorizontalDivider(Modifier.padding(vertical = 12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Total Pembayaran", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
Text(rupiah.format(t.total), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = IndomaretBlue) }
                    Spacer(Modifier.height(10.dp))
                    Text("Kasir: ${t.cashier ?: "-"}", color = Color(0xFF667085))
                    Text("Pelanggan: ${t.customer ?: "Umum"}", color = Color(0xFF667085))
                }
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val dir = context.getExternalFilesDir(null) ?: context.filesDir
                    val file = File(dir, "struk_${t.number}.txt")
                    val lines = buildString {
                        appendLine("KASIRUMKM - STRUK PEMBAYARAN")
                        appendLine("Nomor: ${t.number}")
                        appendLine("Tanggal: ${t.created_at ?: "-"}")
                        appendLine("Kasir: ${t.cashier ?: "-"}")
                        appendLine("Pelanggan: ${t.customer ?: "Umum"}")
                        appendLine("--------------------------------")
                        t.items.forEach { item ->
                            appendLine("${item.name} (${item.quantity}x) = ${rupiah.format(item.subtotal)}")
                        }
                        appendLine("--------------------------------")
                        appendLine("Total: ${rupiah.format(t.total)}")
                    }
                    runCatching { file.writeText(lines) }
                        .onSuccess {
                            printMessage = "Struk tersimpan: ${file.name}"
                            alertState = CrudAlertState("Berhasil", "Struk berhasil disimpan (${file.name}).")
                        }
                        .onFailure {
                            printMessage = "Gagal menyimpan struk: ${it.message}"
                            alertState = CrudAlertState("Gagal", "Gagal menyimpan struk: ${it.message}", isError = true)
                        }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("CETAK ULANG STRUK", fontWeight = FontWeight.Bold) }
            printMessage?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
            }
        }
    }

    CrudAlertDialog(alert = alertState, onDismiss = { alertState = null })
}
