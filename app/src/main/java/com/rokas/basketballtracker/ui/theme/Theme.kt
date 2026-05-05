package com.rokas.basketballtracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val AppColors = darkColorScheme(
    primary = Color(0xFFFFA154),
    onPrimary = Color(0xFF2D160E),
    primaryContainer = Color(0xFF5E2714),
    onPrimaryContainer = Color(0xFFFFD9BC),
    secondary = Color(0xFF9FE3D4),
    onSecondary = Color(0xFF0F2521),
    tertiary = Color(0xFFF6D3B3),
    background = Color(0xFF120C0A),
    onBackground = Color(0xFFF8E8DC),
    surface = Color(0xFF18100D),
    onSurface = Color(0xFFF8E8DC),
    surfaceVariant = Color(0xFF34231A),
    onSurfaceVariant = Color(0xFFD5BBAE)
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 32.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Black
    ),
    headlineSmall = TextStyle(
        fontSize = 28.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.ExtraBold
    ),
    titleLarge = TextStyle(
        fontSize = 22.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.ExtraBold
    ),
    titleMedium = TextStyle(
        fontSize = 18.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Bold
    ),
    bodyMedium = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Medium
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.3.sp
    )
)

@Composable
fun BasketballTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    @Suppress("UNUSED_VARIABLE")
    val ignore = darkTheme
    MaterialTheme(
        colorScheme = AppColors,
        typography = AppTypography,
        content = content
    )
}
