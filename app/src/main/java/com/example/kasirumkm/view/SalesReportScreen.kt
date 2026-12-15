package com.example.kasirumkm.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.TransactionListDto
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.Date

private fun reportDate(millis: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
private fun reportRupiah(value: Double) = "Rp" + String.format(Locale.US, "%,.0f", value).replace(',', '.')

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
    val startToday = remember { Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0)
set(Calendar.MINUTE, 0)
set(Calendar.SECOND, 0)
set(Calendar.MILLISECOND, 0) }.timeInMillis }
    val start = when (period) { "Hari ini" -> startToday
"7 hari" -> startToday - 6L * 24 * 60 * 60 * 1000
"1 bulan" -> now - 30L * 24 * 60 * 60 * 1000
"Tanggal" -> selectedDate ?: startToday
else -> startToday }
    val end = if (period == "Tanggal") start + 24L * 60 * 60 * 1000 else now + 1
    var rows by remember { mutableStateOf<List<TransactionListDto>>(emptyList()) }
    var total by remember { mutableStateOf(0.0) }
    var totalExpense by remember { mutableStateOf(0.0) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    fun reload() {
        val t = token ?: return
        scope.launch {
            loading = true
            error = null
            val from = reportDate(start)
            val to = reportDate(end)
            val report = runCatching { ApiClient.service.salesReport("Bearer $t", from, to) }
            total = report.getOrNull()?.body()?.summary?.totalSales ?: 0.0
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
            if (report.isFailure) error = report.exceptionOrNull()?.message ?: "Laporan gagal dimuat"
            loading = false
        }
    }
    val context = LocalContext.current
    var exportMessage by remember { mutableStateOf<String?>(null) }
    val netProfit = total - totalExpense
    LaunchedEffect(token, period, selectedDate) { reload() }
    Scaffold(topBar = { TopAppBar(title = { Text("Laporan Penjualan") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") } }) }) { padding ->
        LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Text("Ringkasan penjualan", style = MaterialTheme.typography.titleMedium)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Hari ini", "7 hari", "1 bulan").forEach { label -> FilterChip(period == label, { period = label
selectedDate = null }, label = { Text(label) }) }
                    FilterChip(period == "Tanggal", { period = "Tanggal"
showDatePicker = true }, label = { Text("Pilih tanggal") })
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReportCard("Total Omzet", rupiah(total), Modifier.weight(1f))
                    ReportCard("Transaksi", rows.size.toString(), Modifier.weight(1f))
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReportCard("Pengeluaran", rupiah(totalExpense), Modifier.weight(1f))
                    ReportCard("Laba Bersih", rupiah(netProfit), Modifier.weight(1f))
                }
            }
            item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) { Text("Grafik Penjualan", style = MaterialTheme.typography.titleMedium)
Spacer(Modifier.height(18.dp))
Text("Periode: $period")
Text("Total ${rupiah(total)} dari ${rows.size} transaksi") } } }
            item { Text("Daftar transaksi", style = MaterialTheme.typography.titleMedium) }
            items(rows.size) { index -> val row = rows[index]
Card(Modifier.fillMaxWidth()) { ListItem(headlineContent = { Text(row.number) }, supportingContent = { Text("${row.customer ?: "Umum"} • ${row.created_at ?: "-"}") }, trailingContent = { Text(rupiah(row.total)) }) } }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            val from = reportDate(start)
                            val to = reportDate(end)
                            val csv = buildSalesCsv(period, rows, total, totalExpense)
                            val dir = context.getExternalFilesDir(null) ?: context.filesDir
                            val file = File(dir, "laporan_kasirumkm_${from}_${to}.csv")
                            runCatching { file.writeText(csv) }
                                .onSuccess { exportMessage = "CSV tersimpan: ${file.name}" }
                                .onFailure { exportMessage = "Gagal menyimpan CSV: ${it.message}" }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("EKSPOR LAPORAN CSV") }
                    exportMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
                }
            }
        }
    }
    if (showDatePicker) { val state = rememberDatePickerState(initialSelectedDateMillis = selectedDate ?: now)
DatePickerDialog(onDismissRequest = { showDatePicker = false }, confirmButton = { TextButton(onClick = { selectedDate = state.selectedDateMillis
period = "Tanggal"
showDatePicker = false }) { Text("PILIH") } }, dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("BATAL") } }) { DatePicker(state) } }
}

private fun rupiah(value: Double) = reportRupiah(value)

@Composable private fun ReportCard(title: String, value: String, modifier: Modifier) { Card(modifier) { Column(Modifier.padding(12.dp)) { Text(title)
Text(value, style = MaterialTheme.typography.titleMedium) } } }
