package com.example.kasirumkm.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.*
import com.example.kasirumkm.ui.theme.CrudAlertDialog
import com.example.kasirumkm.ui.theme.CrudAlertState
import com.example.kasirumkm.ui.theme.parseCrudError
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private fun todayString(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
private fun dateOffsetString(days: Int = 0, months: Int = 0): String {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, days)
    calendar.add(Calendar.MONTH, months)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)
}

@Composable
fun ExpenseScreen(token: String?, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
var rows by remember { mutableStateOf<List<ExpenseDto>>(emptyList()) }
    var title by remember { mutableStateOf("") }
var amount by remember { mutableStateOf("") }
var date by remember { mutableStateOf(todayString()) }
var message by remember { mutableStateOf<String?>(null) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }
    fun reload() {
        val t = token ?: return
        scope.launch {
            val result = runCatching { ApiClient.service.expenses("Bearer $t") }
            rows = result.getOrNull()?.body().orEmpty()
            if (result.isFailure) message = result.exceptionOrNull()?.message ?: "Gagal memuat pengeluaran"
        }
    }
    LaunchedEffect(token) { reload() }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Kembali") }
Text("Pengeluaran", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("Nama pengeluaran") })
        OutlinedTextField(amount, { amount = it.filter(Char::isDigit) }, Modifier.fillMaxWidth(), label = { Text("Nominal") })
        OutlinedTextField(date, { date = it }, Modifier.fillMaxWidth(), label = { Text("Tanggal (YYYY-MM-DD)") })
        Button(onClick = {
            val t = token
            val a = amount.toDoubleOrNull()
            if (t == null || title.isBlank() || a == null || a <= 0) {
                message = "Lengkapi data pengeluaran"
                alertState = CrudAlertState("Validasi Gagal", "Nama pengeluaran dan nominal (> 0) wajib diisi.", isError = true)
            } else {
                scope.launch {
                    val savedTitle = title.trim()
                    val result = runCatching { ApiClient.service.createExpense("Bearer $t", ExpenseRequest(savedTitle, a, date.trim())) }
                    val r = result.getOrNull()
                    if (r?.isSuccessful == true) {
                        title = ""
                        amount = ""
                        message = "Tersimpan"
                        reload()
                        alertState = CrudAlertState("Berhasil", "Pengeluaran \"$savedTitle\" berhasil disimpan.")
                    } else {
                        val msg = parseCrudError(r?.errorBody()?.string(), result.exceptionOrNull()?.message ?: "Gagal menyimpan pengeluaran.")
                        message = msg
                        alertState = CrudAlertState("Gagal Menyimpan", msg, isError = true)
                    }
                }
            }
        }, Modifier.fillMaxWidth()) { Text("SIMPAN PENGELUARAN") }
        message?.let { Text(it, color = if(it=="Tersimpan") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error) }
        LazyColumn(Modifier.weight(1f)) { items(rows) { e -> ListItem(headlineContent={Text(e.title ?: "Pengeluaran")}, supportingContent={Text(e.expenseDate ?: "-")}, trailingContent={Text("Rp ${e.amount}")}) } }
    }
    CrudAlertDialog(alert = alertState, onDismiss = { alertState = null })
}

@Composable
fun StockMovementScreen(token: String?, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
var rows by remember { mutableStateOf<List<StockMovementDto>>(emptyList()) }
    var selected by remember { mutableStateOf("Hari ini") }
var customDate by remember { mutableStateOf(todayString()) }
var showDateInput by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
var error by remember { mutableStateOf<String?>(null) }
    fun range(period: String): Pair<String, String>? {
        val today = todayString()
        return when (period) {
            "7 hari" -> dateOffsetString(-6) to today
            "1 bulan" -> dateOffsetString(months = -1) to today
            "Pilih tanggal" -> if (Regex("\\d{4}-\\d{2}-\\d{2}").matches(customDate)) customDate to customDate else null
            else -> today to today
        }
    }
    fun reload() { val t=token ?: return
val r=range(selected)
if (r == null) { error="Tanggal harus berformat YYYY-MM-DD"
rows=emptyList()
return }
scope.launch { loading=true
error=null
val response=runCatching{ApiClient.service.stockMovements("Bearer $t",r.first,r.second)}
rows=response.getOrNull()?.body().orEmpty()
if(response.isFailure) error=response.exceptionOrNull()?.message ?: "Gagal memuat riwayat stok"
loading=false } }
    LaunchedEffect(token) { reload() }
LaunchedEffect(selected, customDate) { reload() }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick=onBack){Text("← Kembali")}
Text("Riwayat Stok",style=MaterialTheme.typography.headlineSmall)
Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement=Arrangement.spacedBy(8.dp)) { listOf("Hari ini","7 hari","1 bulan","Pilih tanggal").forEach { p -> FilterChip(
                        selected = selected == p,
                        onClick = {
                            selected = p
                            showDateInput = p == "Pilih tanggal"
                        },
                        label = { Text(p) }
                    ) } }
        if(showDateInput) OutlinedTextField(customDate,{customDate=it},Modifier.fillMaxWidth(),label={Text("Tanggal (YYYY-MM-DD)")})
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp)) }
        Spacer(Modifier.height(10.dp))
Text("${rows.size} perubahan stok", style=MaterialTheme.typography.labelLarge)
        LazyColumn(Modifier.weight(1f)){items(rows){m->ListItem(headlineContent={Text(m.product)}, supportingContent={Text("${m.type} • ${m.user} • ${m.created_at ?: "-"}")}, trailingContent={Text(m.quantity.toString())})}}
    }
}
