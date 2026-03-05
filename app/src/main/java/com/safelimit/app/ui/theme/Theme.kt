package com.safelimit.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// 1. Визначаємо палітру кольорів з ТЗ
data class AppColors(
    val background: Color = Color(0xFF181C1F),
    val surface: Color = Color(0xFF23282C),
    val primaryAccent: Color = Color(0xFF17D96E),
    val secondaryAccent: Color = Color(0x0E, 0x7A, 0x3D),
    val textPrimary: Color = Color(0xF4, 0xF8, 0xF7),
    val textSecondary: Color = Color(0xA7, 0xB8, 0xB4),
    val error: Color = Color(0xFF, 0x52, 0x52),
    val success: Color = Color(0x1E, 0xD7, 0x60),
    val iconInactive: Color = Color(0x4B, 0x5A, 0x5B)
)

// 2. Визначаємо типографіку
// Шукай цей клас у файлі з темою
data class AppTypography(
    val headline1: TextStyle = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Default
    ),
    val body: TextStyle = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal
    ),
    // ДОДАЙ ЦЕЙ РЯДОК СЮДИ:
    val bodySmall: TextStyle = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        color = Color(0xA7, 0xB8, 0xB4) // Це колір textSecondary з твого ТЗ
    )
)

// 3. Створюємо Local-провайдери для доступу без MaterialTheme
val LocalAppColors = staticCompositionLocalOf { AppColors() }
val LocalAppTypography = staticCompositionLocalOf { AppTypography() }

// 4. Об'єкт для зручного доступу: AppTheme.colors...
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

// 5. Головна функція теми
@Composable
fun SafeLimitTheme(content: @Composable () -> Unit) {
    val colors = AppColors()
    val typography = AppTypography()

    CompositionLocalProvider(
        LocalAppColors provides colors,
        LocalAppTypography provides typography,
        content = content
    )
}