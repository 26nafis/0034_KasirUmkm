package com.example.kasirumkm.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.TransactionListDto
import com.example.kasirumkm.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private fun formatTxDateQuery(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

private fun formatTxRupiah(value: Double): String =
    "Rp" + String.format(Locale.US, "%,.0f", value).replace(',', '.')

private fun formatTxTimestamp(raw: String?): String {
    if (raw.isNullOrBlank()) return "-"
    val trimmed = raw.trim()
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'" to true,
        "yyyy-MM-dd'T'HH:mm:ss'Z'" to true,
        "yyyy-MM-dd HH:mm:ss" to false,
        "yyyy-MM-dd" to false
    )
    for ((pattern, isUtc) in patterns) {
        val parsed = runCatching {
            SimpleDateFormat(pattern, Locale.US).apply {
                if (isUtc) timeZone = TimeZone.getTimeZone("UTC")
            }.parse(trimmed)
        }.getOrNull()
        if (parsed != null) {
            return SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID")).format(parsed)
        }
    }
    return trimmed
}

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
    val formatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")) }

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
            errorMessage = parseCrudError(
                response?.errorBody()?.string() ?: result.exceptionOrNull()?.message,
                "Gagal memuat riwayat transaksi."
            )
        }
        loading = false
    }

    val filtered = apiTransactions.filter { t ->
        val q = search.trim()
        q.isBlank() ||
            t.number.contains(q, true) ||
            (t.customer ?: "Umum").contains(q, true) ||
            (t.cashier ?: "").contains(q, true) ||
            (t.payment_method ?: "").contains(q, true)
    }
    val validTotal = filtered.filter { !it.status.equals("DIBATALKAN", true) }.sumOf { it.total }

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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Transaksi",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Riwayat penjualan & detail struk",
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Surface(
                color = IndomaretYellow,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "${filtered.size} TRX",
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
            errorMessage?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFDECEC)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(msg, color = IndomaretRed, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                }
            }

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
                placeholder = { Text("Cari nomor transaksi, pelanggan, metode...") },
                singleLine = true
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Hari ini", "7 hari", "1 bulan").forEach { item ->
                    FilterChip(
                        selected = period == item,
                        onClick = {
                            period = item
                            selectedDate = null
                        },
                        label = { Text(item, fontWeight = if (period == item) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IndomaretBlue,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White
                        )
                    )
                }
                FilterChip(
                    selected = period == "Tanggal",
                    onClick = {
                        period = "Tanggal"
                        showDatePicker = true
                    },
                    label = {
                        Text(
                            selectedDate?.let { formatter.format(Date(it)) } ?: "Pilih tanggal",
                            fontWeight = if (period == "Tanggal") FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = IndomaretBlue,
                        selectedLabelColor = Color.White,
                        containerColor = Color.White
                    )
                )
            }

            // Ringkasan Cepat Periode
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(IndomaretBlueSoft)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total Omzet ($period)", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                    Text(
                        text = formatTxRupiah(validTotal),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = IndomaretBlue
                    )
                }
                Text(
                    text = "${filtered.size} transaksi",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = IndomaretBlue
                )
            }

            if (filtered.isEmpty() && !loading) {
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
                        Icon(
                            Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = SecondaryText,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Belum ada transaksi pada periode ini",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkText
                        )
                        Text(
                            "Transaksi yang selesai di layar Kasir akan tampil di sini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (isCancelled) Color(0xFFFDECEC) else IndomaretBlueSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                        contentDescription = "Transaksi",
                                        tint = if (isCancelled) IndomaretRed else IndomaretBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tx.number,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${tx.customer ?: "Umum"} • ${tx.cashier ?: "Kasir"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formatTxTimestamp(tx.created_at),
                                        fontSize = 11.sp,
                                        color = SecondaryText
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            color = IndomaretYellowSoft,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = tx.payment_method ?: "TUNAI",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DarkText,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Surface(
                                            color = if (isCancelled) Color(0xFFFDECEC) else Color(0xFFE7F6EC),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = tx.status ?: "SELESAI",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCancelled) IndomaretRed else SuccessGreen,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatTxRupiah(tx.total),
                                        fontWeight = FontWeight.Bold,
                                        color = IndomaretBlue,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = "Lihat detail",
                                        tint = SecondaryText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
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
