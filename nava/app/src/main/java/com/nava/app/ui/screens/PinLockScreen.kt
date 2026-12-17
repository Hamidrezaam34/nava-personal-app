package com.nava.app.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nava.app.ui.NavaBackground
import com.nava.app.ui.navaPress
import com.nava.app.ui.rememberNavaHaptic
import kotlinx.coroutines.launch

@Composable
fun PinLockScreen(onUnlock: (String) -> Boolean) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val haptic = rememberNavaHaptic()
    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(0f) }
    val infinite = rememberInfiniteTransition(label = "pin")
    val glow by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow"
    )
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    fun triggerError() {
        haptic(HapticFeedbackConstants.REJECT)
        error = "رمز درست نبود، دوباره تلاش کن"
        scope.launch {
            shake.snapTo(0f)
            listOf(-14f, 12f, -9f, 7f, -4f, 0f).forEach {
                shake.animateTo(it, tween(45))
            }
            pin = ""
        }
    }

    NavaBackground {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF17110A), Color(0xFF241A10), Color(0xFF120E0A))
                    )
                )
        ) {
            Box(
                Modifier
                    .offset(x = 190.dp, y = (-70).dp)
                    .size(240.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD4A853).copy(alpha = 0.10f * glow))
            )
            Box(
                Modifier
                    .offset(x = (-50).dp, y = 560.dp)
                    .size(220.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF0D48A).copy(alpha = 0.08f * glow))
            )
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 54.dp)
                    .width(90.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFD4A853).copy(alpha = 0.7f), Color.Transparent)))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 24.dp)
                    .graphicsLayer { translationX = shake.value },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(44.dp))
                Box(
                    Modifier
                        .size(118.dp)
                        .scale(pulse)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFD4A853).copy(alpha = 0.30f), Color(0xFFD4A853).copy(alpha = 0.05f), Color.Transparent)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.04f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFFF2D98A), Color(0xFFD4A853)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = Color(0xFF2A1B05), modifier = Modifier.size(30.dp))
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                Text("نوا", color = Color(0xFFF6D98A), fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Text("خوش برگشتی", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("رمز ۴ رقمی خود را وارد کن", color = Color.White.copy(alpha = 0.68f), fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text("فضای شخصی و امن تو", color = Color(0xFFF0D48A), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    repeat(4) { i ->
                        val filled = i < pin.length
                        val dotScale by animateFloatAsState(
                            targetValue = if (filled) 1.1f else 1f,
                            animationSpec = tween(180),
                            label = "dot$i"
                        )
                        Box(
                            Modifier
                                .size(16.dp)
                                .scale(dotScale)
                                .clip(CircleShape)
                                .background(
                                    if (filled) Brush.linearGradient(listOf(Color(0xFFF6D98A), Color(0xFFD4A853)))
                                    else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.08f)))
                                )
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Box(Modifier.height(24.dp), contentAlignment = Alignment.Center) {
                    if (error != null) {
                        Text(error!!, color = Color(0xFFFFA7A0), fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }

                Spacer(Modifier.height(10.dp))

                val keys = listOf(
                    listOf("۱", "۲", "۳"),
                    listOf("۴", "۵", "۶"),
                    listOf("۷", "۸", "۹"),
                    listOf("پاک", "۰", "⌫")
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    keys.forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
                            row.forEach { key ->
                                PinKey(
                                    label = key,
                                    onClick = {
                                        when (key) {
                                            "پاک" -> {
                                                if (pin.isNotEmpty()) {
                                                    haptic(HapticFeedbackConstants.CLOCK_TICK)
                                                    pin = pin.dropLast(1)
                                                    error = null
                                                }
                                            }
                                            "⌫" -> {
                                                pin = ""
                                                error = null
                                                haptic(HapticFeedbackConstants.CLOCK_TICK)
                                            }
                                            else -> {
                                                if (pin.length < 4) {
                                                    val digit = when (key) {
                                                        "۰" -> "0"
                                                        "۱" -> "1"
                                                        "۲" -> "2"
                                                        "۳" -> "3"
                                                        "۴" -> "4"
                                                        "۵" -> "5"
                                                        "۶" -> "6"
                                                        "۷" -> "7"
                                                        "۸" -> "8"
                                                        "۹" -> "9"
                                                        else -> null
                                                    }
                                                    if (digit != null) {
                                                        haptic(HapticFeedbackConstants.KEYBOARD_TAP)
                                                        pin += digit
                                                        error = null
                                                        if (pin.length == 4) {
                                                            val ok = onUnlock(pin)
                                                            if (ok) {
                                                                haptic(HapticFeedbackConstants.CONFIRM)
                                                            } else {
                                                                triggerError()
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))
                Text("برای ورود، فقط رمز خودت را لمس کن", color = Color.White.copy(alpha = 0.42f), fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun PinKey(label: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f, animationSpec = tween(120), label = "keyScale")
    val bg = when (label) {
        "پاک", "⌫" -> Color.White.copy(alpha = 0.06f)
        else -> Color.White.copy(alpha = 0.10f)
    }
    val border = when (label) {
        "پاک", "⌫" -> Color.White.copy(alpha = 0.08f)
        else -> Color(0xFFD4A853).copy(alpha = 0.12f)
    }

    Box(
        modifier = Modifier
            .size(width = 84.dp, height = 68.dp)
            .scale(scale)
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(22.dp))
                .background(Color.Transparent)
        )
        Box(
            Modifier
                .matchParentSize()
                .padding(1.dp)
                .clip(RoundedCornerShape(21.dp))
                .background(border.copy(alpha = 0.0f))
        )
        when (label) {
            "⌫" -> Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "پاک کردن", tint = Color(0xFFF0D48A), modifier = Modifier.size(22.dp))
            "پاک" -> Text(label, color = Color.White.copy(alpha = 0.82f), fontSize = 15.sp, fontWeight = FontWeight.Medium)
            else -> Text(label, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
