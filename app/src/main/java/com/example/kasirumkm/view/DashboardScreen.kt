package com.example.kasirumkm.view

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.DashboardDto
import com.example.kasirumkm.room.User
import com.example.kasirumkm.room.UserRole
import com.example.kasirumkm.ui.theme.*
import java.util.Locale

private fun formatDashboardRupiah(value: Double): String =
    "Rp" + String.format(Locale.US, "%,.0f", value).replace(',', '.')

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
                                text = if (lowStockProducts.isEmpty()) {
                                    "Semua stok masih aman"
                                } else {
                                    "${lowStockProducts.size} produk perlu restock"
                                },
                                color = SecondaryText,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
        if (lowStockProducts.isNotEmpty()) {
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
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "Grafik Penjualan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            Spacer(Modifier.height(18.dp))
            if (rows.isEmpty()) {
                Text(
                    "Belum ada data penjualan 7 hari terakhir",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                val maxTotal = rows.maxOfOrNull { it.total }?.coerceAtLeast(1.0) ?: 1.0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(124.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    rows.forEach { row ->
                        val totalH = ((row.total / maxTotal) * 110).toInt().coerceAtLeast(16)
                        val capH = 8.coerceAtMost(totalH / 2)
                        Column(
                            modifier = Modifier
                                .width(20.dp)
                                .height(totalH.dp)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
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
