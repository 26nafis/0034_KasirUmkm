package com.example.kasirumkm.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.TransactionListDto
import com.example.kasirumkm.repositori.TransactionStore
import com.example.kasirumkm.ui.theme.PrimaryBlue
import com.example.kasirumkm.ui.theme.SecondaryText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionScreen(token: String? = null, onTransactionClick: (String) -> Unit) {
    var search by remember { mutableStateOf("") }
    var period by remember { mutableStateOf("Hari ini") }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf<Long?>(null) }
    val today = remember { Calendar.getInstance() }
    val formatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val sampleTransactions = listOf(
        "TRX-20261111-0002" to "Andi Pratama • 14:30 • Rp35.000",
        "TRX-20261111-0001" to "Umum • 13:05 • Rp20.000",
        "TRX-20261111-0000" to "Rina Lestari • 11:20 • Rp42.000"
    )
    val now = System.currentTimeMillis()
    val startOfToday = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val periodStart = when (period) {
        "Hari ini" -> startOfToday
        "7 hari" -> now - 7L * 24 * 60 * 60 * 1000
        "1 bulan" -> now - 30L * 24 * 60 * 60 * 1000
        "Tanggal" -> selectedDate ?: startOfToday
        else -> 0L
    }
    val periodEnd = if (period == "Tanggal") periodStart + 24L * 60 * 60 * 1000 else now + 1
    var apiTransactions by remember { mutableStateOf<List<TransactionListDto>>(emptyList()) }
    LaunchedEffect(token, period, selectedDate) {
        if (token != null) {
            val response = runCatching { ApiClient.service.transactions("Bearer $token") }.getOrNull()
            apiTransactions = response?.body().orEmpty()
        }
    }
    val storedTransactions = apiTransactions.map { t ->
        t.id.toString() to "${t.number} • ${t.created_at ?: "-"} • ${t.payment_method ?: "TUNAI"} • ${t.status ?: "SELESAI"} • Rp${t.total}"
    }
    // Detail transaksi harus selalu memakai ID numerik dari database, bukan nomor dummy/local.
    val transactions = storedTransactions
    val visibleTransactions = transactions.filter { it.first.toLongOrNull() != null }
    val filtered = visibleTransactions.filter { it.first.contains(search, true) || it.second.contains(search, true) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Transaksi", style = MaterialTheme.typography.headlineSmall)
        Text("Riwayat penjualan", color = SecondaryText)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Cari kode / pelanggan...") }, singleLine = true
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Hari ini", "7 hari", "1 bulan").forEach { item ->
                FilterChip(selected = period == item, onClick = { period = item
selectedDate = null }, label = { Text(item) })
            }
            FilterChip(
                selected = period == "Tanggal",
                onClick = { period = "Tanggal"
showDatePicker = true },
                label = { Text(selectedDate?.let { formatter.format(it) } ?: "Pilih tanggal") }
            )
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { transaction ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onTransactionClick(transaction.first) },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    ListItem(
                        headlineContent = { Text(transaction.first) },
                        supportingContent = { Text(transaction.second) },
                    )
                }
            }
        }
    }
    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = selectedDate ?: today.timeInMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { selectedDate = state.selectedDateMillis
period = "Tanggal"
showDatePicker = false }) { Text("PILIH") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("BATAL") } }
        ) { DatePicker(state = state) }
    }
}
