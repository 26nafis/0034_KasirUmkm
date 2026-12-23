package com.example.kasirumkm.view

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.TransactionStore
import java.io.File
import java.util.Calendar
import java.util.Locale
import com.example.kasirumkm.room.User
import com.example.kasirumkm.room.UserRole
import com.example.kasirumkm.ui.theme.*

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptHistoryScreen(onBack: () -> Unit) {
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
    val receipts = TransactionStore.receipts.filter { receipt ->
        TransactionStore.transactions.firstOrNull { it.id == receipt.number }?.createdAt in start until end
    }
    Scaffold(topBar = { TopAppBar(title = { Text("Riwayat Struk") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") } }) }) { padding ->
        LazyColumn(Modifier.padding(padding).padding(horizontal = 16.dp), contentPadding = PaddingValues(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text("Simpan struk ke file lokal (PDF)", color = SecondaryText)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Hari ini", "7 hari", "1 bulan").forEach { label -> FilterChip(period == label, { period = label
selectedDate = null }, label = { Text(label) }) }
                    FilterChip(period == "Tanggal", { period = "Tanggal"
showDatePicker = true }, label = { Text("Pilih tanggal") })
                }
            }
            items(receipts) { receipt ->
                Card(Modifier.fillMaxWidth().clickable { }) {
                    ListItem(headlineContent = { Text("struk_${receipt.number}.pdf") }, supportingContent = { Text("${receipt.time} • ${receipt.cashier} • ${rupiahReceipt(receipt.total)}") }, leadingContent = { Icon(Icons.Default.PictureAsPdf, "PDF struk", tint = ErrorRed) }, trailingContent = { Icon(Icons.Default.ChevronRight, "Buka") })
                }
            }
            if (receipts.isEmpty()) item { Text("Belum ada struk pada periode ini", color = SecondaryText) }
        }
    }
    if (showDatePicker) { val state = rememberDatePickerState(initialSelectedDateMillis = selectedDate ?: now)
DatePickerDialog(onDismissRequest = { showDatePicker = false }, confirmButton = { TextButton(onClick = { selectedDate = state.selectedDateMillis
period = "Tanggal"
showDatePicker = false }) { Text("PILIH") } }, dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("BATAL") } }) { DatePicker(state) } }
}

private fun rupiahReceipt(value: Long) = "Rp" + String.format(Locale.getDefault(), "%,d", value).replace(',', '.')
