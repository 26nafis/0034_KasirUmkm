package com.example.kasirumkm.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.DashboardDto
import com.example.kasirumkm.room.User
import com.example.kasirumkm.room.UserRole
import com.example.kasirumkm.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private fun formatDashboardRupiah(value: Double): String =
    "Rp" + String.format(Locale.US, "%,.0f", value).replace(',', '.')

private fun formatCompactRupiah(value: Double): String = when {
    value >= 1_000_000.0 -> String.format(Locale.US, "%.1fjt", value / 1_000_000.0).replace(".0jt", "jt")
    value >= 1_000.0 -> String.format(Locale.US, "%.0frb", value / 1_000.0)
    value > 0.0 -> value.toLong().toString()
    else -> "0"
}

private fun normalizeApiDateKey(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.contains("T")) {
        val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val parsed = runCatching { iso.parse(trimmed) }.getOrNull()
        if (parsed != null) {
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(parsed)
        }
    }
    return trimmed.take(10)
}

private data class DailyChartPoint(
    val dateKey: String,
    val dayShort: String,
    val dateShort: String,
    val fullLabel: String,
    val total: Double,
    val transactions: Int
)

@Composable
fun DashboardScreen(user: User, token: String? = null) {
    var dashboard by remember { mutableStateOf<DashboardDto?>(null) }
    LaunchedEffect(token) {
        if (token != null) {
            dashboard = runCatching { ApiClient.service.dashboard("Bearer $token") }.getOrNull()?.body()
        }
    }
    val lowStockProducts = dashboard?.lowStock.orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceGray),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                WelcomeHeader(user)
                IndomaretStripeBar(bandHeight = 4.dp)
            }
        }
        item {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    title = if (user.role == UserRole.OWNER) "Omzet Hari Ini" else "Penjualan Saya",
                    value = formatDashboardRupiah(dashboard?.omzetHariIni ?: 0.0),
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Transaksi",
                    value = "${dashboard?.jumlahTransaksi ?: 0}",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            SalesChartCard(dashboard?.daily.orEmpty())
        }
        if (lowStockProducts.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .fillMaxHeight()
                                .background(IndomaretRed)
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Stok menipis",
                                tint = IndomaretRed,
                                modifier = Modifier.size(26.dp)
                            )
                            Column {
                                Text(
                                    text = "Stok Menipis",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText
                                )
                                Text(
                                    text = "${lowStockProducts.size} produk perlu restock",
                                    color = SecondaryText,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
            items(lowStockProducts) { product ->
                StockItem(
                    name = product.name,
                    detail = "Stok tersisa ${product.stock} unit",
                    stock = product.stock
                )
            }
        }
    }
}

@Composable
private fun WelcomeHeader(user: User) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(IndomaretBlue)
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Selamat datang,",
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = user.name,
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Surface(
            color = IndomaretYellow,
            shape = RoundedCornerShape(50)
        ) {
            Text(
                text = if (user.role == UserRole.OWNER) "OWNER" else "KASIR",
                color = DarkText,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun SummaryCard(title: String, value: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = title,
                color = SecondaryText,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                color = DarkText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SalesChartCard(rows: List<com.example.kasirumkm.repositori.DashboardDailyDto>) {
    val points = remember(rows) {
        val byDate = rows.associateBy { normalizeApiDateKey(it.date) }
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFmt = SimpleDateFormat("EEE", Locale.forLanguageTag("id-ID"))
        val dateShortFmt = SimpleDateFormat("dd/MM", Locale.US)
        val fullFmt = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.forLanguageTag("id-ID"))

        (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = keyFmt.format(cal.time)
            val matched = byDate[key]
            DailyChartPoint(
                dateKey = key,
                dayShort = dayFmt.format(cal.time).take(3),
                dateShort = dateShortFmt.format(cal.time),
                fullLabel = fullFmt.format(cal.time),
                total = matched?.total ?: 0.0,
                transactions = matched?.transactions ?: 0
            )
        }
    }

    val total7Days = points.sumOf { it.total }
    val totalTx7Days = points.sumOf { it.transactions }
    val avgPerDay = total7Days / 7.0
    val maxTotal = points.maxOfOrNull { it.total }?.coerceAtLeast(1.0) ?: 1.0

    val defaultSelectedIndex = remember(points) {
        points.indexOfLast { it.total > 0.0 }.takeIf { it >= 0 } ?: (points.size - 1)
    }
    var selectedIndex by remember(points) { mutableIntStateOf(defaultSelectedIndex) }
    val selectedPoint = points.getOrNull(selectedIndex)

    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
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
                        text = "Ringkasan 7 hari terakhir",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
                Surface(
                    color = IndomaretBlueSoft,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "$totalTx7Days Transaksi",
                        color = IndomaretBlue,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceGray)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total 7 Hari", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                    Text(
                        formatDashboardRupiah(total7Days),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = IndomaretBlue
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Rata-rata / Hari", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                    Text(
                        formatDashboardRupiah(avgPerDay),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkText
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            if (total7Days <= 0.0) {
                Text(
                    "Belum ada data penjualan dalam 7 hari terakhir.",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    points.forEachIndexed { index, point ->
                        val isSelected = index == selectedIndex
                        val hasSales = point.total > 0.0
                        val barHeight = if (hasSales) {
                            ((point.total / maxTotal) * 100).toInt().coerceIn(18, 100)
                        } else {
                            6
                        }
                        val capHeight = if (hasSales) 7.coerceAtMost(barHeight / 2) else 0

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) IndomaretBlueSoft.copy(alpha = 0.65f) else Color.Transparent)
                                .clickable { selectedIndex = index }
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (hasSales) formatCompactRupiah(point.total) else "-",
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (hasSales) IndomaretBlue else SecondaryText,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .height(104.dp)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Column(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(barHeight.dp)
                                        .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                ) {
                                    if (capHeight > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(capHeight.dp)
                                                .background(if (isSelected) IndomaretRed else IndomaretYellow)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .background(
                                                when {
                                                    !hasSales -> BorderGray
                                                    isSelected -> IndomaretBlue
                                                    else -> IndomaretBlue.copy(alpha = 0.72f)
                                                }
                                            )
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = point.dayShort,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) IndomaretBlue else DarkText,
                                maxLines = 1
                            )
                            Text(
                                text = point.dateShort,
                                fontSize = 9.sp,
                                color = SecondaryText,
                                maxLines = 1
                            )
                        }
                    }
                }

                selectedPoint?.let { p ->
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = BorderGray)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = p.fullLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                            Text(
                                text = if (p.transactions > 0) {
                                    "${p.transactions} transaksi berhasil"
                                } else {
                                    "Tidak ada transaksi pada hari ini"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                        Text(
                            text = formatDashboardRupiah(p.total),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (p.total > 0.0) IndomaretBlue else SecondaryText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StockItem(name: String, detail: String, stock: Int) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        ListItem(
            headlineContent = { Text(name, fontWeight = FontWeight.Medium) },
            supportingContent = { Text(detail, color = SecondaryText) },
            trailingContent = {
                Surface(
                    color = IndomaretYellow,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stock.toString(),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        color = DarkText,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
    }
}
