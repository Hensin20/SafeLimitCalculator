package com.safelimit.app.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Структура кольорів
data class AppColors(
    val background: Color,
    val surface: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val error: Color,
    val success: Color,
    val iconInactive: Color
)

// Структура типографіки
data class AppTypography(
    val headline1: TextStyle,
    val body: TextStyle,
    val bodySmall: TextStyle
)

// Провайдери для доступу через AppTheme
val LocalAppColors = staticCompositionLocalOf<AppColors> { error("No colors provided") }
val LocalAppTypography = staticCompositionLocalOf<AppTypography> { error("No typography provided") }