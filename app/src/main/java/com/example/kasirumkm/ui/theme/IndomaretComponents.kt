package com.example.kasirumkm.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
