package com.example.kasirumkm.view

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.TransactionListDto
import com.example.kasirumkm.repositori.TransactionStore
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import com.example.kasirumkm.room.User
import com.example.kasirumkm.room.UserRole
import com.example.kasirumkm.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun MoreScreen(user: User, token: String? = null, onReceipts: () -> Unit, onCustomers: () -> Unit, onCategories: () -> Unit, onSuppliers: () -> Unit, onSalesReport: () -> Unit, onEmployees: () -> Unit, onExpenses: () -> Unit, onStockMovements: () -> Unit, onProfile: () -> Unit, onLogout: () -> Unit) {
    val context = LocalContext.current
    var profilePhoto by remember { mutableStateOf<Bitmap?>(null) }
    var displayName by remember(user) { mutableStateOf(user.name) }
    LaunchedEffect(token, user.email) {
        val cacheFile = File(context.filesDir, "profile_photo_${user.email.hashCode()}.jpg")
        val t = token
        if (t != null) {
            val res = runCatching { ApiClient.service.profile("Bearer $t") }.getOrNull()
            if (res?.isSuccessful == true) {
                res.body()?.let { dto ->
                    displayName = dto.name
                    profilePhoto = decodeProfilePhoto(context, dto.photoUrl)
                }
            }
        }
        if (profilePhoto == null && cacheFile.exists()) {
            profilePhoto = runCatching { BitmapFactory.decodeFile(cacheFile.absolutePath) }.getOrNull()
        }
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceGray),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                ProfileCard(user.copy(name = displayName), profilePhoto)
                IndomaretStripeBar(bandHeight = 4.dp)
            }
        }
        item {
            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column {
                    MoreMenuRow("Pelanggan", Icons.Default.PeopleAlt, onClick = onCustomers)
                    HorizontalDivider(color = BorderGray)
                    MoreMenuRow("Riwayat Struk", Icons.AutoMirrored.Filled.ReceiptLong, onClick = onReceipts)
                    if (user.role == UserRole.OWNER) {
                        HorizontalDivider(color = BorderGray)
                        MoreMenuRow("Kategori Produk", Icons.Default.Category, onClick = onCategories)
                        HorizontalDivider(color = BorderGray)
                        MoreMenuRow("Supplier", Icons.Default.LocalShipping, onClick = onSuppliers)
                        HorizontalDivider(color = BorderGray)
                        MoreMenuRow("Laporan Penjualan", Icons.Default.BarChart, onClick = onSalesReport)
                        HorizontalDivider(color = BorderGray)
                        MoreMenuRow("Pengeluaran", Icons.Default.Payments, onClick = onExpenses)
                        HorizontalDivider(color = BorderGray)
                        MoreMenuRow("Riwayat Stok", Icons.Default.History, onClick = onStockMovements)
                        HorizontalDivider(color = BorderGray)
                        MoreMenuRow("Kelola Karyawan", Icons.Default.People, onClick = onEmployees)
                        HorizontalDivider(color = BorderGray)
                        MoreMenuRow("Profil & Pengaturan", Icons.Default.Settings, onClick = onProfile)
                    }
                }
            }
        }
        if (user.role != UserRole.OWNER) {
            item {
                Text(
                    "Menu manajemen dan profil hanya dapat diakses Owner",
                    modifier = Modifier.padding(horizontal = 20.dp),
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        item {
            Button(
                onClick = onLogout,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = IndomaretRed,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Keluar", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ProfileCard(user: User, photoBitmap: Bitmap? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(IndomaretBlue)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Text(
            text = "Lainnya & Profil",
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(14.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.22f)
            ) {
                if (photoBitmap != null) {
                    Image(
                        bitmap = photoBitmap.asImageBitmap(),
                        contentDescription = "Foto profil pengguna",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profil pengguna",
                        modifier = Modifier.padding(13.dp),
                        tint = Color.White
                    )
                }
            }
            Column {
                Text(
                    text = user.name,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (user.role == UserRole.OWNER) "Owner Toko" else "Kasir",
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun MoreMenuRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(title, color = DarkText, fontWeight = FontWeight.Medium) },
        leadingContent = { Icon(icon, contentDescription = title, tint = DarkText) },
        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = "Buka $title", tint = SecondaryText) },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    )
}

private fun formatReceiptQueryDate(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

private fun formatReceiptTimestamp(raw: String?): String {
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
fun ReceiptHistoryScreen(
    token: String? = null,
    onBack: () -> Unit,
    onOpenReceipt: (Long) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var period by remember { mutableStateOf("Hari ini") }
    var search by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf<Long?>(null) }
    var receipts by remember { mutableStateOf<List<TransactionListDto>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var alertState by remember { mutableStateOf<CrudAlertState?>(null) }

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
        "1 bulan" -> startToday - 30L * 24 * 60 * 60 * 1000
        "Tanggal" -> selectedDate ?: startToday
        else -> startToday
    }
    val end = if (period == "Tanggal") start else now

    LaunchedEffect(token, period, selectedDate) {
        val t = token
        if (t == null) {
            receipts = TransactionStore.receipts.mapIndexed { idx, r ->
                TransactionListDto(
                    id = (idx + 1).toLong(),
                    number = r.number,
                    total = r.total.toDouble(),
                    payment_method = "TUNAI",
                    status = "SELESAI",
                    created_at = r.time,
                    cashier = r.cashier,
                    customer = "Umum"
                )
            }
            return@LaunchedEffect
        }
        loading = true
        errorMessage = null
        val from = formatReceiptQueryDate(start)
        val to = formatReceiptQueryDate(end)
        val result = runCatching { ApiClient.service.transactions("Bearer $t", from, to) }
        val response = result.getOrNull()
        if (response?.isSuccessful == true) {
            receipts = response.body().orEmpty()
        } else {
            errorMessage = parseCrudError(
                response?.errorBody()?.string() ?: result.exceptionOrNull()?.message,
                "Gagal memuat riwayat struk dari server."
            )
        }
        loading = false
    }

    val filtered = receipts.filter { tx ->
        val q = search.trim()
        q.isBlank() ||
            tx.number.contains(q, ignoreCase = true) ||
            (tx.customer ?: "Umum").contains(q, ignoreCase = true) ||
            (tx.cashier ?: "").contains(q, ignoreCase = true) ||
            (tx.payment_method ?: "").contains(q, ignoreCase = true)
    }
    val totalFiltered = filtered.filter { !it.status.equals("DIBATALKAN", true) }.sumOf { it.total }
    val selectedDateLabel = remember(selectedDate) {
        selectedDate?.let { SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(it)) }
    }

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
                    text = "Riwayat Struk",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Lihat detail & simpan struk ke file lokal",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
        IndomaretStripeBar(bandHeight = 4.dp)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                errorMessage?.let { msg ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDECEC)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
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
                    placeholder = { Text("Cari nomor struk, pelanggan, metode...") },
                    singleLine = true
                )
                Spacer(Modifier.height(10.dp))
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
                Spacer(Modifier.height(10.dp))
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
                        text = "${filtered.size} struk ditemukan",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = IndomaretBlue
                    )
                    Text(
                        text = "Total ${rupiahReceipt(totalFiltered.toLong())}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = IndomaretBlue
                    )
                }
            }

            if (filtered.isEmpty() && !loading) {
                item {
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
                                text = "Belum ada struk pada periode ini",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkText
                            )
                            Text(
                                text = "Coba pilih rentang 7 hari atau 1 bulan untuk melihat riwayat sebelumnya.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { tx ->
                    val isCancelled = tx.status.equals("DIBATALKAN", ignoreCase = true)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenReceipt(tx.id) },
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
                                    contentDescription = "Struk",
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
                                    text = formatReceiptTimestamp(tx.created_at),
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
                                    text = rupiahReceipt(tx.total.toLong()),
                                    fontWeight = FontWeight.Bold,
                                    color = IndomaretBlue,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                IconButton(
                                    onClick = {
                                        val t = token
                                        if (t == null) {
                                            alertState = CrudAlertState("Gagal", "Sesi login tidak tersedia.", isError = true)
                                        } else {
                                            scope.launch {
                                                val detailRes = runCatching {
                                                    ApiClient.service.transactionDetail("Bearer $t", tx.id)
                                                }.getOrNull()
                                                val detail = detailRes?.takeIf { it.isSuccessful }?.body()
                                                if (detail == null) {
                                                    val msg = parseCrudError(detailRes?.errorBody()?.string(), "Gagal mengambil rincian struk.")
                                                    alertState = CrudAlertState("Gagal Menyimpan", msg, isError = true)
                                                } else {
                                                    val dir = context.getExternalFilesDir(null) ?: context.filesDir
                                                    val file = File(dir, "struk_${detail.number}.txt")
                                                    val content = buildString {
                                                        appendLine("KASIRUMKM - STRUK PEMBAYARAN")
                                                        appendLine("Nomor    : ${detail.number}")
                                                        appendLine("Tanggal  : ${formatReceiptTimestamp(detail.created_at)}")
                                                        appendLine("Kasir    : ${detail.cashier ?: "-"}")
                                                        appendLine("Pelanggan: ${detail.customer ?: "Umum"}")
                                                        appendLine("Metode   : ${detail.payment_method ?: "TUNAI"}")
                                                        appendLine("--------------------------------")
                                                        detail.items.forEach { item ->
                                                            appendLine("${item.name} (${item.quantity}x) = ${rupiahReceipt(item.subtotal.toLong())}")
                                                        }
                                                        appendLine("--------------------------------")
                                                        appendLine("Total    : ${rupiahReceipt(detail.total.toLong())}")
                                                    }
                                                    runCatching { file.writeText(content) }
                                                        .onSuccess {
                                                            alertState = CrudAlertState(
                                                                title = "Struk Tersimpan",
                                                                message = "Struk berhasil disimpan ke file lokal:\n${file.name}"
                                                            )
                                                        }
                                                        .onFailure {
                                                            alertState = CrudAlertState(
                                                                title = "Gagal Menyimpan",
                                                                message = "Gagal menyimpan struk: ${it.message}",
                                                                isError = true
                                                            )
                                                        }
                                                }
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "Simpan struk",
                                        tint = IndomaretBlue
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

private fun rupiahReceipt(value: Long) = "Rp" + String.format(Locale.US, "%,d", value).replace(',', '.')
