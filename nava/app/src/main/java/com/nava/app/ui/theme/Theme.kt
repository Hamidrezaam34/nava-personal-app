package com.nava.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

val LocalNavaPalette = compositionLocalOf<AccentPalette> { paletteFor("gold") }
val LocalNavaDark = compositionLocalOf { true }

private val NavaTypography = Typography(
    headlineLarge = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.ExtraBold),
    headlineMedium = TextStyle(fontSize = 27.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 23.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 21.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    bodySmall = TextStyle(fontSize = 12.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp)
)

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
            onPrimary = p.onAccent,
            secondary = p.glow,
            onSecondary = p.onAccent,
            tertiary = p.accentSoft,
            onTertiary = p.onAccent,
            background = Color(0xFF0B0C10),
            onBackground = Color(0xFFF6F4EF),
            surface = Color(0xFF15171D),
            onSurface = Color(0xFFF6F4EF),
            surfaceVariant = Color(0xFF1D2028),
            onSurfaceVariant = Color(0xFFB3B4BD),
            outline = Color(0xFF343844),
            error = Color(0xFFFF7A8A)
        )
    } else {
        lightColorScheme(
            primary = p.deep,
            onPrimary = Color.White,
            secondary = p.accent,
            onSecondary = p.onAccent,
            tertiary = p.accentSoft,
            onTertiary = Color(0xFF17130A),
            background = Color(0xFFF8F7F4),
            onBackground = Color(0xFF17181C),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF17181C),
            surfaceVariant = Color(0xFFF0EEE9),
            onSurfaceVariant = Color(0xFF5A5C64),
            outline = Color(0xFFDCD8D0),
            error = Color(0xFFC53C52)
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalNavaPalette provides p,
        LocalNavaDark provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = NavaTypography,
            content = content
        )
    }
}
