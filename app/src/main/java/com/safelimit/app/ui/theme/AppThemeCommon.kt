package com.safelimit.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Реальна палітра за ТЗ
val DarkColorPalette = AppColors(
    background = Color(0xFF181C1F),
    surface = Color(0xFF23282C),
    primaryAccent = Color(0xFF17D96E),
    secondaryAccent = Color(0xFF0E7A3D),
    textPrimary = Color(0xFFF4F8F7),
    textSecondary = Color(0xFFA7B8B4),
    error = Color(0xFFFF5252),
    success = Color(0xFF1ED760),
    iconInactive = Color(0xFF4B5A5B)
)

// Налаштування шрифтів
val AppTypographyStyles = AppTypography(
    headline1 = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Default
    ),
    body = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        color = Color(0xFFA7B8B4)
    )
)

// Головний об'єкт для використання в UI: AppTheme.colors...
object AppTheme {
    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColors.current

    val typography: AppTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalAppTypography.current
}