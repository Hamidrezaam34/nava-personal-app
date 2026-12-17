package com.nava.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Note
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nava.app.ui.theme.LocalNavaDark
import com.nava.app.ui.theme.LocalNavaPalette

data class NavaUi(
    val dark: Boolean,
    val accent: Color,
    val glow: Color,
    val soft: Color,
    val deep: Color,
    val onAccent: Color,
    val surface: Color,
    val surface2: Color,
    val line: Color,
    val text: Color,
    val muted: Color,
    val success: Color,
    val danger: Color,
    val warning: Color
)

@Composable
fun navaUi(): NavaUi {
    val p = LocalNavaPalette.current
    val dark = LocalNavaDark.current
    return if (dark) {
        NavaUi(
            dark = true,
            accent = p.accent,
            glow = p.glow,
            soft = p.accentSoft.copy(alpha = 0.18f),
            deep = p.deep,
            onAccent = p.onAccent,
            surface = Color(0xFF15171D),
            surface2 = Color(0xFF1B1E26),
            line = Color(0xFF30343F),
            text = Color(0xFFF6F4EF),
            muted = Color(0xFFAEB0B9),
            success = Color(0xFF54D19B),
            danger = Color(0xFFFF7A8A),
            warning = Color(0xFFFFC46B)
        )
    } else {
        NavaUi(
            dark = false,
            accent = p.accent,
            glow = p.glow,
            soft = p.accentSoft.copy(alpha = 0.42f),
            deep = p.deep,
            onAccent = p.onAccent,
            surface = Color(0xFFFFFFFF),
            surface2 = Color(0xFFF6F4EF),
            line = Color(0xFFE4DFD6),
            text = Color(0xFF17181C),
            muted = Color(0xFF62646C),
            success = Color(0xFF16865F),
            danger = Color(0xFFC53C52),
            warning = Color(0xFFB47416)
        )
    }
}

@Composable
fun NavaBackground(content: @Composable () -> Unit) {
    val ui = navaUi()
    val start = if (ui.dark) Color(0xFF0B0C10) else Color(0xFFFBF9F5)
    val end = if (ui.dark) Color(0xFF11131A) else Color(0xFFF1EDE5)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(start, end)))
    ) {
        Box(
            modifier = Modifier
                .offset(x = 120.dp, y = (-90).dp)
                .size(320.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(ui.accent.copy(alpha = if (ui.dark) 0.18f else 0.13f), Color.Transparent),
                        radius = 320f
                    )
                )
        )
        Box(
            modifier = Modifier
                .offset(x = (-140).dp, y = 260.dp)
                .size(300.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(ui.glow.copy(alpha = if (ui.dark) 0.10f else 0.16f), Color.Transparent),
                        radius = 300f
                    )
                )
        )
        content()
    }
}

@Composable
fun NavaGlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    tint: Color? = null,
    padding: androidx.compose.ui.unit.Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val ui = navaUi()
    val cardColor = tint ?: ui.surface2

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(cardColor, shape)
            .border(1.dp, ui.line.copy(alpha = if (ui.dark) 0.7f else 0.5f), shape)
            .clip(shape)
            .padding(padding),
        content = content
    )
}

@Composable
fun NavaPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.34f), shape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun NavaSectionTitle(
    title: String,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val ui = navaUi()
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(width = 4.dp, height = 20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Brush.linearGradient(listOf(ui.accent, ui.glow)))
            )
            Spacer(Modifier.width(9.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ui.text)
        }
        if (action != null && onAction != null) {
            Text(
                text = action,
                color = ui.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClickLabel = action, onClick = onAction)
            )
        }
    }
}

@Composable
fun NavaFab(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ui = navaUi()
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = modifier
            .shadow(14.dp, shape, clip = false)
            .clip(shape)
            .background(Brush.linearGradient(listOf(ui.accent, ui.glow)))
            .navaPress(onClickLabel = text, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = ui.onAccent, modifier = Modifier.size(20.dp))
        Text(text, color = ui.onAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun NavaProgressRing(
    progress: Float,
    centerText: String,
    caption: String,
    modifier: Modifier = Modifier
) {
    val ui = navaUi()
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(800),
        label = "nava-progress"
    )

    Box(modifier.size(104.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            drawArc(
                color = ui.line,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke)
            )
            if (animated > 0f) {
                drawArc(
                    brush = Brush.linearGradient(listOf(ui.accent, ui.glow)),
                    startAngle = -90f,
                    sweepAngle = 360f * animated,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(centerText, color = ui.text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(caption, color = ui.muted, fontSize = 10.sp)
        }
    }
}

@Composable
fun NavaEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val ui = navaUi()
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.size(112.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(ui.accent.copy(alpha = 0.07f))
            )
            Box(
                Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .border(1.dp, ui.accent.copy(alpha = 0.22f), CircleShape)
            )
            Box(
                Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(ui.accent.copy(alpha = 0.26f), ui.glow.copy(alpha = 0.10f)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = ui.accent, modifier = Modifier.size(30.dp))
            }
            Box(
                Modifier
                    .offset(x = 42.dp, y = (-34).dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(ui.glow.copy(alpha = 0.75f))
            )
            Box(
                Modifier
                    .offset(x = (-38).dp, y = 32.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(ui.accent.copy(alpha = 0.55f))
            )
        }
        Text(
            title,
            color = ui.text,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            subtitle,
            color = ui.muted,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun NavaDialogButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    primary: Boolean = true,
    modifier: Modifier = Modifier
) {
    val ui = navaUi()
    val shape = RoundedCornerShape(16.dp)
    val background = if (primary) {
        Brush.linearGradient(listOf(ui.accent, ui.glow))
    } else {
        Brush.linearGradient(listOf(ui.surface, ui.surface2))
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(background)
            .border(1.dp, if (primary) Color.Transparent else ui.line, shape)
            .navaPress(enabled = enabled, onClickLabel = text, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (primary) ui.onAccent else ui.text,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
fun NavaEditorDialog(
    title: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    saveEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val ui = navaUi()
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.90f, animationSpec = tween(260)) + slideInVertically(initialOffsetY = { it / 12 }, animationSpec = tween(260)),
            exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.94f, animationSpec = tween(160))
        ) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = ui.surface2,
                shadowElevation = 28.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .imePadding()
            ) {
                Column {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(Brush.linearGradient(listOf(ui.accent, ui.glow)))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(ui.accent, ui.glow))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Add,
                                    contentDescription = null,
                                    tint = ui.onAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = ui.text)
                                Text("هر چیز خوبی از یک قدم کوچک شروع میشود", color = ui.muted, fontSize = 11.sp)
                            }
                        }
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            content = content
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NavaDialogButton("ذخیره", onSave, saveEnabled, modifier = Modifier.weight(1f))
                            NavaDialogButton("انصراف", onDismiss, primary = false, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NavaConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "حذف",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val ui = navaUi()
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(160)) + scaleIn(initialScale = 0.88f, animationSpec = tween(240)),
            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.94f, animationSpec = tween(150))
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = ui.surface2,
                shadowElevation = 24.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(ui.danger.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = null,
                            tint = ui.danger,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(title, color = ui.text, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(message, color = ui.muted, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NavaDialogButton(confirmLabel, {
                            onConfirm()
                            onDismiss()
                        })
                        NavaDialogButton("منصرف شدم", onDismiss, primary = false)
                    }
                }
            }
        }
    }
}
