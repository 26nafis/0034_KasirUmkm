package com.example.kasirumkm.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Pita horizontal khas retail bergaya Indomaret:
 * Merah di atas, garis putih tipis di tengah, Kuning di bawah.
 */
@Composable
fun IndomaretStripeBar(
    bandHeight: Dp = 4.dp,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bandHeight)
                .background(IndomaretRed)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Color.White)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bandHeight)
                .background(IndomaretYellow)
        )
    }
}

/**
 * State pemberitahuan standar untuk setiap aksi CRUD (sukses maupun gagal).
 */
data class CrudAlertState(
    val title: String,
    val message: String,
    val isError: Boolean = false
)

/**
 * Mengekstrak pesan error yang rapi dari respons JSON backend (mis. {"message":"..."}).
 */
fun parseCrudError(raw: String?, fallback: String): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isBlank()) return fallback
    val match = Regex("\"message\"\\s*:\\s*\"([^\"]+)\"").find(trimmed)
    return match?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() } ?: trimmed
}

/**
 * Dialog alert pemberitahuan seragam untuk semua aksi CRUD.
 */
@Composable
fun CrudAlertDialog(
    alert: CrudAlertState?,
    onDismiss: () -> Unit
) {
    if (alert == null) return
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (alert.isError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (alert.isError) IndomaretRed else SuccessGreen
            )
        },
        title = {
            Text(
                text = alert.title,
                fontWeight = FontWeight.Bold,
                color = if (alert.isError) IndomaretRed else IndomaretBlue
            )
        },
        text = { Text(alert.message) },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (alert.isError) IndomaretRed else IndomaretBlue,
                    contentColor = Color.White
                )
            ) {
                Text("OK", fontWeight = FontWeight.Bold)
            }
        }
    )
}
