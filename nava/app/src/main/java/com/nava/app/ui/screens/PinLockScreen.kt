package com.nava.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nava.app.ui.NavaGlassCard
import com.nava.app.ui.navaUi

@Composable
fun PinLockScreen(onUnlock: (String) -> Boolean) {
    val ui = navaUi()
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(ui.deep, ui.accent))),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .offset(x = (-90).dp, y = (-220).dp)
                .size(280.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.09f))
        )
        Box(
            Modifier
                .offset(x = 130.dp, y = 260.dp)
                .size(220.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.07f))
        )

        NavaGlassCard(
            modifier = Modifier.padding(20.dp),
            padding = 24.dp,
            shape = RoundedCornerShape(30.dp),
            tint = ui.surface.copy(alpha = 0.94f)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(ui.accent, ui.glow))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("ن", color = ui.onAccent, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                Text("نوا", color = ui.text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("فضای شخصی شماست", color = ui.muted, fontSize = 12.sp)
                Spacer(Modifier.height(18.dp))
                Text("رمز ورود را وارد کنید", color = ui.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(4) { index ->
                        val filled = index < pin.length
                        Box(
                            Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) ui.accent else ui.line.copy(alpha = 0.55f)
                                )
                        )
                    }
                }
                if (error) {
                    Spacer(Modifier.height(8.dp))
                    Text("رمز اشتباه است، دوباره تلاش کنید", color = ui.danger, fontSize = 11.sp)
                } else {
                    Spacer(Modifier.height(8.dp))
                }

                Spacer(Modifier.height(16.dp))
                val keys = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("پاک", "0", "ورود")
                )
                keys.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        row.forEach { key ->
                            val isAction = key == "ورود"
                            Box(
                                modifier = Modifier
                                    .size(width = 70.dp, height = 48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isAction) Brush.linearGradient(listOf(ui.accent, ui.glow))
                                        else Brush.linearGradient(listOf(ui.surface2, ui.surface2))
                                    )
                                    .clickable {
                                        when (key) {
                                            "پاک" -> {
                                                if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                                error = false
                                            }
                                            "ورود" -> {
                                                if (pin.length == 4) {
                                                    if (!onUnlock(pin)) {
                                                        error = true
                                                        pin = ""
                                                    }
                                                }
                                            }
                                            else -> {
                                                if (pin.length < 4) {
                                                    pin += key
                                                    error = false
                                                    if (pin.length == 4 && !onUnlock(pin)) {
                                                        error = true
                                                        pin = ""
                                                    }
                                                }
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    key,
                                    color = if (isAction) ui.onAccent else ui.text,
                                    fontSize = 15.sp,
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
