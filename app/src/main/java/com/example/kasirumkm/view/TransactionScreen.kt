package com.example.kasirumkm.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.TransactionListDto
import com.example.kasirumkm.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun formatTxDateQuery(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

private fun formatTxRupiah(value: Double): String =
    "Rp" + String.format(Locale.US, "%,.0f", value).replace(',', '.')

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionScreen(token: String? = null, onTransactionClick: (String) -> Unit) {
    var search by remember { mutableStateOf("") }
    var period by remember { mutableStateOf("Hari ini") }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf<Long?>(null) }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val today = remember { Calendar.getInstance() }
    val formatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    val now = System.currentTimeMillis()
    val startOfToday = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    // RB-05: 7 hari = hari ini + 6 hari kalender sebelumnya
    val periodStart = when (period) {
        "Hari ini" -> startOfToday
        "7 hari" -> startOfToday - 6L * 24 * 60 * 60 * 1000
        "1 bulan" -> startOfToday - 30L * 24 * 60 * 60 * 1000
        "Tanggal" -> selectedDate ?: startOfToday
        else -> startOfToday
    }
    val periodEnd = if (period == "Tanggal") periodStart else now

    var apiTransactions by remember { mutableStateOf<List<TransactionListDto>>(emptyList()) }
    LaunchedEffect(token, period, selectedDate) {
        val t = token ?: return@LaunchedEffect
        loading = true
        errorMessage = null
        val from = formatTxDateQuery(periodStart)
        val to = formatTxDateQuery(periodEnd)
        val result = runCatching { ApiClient.service.transactions("Bearer $t", from, to) }
        val response = result.getOrNull()
        if (response?.isSuccessful == true) {
            apiTransactions = response.body().orEmpty()
        } else {
            errorMessage = response?.errorBody()?.string()
                ?: result.exceptionOrNull()?.message
                ?: "Gagal memuat riwayat transaksi"
        }
        loading = false
    }

    val filtered = apiTransactions.filter { t ->
        val q = search.trim()
        q.isBlank() ||
            t.number.contains(q, true) ||
            (t.customer ?: "Umum").contains(q, true) ||
            (t.payment_method ?: "").contains(q, true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(IndomaretBlue)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                "Transaksi",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Riwayat penjualan",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodySmall
            )
        }
        IndomaretStripeBar(bandHeight = 4.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            errorMessage?.let { Text(it, color = IndomaretRed, style = MaterialTheme.typography.bodySmall) }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari", tint = SecondaryText) },
                placeholder = { Text("Cari nomor transaksi / pelanggan...") },
                singleLine = true
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Hari ini", "7 hari", "1 bulan").forEach { item ->
                    FilterChip(
                        selected = period == item,
                        onClick = {
                            period = item
                            selectedDate = null
                        },
                        label = { Text(item) }
                    )
                }
                FilterChip(
                    selected = period == "Tanggal",
                    onClick = {
                        period = "Tanggal"
                        showDatePicker = true
                    },
                    label = { Text(selectedDate?.let { formatter.format(it) } ?: "Tanggal") }
                )
            }

            if (filtered.isEmpty() && !loading) {
                Text("Belum ada transaksi pada periode ini", color = SecondaryText)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtered, key = { it.id }) { tx ->
                        val isCancelled = tx.status.equals("DIBATALKAN", ignoreCase = true)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTransactionClick(tx.id.toString()) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            ListItem(
                                headlineContent = {
                                    Text(tx.number, fontWeight = FontWeight.Bold, color = DarkText)
                                },
                                supportingContent = {
                                    Text(
                                        "${tx.customer ?: "Umum"} • ${tx.payment_method ?: "TUNAI"} • ${tx.created_at ?: "-"}",
                                        color = SecondaryText
                                    )
                                },
                                trailingContent = {
                                    Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                                        Text(
                                            formatTxRupiah(tx.total),
                                            fontWeight = FontWeight.Bold,
                                            color = IndomaretBlue
                                        )
                                        Text(
                                            tx.status ?: "SELESAI",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isCancelled) IndomaretRed else SuccessGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = selectedDate ?: today.timeInMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDate = state.selectedDateMillis
                    period = "Tanggal"
                    showDatePicker = false
                }) { Text("PILIH") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("BATAL") }
            }
        ) { DatePicker(state) }
    }
}
