package com.example.kasirumkm.view

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ReceiptData
import com.example.kasirumkm.ui.theme.PrimaryBlue
import com.example.kasirumkm.ui.theme.SuccessGreen
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptScreen(
    receipt: ReceiptData?,
    onBack: () -> Unit,
    onNewTransaction: () -> Unit
) {
    val context = LocalContext.current
    var saveMessage by remember { mutableStateOf<String?>(null) }
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Transaksi Berhasil") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
                }
            }
        )
    }) { padding ->
        if (receipt == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Data transaksi tidak ditemukan")
            }
        } else {
            Column(
                Modifier.fillMaxSize().padding(padding).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFE3F2D9)
                ) {
                    Icon(Icons.Default.Check, "Berhasil", tint = SuccessGreen, modifier = Modifier.padding(16.dp))
                }
                Spacer(Modifier.height(14.dp))
                Column(
                    Modifier.fillMaxWidth().border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)).padding(18.dp)
                ) {
                    Text("KEDAI KOPI UMKM", style = MaterialTheme.typography.titleLarge, modifier = Modifier.align(Alignment.CenterHorizontally))
                    Text(receipt.number, modifier = Modifier.align(Alignment.CenterHorizontally), color = Color.Gray)
                    Text("${receipt.time} · ${receipt.cashier}", modifier = Modifier.align(Alignment.CenterHorizontally), color = Color.Gray)
                    HorizontalDivider(Modifier.padding(vertical = 14.dp))
                    receipt.items.forEach { item ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${item.product.name} ×${item.quantity}")
                            Text("Rp${item.product.price * item.quantity}")
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    ReceiptRow("Total", receipt.total, true)
                    ReceiptRow("Bayar (Tunai)", receipt.paid)
                    ReceiptRow("Kembalian", receipt.change)
                    Spacer(Modifier.height(14.dp))
                    Text("Terima kasih", modifier = Modifier.align(Alignment.CenterHorizontally))
                }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            val dir = context.getExternalFilesDir(null) ?: context.filesDir
                            val file = File(dir, "struk_${receipt.number}.txt")
                            val content = buildString {
                                appendLine("KEDAI KOPI UMKM")
                                appendLine("${receipt.number} | ${receipt.time} | ${receipt.cashier}")
                                receipt.items.forEach { item ->
                                    appendLine("${item.product.name} x${item.quantity} = Rp${item.product.price * item.quantity}")
                                }
                                appendLine("Total: Rp${receipt.total}")
                            }
                            runCatching { file.writeText(content) }
                                .onSuccess { saveMessage = "Struk tersimpan: ${file.name}" }
                                .onFailure { saveMessage = "Gagal menyimpan: ${it.message}" }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Simpan Struk") }
                    Button(onClick = onNewTransaction, modifier = Modifier.weight(1f)) { Text("Transaksi Baru") }
                }
                saveMessage?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: Long, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium)
        Text("Rp$value", style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium)
    }
}
