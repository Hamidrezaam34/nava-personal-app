package com.nava.app.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nava.app.ui.navaUi
import com.nava.app.ui.rememberNavaFeedback
import kotlinx.coroutines.launch

@Composable
fun PinLockScreen(onUnlock: (String) -> Boolean) {
    val ui = navaUi()
    val feedback = rememberNavaFeedback()
    val scope = rememberCoroutineScope()
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var entered by remember { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }
    val logoScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.86f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "pin-logo"
    )

    LaunchedEffect(Unit) { entered = true }

    fun triggerError() {
        error = true
        pin = ""
        feedback(HapticFeedbackConstants.REJECT)
        scope.launch {
            shake.snapTo(0f)
            listOf(18f, -16f, 12f, -10f, 6f, -4f, 0f).forEach {
                shake.animateTo(it, tween(45, easing = FastOutSlowInEasing))
            }
        }
    }

    fun submit() {
        if (pin.length == 4) {
            if (!onUnlock(pin)) triggerError() else feedback(HapticFeedbackConstants.CONFIRM)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF090A0E), ui.deep, ui.accent.copy(alpha = 0.75f)))),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .offset(x = (-110).dp, y = (-260).dp)
                .size(320.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(ui.glow.copy(alpha = 0.22f), Color.Transparent)))
        )
        Box(
            Modifier
                .offset(x = 140.dp, y = 280.dp)
                .size(260.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(ui.accent.copy(alpha = 0.28f), Color.Transparent)))
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(22.dp)
                .offset(x = shake.value.dp)
        ) {
            Box(
                Modifier
                    .size(84.dp)
                    .graphicsLayer { scaleX = logoScale; scaleY = logoScale }
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(ui.accent, ui.glow))),
                contentAlignment = Alignment.Center
            ) {
                Text("ن", color = ui.onAccent, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(14.dp))
            Text("نوا", color = Color(0xFFF8F6F1), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Text("فضای امن و شخصی شما", color = Color(0xFFD8D3C8), fontSize = 12.sp)
            Spacer(Modifier.height(20.dp))

            Box(
                Modifier
                    .clip(RoundedCornerShape(30.dp))
                    .background(ui.surface.copy(alpha = 0.92f))
                    .border(1.dp, ui.line.copy(alpha = 0.7f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 22.dp, vertical = 24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("رمز ورود را وارد کنید", color = ui.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        repeat(4) { index ->
                            val filled = index < pin.length
                            val dotScale by animateFloatAsState(
                                targetValue = if (filled) 1.15f else 1f,
                                animationSpec = tween(160),
                                label = "pin-dot-$index"
                            )
                            Box(
                                Modifier
                                    .size(14.dp)
                                    .graphicsLayer { scaleX = dotScale; scaleY = dotScale }
                                    .clip(CircleShape)
                                    .background(
                                        if (filled) Brush.linearGradient(listOf(ui.accent, ui.glow))
                                        else Brush.linearGradient(listOf(ui.line, ui.line))
                                    )
                            )
                        }
                    }
                    AnimatedVisibility(
                        visible = error,
                        enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.95f),
                        exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.95f)
                    ) {
                        Text(
                            "رمز اشتباه است، دوباره تلاش کنید",
                            color = ui.danger,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))

                    val keys = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("پاک", "0", "ورود")
                    )
                    keys.forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 5.dp)
                        ) {
                            row.forEach { key ->
                                val isAction = key == "ورود"
                                val interaction = remember { MutableInteractionSource() }
                                val pressed by interaction.collectIsPressedAsState()
                                val scale by animateFloatAsState(
                                    targetValue = if (pressed) 0.94f else 1f,
                                    animationSpec = tween(90),
                                    label = "pin-key-$key"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(width = 74.dp, height = 52.dp)
                                        .graphicsLayer { scaleX = scale; scaleY = scale }
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(
                                            if (isAction) Brush.linearGradient(listOf(ui.accent, ui.glow))
                                            else Brush.linearGradient(
                                                listOf(
                                                    ui.surface2,
                                                    if (ui.dark) Color(0xFF232732) else Color(0xFFF1EEE8)
                                                )
                                            )
                                        )
                                        .border(
                                            1.dp,
                                            if (isAction) Color.Transparent else ui.line.copy(alpha = 0.6f),
                                            RoundedCornerShape(18.dp)
                                        )
                                        .clickable(interactionSource = interaction, indication = null) {
                                            when (key) {
                                                "پاک" -> {
                                                    if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                                    error = false
                                                    feedback(HapticFeedbackConstants.CLOCK_TICK)
                                                }
                                                "ورود" -> {
                                                    feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                                    submit()
                                                }
                                                else -> {
                                                    if (pin.length < 4) {
                                                        pin += key
                                                        error = false
                                                        feedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                                        if (pin.length == 4) submit()
                                                    }
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        key,
                                        color = if (isAction) ui.onAccent else ui.text,
                                        fontSize = if (isAction) 14.sp else 18.sp,
                                        fontWeight = if (isAction) FontWeight.Bold else FontWeight.Medium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
