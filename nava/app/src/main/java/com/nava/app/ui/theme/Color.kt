package com.nava.app.ui.theme

import androidx.compose.ui.graphics.Color

data class AccentPalette(
    val key: String,
    val name: String,
    val accent: Color,
    val accentSoft: Color
)

val AccentPalettes = listOf(
    AccentPalette("gold", "طلایی", Color(0xFFD4AF37), Color(0xFFF3E5AB)),
    AccentPalette("emerald", "زمردی", Color(0xFF2FA37A), Color(0xFFBFE8D5)),
    AccentPalette("sapphire", "آبی", Color(0xFF4C7DFF), Color(0xFFCFE0FF)),
    AccentPalette("amethyst", "بنفش", Color(0xFF9B6BFF), Color(0xFFE0D4FF)),
    AccentPalette("ruby", "یاقوتی", Color(0xFFD9647A), Color(0xFFF6D3DA)),
    AccentPalette("silver", "نقره‌ای", Color(0xFFB8C2CC), Color(0xFFE6EBEF))
)

fun paletteFor(key: String): AccentPalette = AccentPalettes.find { it.key == key } ?: AccentPalettes.first()
