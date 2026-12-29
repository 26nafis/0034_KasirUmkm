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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SwapVert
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
import com.example.kasirumkm.repositori.*
import com.example.kasirumkm.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private fun todayString(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
private fun dateOffsetString(days: Int = 0, months: Int = 0): String {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, days)
    calendar.add(Calendar.MONTH, months)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)
}

private fun formatExpenseRupiah(value: Double): String =
    "Rp" + String.format(Locale.US, "%,.0f", value).replace(',', '.')

private fun formatExpenseDateLabel(raw: String?): String {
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
            val outPattern = if (pattern.contains("HH")) "dd MMM yyyy, HH:mm" else "dd MMM yyyy"
            return SimpleDateFormat(outPattern, Locale.forLanguageTag("id-ID")).format(parsed)
        }
    }
    return trimmed
}

@Composable
fun ExpenseScreen(token: String?, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var rows by remember { mutableStateOf<List<ExpenseDto>>(emptyList()) }
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(todayString()) }
    var loading by remember { mutableStateOf(false) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }

    fun reload() {
        val t = token ?: return
        scope.launch {
            loading = true
            val result = runCatching { ApiClient.service.expenses("Bearer $t") }
            val res = result.getOrNull()
            if (res?.isSuccessful == true) {
                rows = res.body().orEmpty()
            } else if (result.isFailure) {
                val msg = parseCrudError(result.exceptionOrNull()?.message, "Gagal memuat data pengeluaran.")
                alertState = CrudAlertState("Gagal Memuat", msg, isError = true)
            }
            loading = false
        }
    }

    LaunchedEffect(token) { reload() }
    val totalExpense = rows.sumOf { it.amount }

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
                    "Pengeluaran",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "Catat biaya operasional toko",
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
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = IndomaretBlue)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFDECEC))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Pengeluaran", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                        Text(
                            formatExpenseRupiah(totalExpense),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = IndomaretRed
                        )
                    }
                    Surface(color = Color.White, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            "${rows.size} catatan",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = IndomaretRed,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Tambah Pengeluaran Baru",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            label = { Text("Nama Pengeluaran") },
                            placeholder = { Text("Contoh: Beli tepung, listrik, plastik") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it.filter(Char::isDigit) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            label = { Text("Nominal (Rp)") },
                            placeholder = { Text("Contoh: 20000") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = date,
                            onValueChange = { date = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            label = { Text("Tanggal (YYYY-MM-DD)") },
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                val t = token
                                val a = amount.toDoubleOrNull()
                                if (t == null || title.isBlank() || a == null || a <= 0) {
                                    alertState = CrudAlertState(
                                        "Validasi Gagal",
                                        "Nama pengeluaran dan nominal (> 0) wajib diisi.",
                                        isError = true
                                    )
                                } else {
                                    scope.launch {
                                        val savedTitle = title.trim()
                                        val result = runCatching {
                                            ApiClient.service.createExpense("Bearer $t", ExpenseRequest(savedTitle, a, date.trim()))
                                        }
                                        val r = result.getOrNull()
                                        if (r?.isSuccessful == true) {
                                            title = ""
                                            amount = ""
                                            reload()
                                            alertState = CrudAlertState("Berhasil", "Pengeluaran \"$savedTitle\" berhasil disimpan.")
                                        } else {
                                            val msg = parseCrudError(
                                                r?.errorBody()?.string() ?: result.exceptionOrNull()?.message,
                                                "Gagal menyimpan pengeluaran."
                                            )
                                            alertState = CrudAlertState("Gagal Menyimpan", msg, isError = true)
                                        }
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
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("SIMPAN PENGELUARAN", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text(
                    "Riwayat Pengeluaran",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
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
                            "Belum ada catatan pengeluaran.",
                            color = SecondaryText,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(rows, key = { it.id }) { e ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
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
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFDECEC)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Payments,
                                    contentDescription = null,
                                    tint = IndomaretRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = e.title ?: "Pengeluaran",
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatExpenseDateLabel(e.expenseDate),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText
                                )
                            }
                            Text(
                                text = formatExpenseRupiah(e.amount),
                                fontWeight = FontWeight.Bold,
                                color = IndomaretRed,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }
            }
        }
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

    fun reload() {
        val t = token ?: return
        val r = range(selected)
        if (r == null) {
            error = "Tanggal harus berformat YYYY-MM-DD"
            rows = emptyList()
            return
        }
        scope.launch {
            loading = true
            error = null
            val response = runCatching { ApiClient.service.stockMovements("Bearer $t", r.first, r.second) }
            rows = response.getOrNull()?.body().orEmpty()
            if (response.isFailure) {
                error = parseCrudError(response.exceptionOrNull()?.message, "Gagal memuat riwayat stok.")
            }
            loading = false
        }
    }

    LaunchedEffect(token) { reload() }
    LaunchedEffect(selected, customDate) { reload() }

    val totalIn = rows.filter { it.type.equals("IN", true) }.sumOf { it.quantity }
    val totalOut = rows.filter { it.type.equals("OUT", true) }.sumOf { it.quantity }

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
                    "Riwayat Stok",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "Log stok masuk & keluar produk",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Hari ini", "7 hari", "1 bulan", "Pilih tanggal").forEach { p ->
                    FilterChip(
                        selected = selected == p,
                        onClick = {
                            selected = p
                            showDateInput = p == "Pilih tanggal"
                        },
                        label = { Text(p, fontWeight = if (selected == p) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IndomaretBlue,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White
                        )
                    )
                }
            }

            if (showDateInput) {
                OutlinedTextField(
                    value = customDate,
                    onValueChange = { customDate = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    singleLine = true
                )
            }

            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = IndomaretBlue)
            error?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFDECEC)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(msg, color = IndomaretRed, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(IndomaretBlueSoft)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${rows.size} perubahan stok",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = IndomaretBlue
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = Color(0xFFE7F6EC), shape = RoundedCornerShape(6.dp)) {
                        Text(
                            "+$totalIn Masuk",
                            color = SuccessGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(color = Color(0xFFFDECEC), shape = RoundedCornerShape(6.dp)) {
                        Text(
                            "-$totalOut Keluar",
                            color = IndomaretRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (rows.isEmpty() && !loading) {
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
                        Icon(Icons.Default.SwapVert, contentDescription = null, tint = SecondaryText, modifier = Modifier.size(38.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Belum ada pergerakan stok pada periode ini", color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(rows, key = { it.id }) { m ->
                        val isIn = m.type.equals("IN", ignoreCase = true)
                        val accent = if (isIn) SuccessGreen else IndomaretRed
                        val badgeBg = if (isIn) Color(0xFFE7F6EC) else Color(0xFFFDECEC)

                        Card(
                            modifier = Modifier.fillMaxWidth(),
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
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(badgeBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isIn) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                        contentDescription = m.type,
                                        tint = accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = m.product,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${m.user} • ${formatExpenseDateLabel(m.created_at)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    m.note?.takeIf { it.isNotBlank() }?.let { note ->
                                        Text(
                                            text = note,
                                            fontSize = 11.sp,
                                            color = SecondaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (isIn) "+${m.quantity}" else "-${m.quantity}",
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Surface(color = badgeBg, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = if (isIn) "MASUK" else "KELUAR",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
