package com.example.kasirumkm.view

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.DashboardDailyDto
import com.example.kasirumkm.repositori.TransactionListDto
import com.example.kasirumkm.ui.theme.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private fun reportDate(millis: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
private fun reportRupiah(value: Double) = "Rp" + String.format(Locale.US, "%,.0f", value).replace(',', '.')

private fun reportCompactRupiah(value: Double): String = when {
    value >= 1_000_000.0 -> String.format(Locale.US, "%.1fjt", value / 1_000_000.0).replace(".0jt", "jt")
    value >= 1_000.0 -> String.format(Locale.US, "%.0frb", value / 1_000.0)
    value > 0.0 -> value.toLong().toString()
    else -> "0"
}

private fun formatReportTimestamp(raw: String?): String {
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

private fun formatReportShortDate(raw: String): String {
    val trimmed = raw.trim()
    val parsed = if (trimmed.contains("T")) {
        runCatching {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.parse(trimmed)
        }.getOrNull()
    } else {
        runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(trimmed.take(10)) }.getOrNull()
    }
    return if (parsed != null) {
        SimpleDateFormat("dd/MM", Locale.US).format(parsed)
    } else {
        trimmed.take(5)
    }
}

fun buildSalesCsv(
    period: String,
    rows: List<TransactionListDto>,
    totalRevenue: Double,
    totalExpense: Double
): String {
    val sb = StringBuilder()
    sb.appendLine("Periode,$period")
    sb.appendLine("Total Omzet,${totalRevenue.toLong()}")
    sb.appendLine("Total Pengeluaran,${totalExpense.toLong()}")
    sb.appendLine("Laba Bersih,${(totalRevenue - totalExpense).toLong()}")
    sb.appendLine()
    sb.appendLine("Nomor Transaksi,Pelanggan,Tanggal,Metode,Total")
    rows.forEach { row ->
        val customer = (row.customer ?: "Umum").replace(",", " ")
        val date = (row.created_at ?: "-").replace(",", " ")
        val method = (row.payment_method ?: "TUNAI").replace(",", " ")
        sb.appendLine("${row.number},$customer,$date,$method,${row.total.toLong()}")
    }
    return sb.toString()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesReportScreen(token: String?, onBack: () -> Unit) {
    var period by remember { mutableStateOf("Hari ini") }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf<Long?>(null) }
    val now = System.currentTimeMillis()
    val startToday = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val start = when (period) {
        "Hari ini" -> startToday
        "7 hari" -> startToday - 6L * 24 * 60 * 60 * 1000
        "1 bulan" -> now - 30L * 24 * 60 * 60 * 1000
        "Tanggal" -> selectedDate ?: startToday
        else -> startToday
    }
    val end = if (period == "Tanggal") start + 24L * 60 * 60 * 1000 else now + 1

    var rows by remember { mutableStateOf<List<TransactionListDto>>(emptyList()) }
    var dailyRows by remember { mutableStateOf<List<DashboardDailyDto>>(emptyList()) }
    var total by remember { mutableStateOf(0.0) }
    var totalExpense by remember { mutableStateOf(0.0) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun reload() {
        val t = token ?: return
        scope.launch {
            loading = true
            error = null
            val from = reportDate(start)
            val to = reportDate(end)
            val report = runCatching { ApiClient.service.salesReport("Bearer $t", from, to) }
            val reportBody = report.getOrNull()?.body()
            total = reportBody?.summary?.totalSales ?: 0.0
            dailyRows = reportBody?.daily.orEmpty()
            rows = runCatching { ApiClient.service.transactions("Bearer $t", from, to) }
                .getOrNull()?.body().orEmpty().filter { it.status == "SELESAI" }
            val expenses = runCatching { ApiClient.service.expenses("Bearer $t") }
                .getOrNull()?.body().orEmpty()
            totalExpense = expenses
                .filter { e ->
                    val d = e.expenseDate?.take(10)
                    d != null && d >= from && d <= to
                }
                .sumOf { it.amount }
            if (report.isFailure) {
                error = parseCrudError(report.exceptionOrNull()?.message, "Laporan penjualan gagal dimuat.")
            }
            loading = false
        }
    }

    val netProfit = total - totalExpense
    val avgPerTx = if (rows.isNotEmpty()) total / rows.size else 0.0
    val selectedDateLabel = remember(selectedDate) {
        selectedDate?.let { SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(it)) }
    }
    val periodSubtitle = if (period == "Tanggal" && selectedDateLabel != null) {
        "Tanggal: $selectedDateLabel"
    } else {
        "Periode: $period"
    }

    LaunchedEffect(token, period, selectedDate) { reload() }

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
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Color.White
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Laporan Penjualan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = periodSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
        IndomaretStripeBar(bandHeight = 4.dp)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                if (loading) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        color = IndomaretBlue
                    )
                }
                error?.let { msg ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDECEC)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = msg,
                            color = IndomaretRed,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                Text(
                    text = "Filter Periode",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Hari ini", "7 hari", "1 bulan").forEach { label ->
                        FilterChip(
                            selected = period == label,
                            onClick = {
                                period = label
                                selectedDate = null
                            },
                            label = { Text(label, fontWeight = if (period == label) FontWeight.Bold else FontWeight.Normal) },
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
                                selectedDateLabel ?: "Pilih tanggal",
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
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReportKpiCard(
                        title = "Total Omzet",
                        value = rupiah(total),
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        accentColor = IndomaretBlue,
                        iconBg = IndomaretBlueSoft,
                        modifier = Modifier.weight(1f)
                    )
                    ReportKpiCard(
                        title = "Transaksi",
                        value = "${rows.size}",
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        accentColor = DarkText,
                        iconBg = IndomaretYellowSoft,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReportKpiCard(
                        title = "Pengeluaran",
                        value = rupiah(totalExpense),
                        icon = Icons.AutoMirrored.Filled.TrendingDown,
                        accentColor = IndomaretRed,
                        iconBg = Color(0xFFFDECEC),
                        modifier = Modifier.weight(1f)
                    )
                    val profitColor = if (netProfit >= 0) SuccessGreen else IndomaretRed
                    val profitBg = if (netProfit >= 0) Color(0xFFE7F6EC) else Color(0xFFFDECEC)
                    ReportKpiCard(
                        title = "Laba Bersih",
                        value = rupiah(netProfit),
                        icon = Icons.Default.AccountBalanceWallet,
                        accentColor = profitColor,
                        iconBg = profitBg,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                ReportChartCard(
                    periodLabel = periodSubtitle,
                    total = total,
                    txCount = rows.size,
                    avgPerTx = avgPerTx,
                    daily = dailyRows
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar Transaksi Valid",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        text = "${rows.size} transaksi",
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryText
                    )
                }
            }

            if (rows.isEmpty() && !loading) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Text(
                            text = "Belum ada transaksi selesai pada periode ini.",
                            color = SecondaryText,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(rows, key = { it.id }) { row ->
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = row.number,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${row.customer ?: "Umum"} • ${formatReportTimestamp(row.created_at)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = rupiah(row.total),
                                    fontWeight = FontWeight.Bold,
                                    color = IndomaretBlue,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(Modifier.height(2.dp))
                                Surface(
                                    color = IndomaretBlueSoft,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = row.payment_method ?: "TUNAI",
                                        color = IndomaretBlue,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        val from = reportDate(start)
                        val to = reportDate(end)
                        val csv = buildSalesCsv(period, rows, total, totalExpense)
                        val dir = context.getExternalFilesDir(null) ?: context.filesDir
                        val file = File(dir, "laporan_kasirumkm_${from}_${to}.csv")
                        runCatching { file.writeText(csv) }
                            .onSuccess {
                                alertState = CrudAlertState(
                                    title = "Ekspor Berhasil",
                                    message = "Laporan CSV berhasil disimpan dengan nama:\n${file.name}"
                                )
                            }
                            .onFailure {
                                alertState = CrudAlertState(
                                    title = "Ekspor Gagal",
                                    message = "Gagal menyimpan laporan CSV: ${it.message}",
                                    isError = true
                                )
                            }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IndomaretBlue,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("EKSPOR LAPORAN CSV", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = selectedDate ?: now)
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

    CrudAlertDialog(alert = alertState, onDismiss = { alertState = null })
}

private fun rupiah(value: Double) = reportRupiah(value)

@Composable
private fun ReportKpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    iconBg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReportChartCard(
    periodLabel: String,
    total: Double,
    txCount: Int,
    avgPerTx: Double,
    daily: List<DashboardDailyDto>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Grafik Penjualan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        text = periodLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
                Surface(
                    color = IndomaretYellowSoft,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Rata-rata ${rupiah(avgPerTx)}",
                        color = DarkText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            if (daily.isEmpty() || total <= 0.0) {
                Text(
                    text = "Belum ada penjualan pada periode ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
            } else {
                val displayRows = daily.takeLast(7)
                val maxVal = displayRows.maxOfOrNull { it.total }?.coerceAtLeast(1.0) ?: 1.0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    displayRows.forEach { d ->
                        val barH = ((d.total / maxVal) * 86).toInt().coerceIn(18, 86)
                        val capH = 7.coerceAtMost(barH / 2)
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = reportCompactRupiah(d.total),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = IndomaretBlue,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .height(90.dp)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Column(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(barH.dp)
                                        .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(capH.dp)
                                            .background(IndomaretYellow)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .background(IndomaretBlue)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = formatReportShortDate(d.date),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = DarkText,
                                maxLines = 1
                            )
                            Text(
                                text = "${d.transactions}x",
                                fontSize = 9.sp,
                                color = SecondaryText,
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = BorderGray)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Total ${rupiah(total)} dari $txCount transaksi selesai",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = SecondaryText
                )
            }
        }
    }
}
