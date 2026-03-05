package com.safelimit.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun SafeLimitTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalAppColors provides DarkColorPalette,
        LocalAppTypography provides AppTypographyStyles,
        content = content
    )
}