package com.example.kasirumkm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AppColors = lightColorScheme(
    primary = IndomaretBlue,
    onPrimary = Color.White,
    primaryContainer = IndomaretBlueSoft,
    onPrimaryContainer = IndomaretDarkBlue,
    secondary = IndomaretRed,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE4E5),
    onSecondaryContainer = Color(0xFF8A0E12),
    tertiary = IndomaretYellow,
    onTertiary = DarkText,
    tertiaryContainer = IndomaretYellowSoft,
    onTertiaryContainer = DarkText,
    background = SurfaceGray,
    onBackground = DarkText,
    surface = Color.White,
    onSurface = DarkText,
    surfaceVariant = Color(0xFFEAF0F7),
    onSurfaceVariant = SecondaryText,
    outline = BorderGray,
    error = IndomaretRed,
    onError = Color.White
)

@Composable
fun KasirUMKMTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColors,
        content = content
    )
}
