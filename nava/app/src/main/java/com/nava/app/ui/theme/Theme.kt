package com.nava.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val DarkBg = Color(0xFF0F1012)
private val DarkSurface = Color(0xFF17181B)
private val LightBg = Color(0xFFF7F6F3)
private val LightSurface = Color(0xFFFFFFFF)

@Composable
fun NavaTheme(
    accentKey: String,
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val p = paletteFor(accentKey)
    val colors = if (darkTheme) {
        darkColorScheme(
            primary = p.accent,
            onPrimary = Color(0xFF111111),
            secondary = p.accentSoft,
            background = DarkBg,
            surface = DarkSurface,
            onBackground = Color(0xFFF2F2F2),
            onSurface = Color(0xFFF2F2F2),
            surfaceVariant = Color(0xFF222429),
            onSurfaceVariant = Color(0xFFD8D8D8),
            outline = Color(0xFF3A3D44)
        )
    } else {
        lightColorScheme(
            primary = p.accent,
            onPrimary = Color.White,
            secondary = p.accent,
            background = LightBg,
            surface = LightSurface,
            onBackground = Color(0xFF1A1A1A),
            onSurface = Color(0xFF1A1A1A),
            surfaceVariant = Color(0xFFF0EEEA),
            onSurfaceVariant = Color(0xFF4A4A4A),
            outline = Color(0xFFD8D2C8)
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colors,
            typography = Typography(),
            content = content
        )
    }
}
