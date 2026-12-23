package com.example.kasirumkm.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.kasirumkm.repositori.ApiClient
import com.example.kasirumkm.repositori.DashboardDto
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.kasirumkm.room.*
import com.example.kasirumkm.ui.theme.*

@Composable
fun DashboardScreen(user: User, token: String? = null) {
    var dashboard by remember { mutableStateOf<DashboardDto?>(null) }
    LaunchedEffect(token) { if (token != null) dashboard = runCatching { ApiClient.service.dashboard("Bearer $token") }.getOrNull()?.body() }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                WelcomeHeader(user)
                IndomaretStripeBar(height = 6.dp)
            }
        }
        item {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    title = if (user.role == UserRole.OWNER) {
                        "Omzet hari ini"
                    } else {
                        "Penjualan saya"
                    },
                    value = if (user.role == UserRole.OWNER) {
                        "Rp${dashboard?.omzetHariIni ?: 0}"
                    } else {
                        "Rp125.000"
                    },
                    modifier = Modifier.weight(1f)
                )
                if (user.role == UserRole.OWNER) {
                    SummaryCard(
                        title = "Transaksi",
                        value = "${dashboard?.jumlahTransaksi ?: 0}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        item {
            SalesChartCard(dashboard?.daily.orEmpty())
        }
        item {
            Text(
                text = "Stok menipis",
                modifier = Modifier.padding(horizontal = 16.dp),
                color = WarningOrange,
                style = MaterialTheme.typography.titleMedium
            )
        }
        val lowStockProducts = dashboard?.lowStock.orEmpty()
        if (lowStockProducts.isEmpty()) {
            item {
                Text(
                    "Semua stok masih aman",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = SecondaryText
                )
            }
        } else {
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PrimaryBlue)
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text(
            text = "Selamat datang 👋",
            color = Color.White.copy(alpha = 0.8f),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = user.name,
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Rabu, 11 November 2026",
            color = Color.White.copy(alpha = 0.8f),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun SummaryCard(title: String, value: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = title,
                color = SecondaryText,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                color = PrimaryBlue,
                style = MaterialTheme.typography.titleLarge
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
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "Penjualan 7 hari terakhir",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                rows.ifEmpty { listOf<com.example.kasirumkm.repositori.DashboardDailyDto>() }.forEachIndexed { index, row ->
                    val height = ((row.total / (rows.maxOfOrNull { it.total }?.coerceAtLeast(1.0) ?: 1.0)) * 110).toInt().coerceAtLeast(8)
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(height.dp)
                            .background(
                                color = if (index == 6) PrimaryBlue else BorderGray,
                                shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun StockItem(name: String, detail: String, stock: Int) {
    ListItem(
        headlineContent = { Text(name) },
        supportingContent = {
            Text(detail, color = SecondaryText)
        },
        trailingContent = {
            Surface(
                color = OwnerBackground,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = stock.toString(),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    color = WarningOrange,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        modifier = Modifier.padding(horizontal = 8.dp)
    )
    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
}
