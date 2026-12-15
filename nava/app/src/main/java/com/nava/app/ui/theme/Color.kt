package com.nava.app.ui.theme

import androidx.compose.ui.graphics.Color

data class AccentPalette(
    val key: String,
    val name: String,
    val accent: Color,
    val accentSoft: Color,
    val glow: Color,
    val deep: Color,
    val onAccent: Color
)

val AccentPalettes = listOf(
    AccentPalette("gold", "طلایی", Color(0xFFD4AF37), Color(0xFFF3E5AB), Color(0xFFFFC94D), Color(0xFF7A5A10), Color(0xFF17130A)),
    AccentPalette("emerald", "زمردی", Color(0xFF2FA37A), Color(0xFFBFE8D5), Color(0xFF4FD1A5), Color(0xFF125A45), Color.White),
    AccentPalette("sapphire", "آبی", Color(0xFF4C7DFF), Color(0xFFCFE0FF), Color(0xFF7CA0FF), Color(0xFF2448B8), Color.White),
    AccentPalette("amethyst", "بنفش", Color(0xFF9B6BFF), Color(0xFFE0D4FF), Color(0xFFB695FF), Color(0xFF5B2EA8), Color.White),
    AccentPalette("ruby", "یاقوتی", Color(0xFFD9647A), Color(0xFFF6D3DA), Color(0xFFFF8FA3), Color(0xFF8F2436), Color.White),
    AccentPalette("silver", "نقره‌ای", Color(0xFFB8C2CC), Color(0xFFE6EBEF), Color(0xFFD7DEE5), Color(0xFF5E6A76), Color(0xFF15181C))
)

fun paletteFor(key: String): AccentPalette = AccentPalettes.find { it.key == key } ?: AccentPalettes.first()
