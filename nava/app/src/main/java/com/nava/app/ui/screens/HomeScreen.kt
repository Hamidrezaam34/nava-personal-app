package com.nava.app.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Note
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nava.app.ui.NavaEmptyState
import com.nava.app.ui.NavaGlassCard
import com.nava.app.ui.NavaPill
import com.nava.app.ui.NavaProgressRing
import com.nava.app.ui.NavaSectionTitle
import com.nava.app.ui.NavaViewModel
import com.nava.app.ui.animatedCount
import com.nava.app.ui.animatedCountInt
import com.nava.app.ui.navaPress
import com.nava.app.ui.navaUi
import com.nava.app.ui.rememberNavaFeedback
import com.nava.app.util.formatDateTime
import com.nava.app.util.tomans
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(vm: NavaViewModel, onNavigate: (String) -> Unit) {
    val ui = navaUi()
    val feedback = rememberNavaFeedback()
    val settings by vm.settings.collectAsState()
    val dash by vm.dashboard.collectAsState()
    val notes by vm.notes.collectAsState()
    val tasks by vm.tasks.collectAsState()

    var fabExpanded by remember { mutableStateOf(false) }

    val name = settings.userName.ifBlank { "کاربر عزیز" }
    val counts = remember(tasks) { Pair(tasks.count { it.isDone }, tasks.count { !it.isDone }) }
    val doneCount = counts.first
    val openCount = counts.second
    val progress = if (tasks.isEmpty()) 0f else doneCount.toFloat() / tasks.size
    val today = rememberToday()

    val notesCount = animatedCountInt(notes.size)
    val openTasksCount = animatedCountInt(openCount)
    val doneTasksCount = animatedCountInt(doneCount)
    val progressPercent = animatedCountInt((progress * 100).toInt())
    val income = animatedCount(dash.monthIncome)
    val expense = animatedCount(dash.monthExpense)
    val balance = animatedCount(dash.monthBalance)

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(30.dp))
                        .background(Brush.linearGradient(listOf(ui.deep, ui.accent)))
                        .padding(22.dp)
                ) {
                    Box(
                        Modifier
                            .offset(x = (-40).dp, y = (-60).dp)
                            .size(180.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                    )
                    Box(
                        Modifier
                            .offset(x = 180.dp, y = 70.dp)
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                    )
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("ن", color = ui.onAccent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("نوا", color = ui.onAccent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                Text("همراه هوشمند تو", color = ui.onAccent.copy(alpha = 0.72f), fontSize = 10.sp)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Text("سلام $name 👋", color = ui.onAccent, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("امروزت را با نوا زیبا و منظم پیش ببر", color = ui.onAccent.copy(alpha = 0.82f), fontSize = 13.sp)
                        Spacer(Modifier.height(12.dp))
                        NavaPill(text = today, color = ui.onAccent)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickAction(
                        title = "یادداشت",
                        icon = Icons.Filled.Note,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            onNavigate("notes")
                        }
                    )
                    QuickAction(
                        title = "کارها",
                        icon = Icons.Filled.CheckCircle,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            onNavigate("tasks")
                        }
                    )
                    QuickAction(
                        title = "مالی",
                        icon = Icons.Filled.AccountBalanceWallet,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            onNavigate("finance")
                        }
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        title = "یادداشت‌ها",
                        value = notesCount.toString(),
                        icon = Icons.Filled.Note,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "کارهای باز",
                        value = openTasksCount.toString(),
                        icon = Icons.Filled.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                NavaGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(ui.soft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AccountBalanceWallet, null, tint = ui.accent, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("خلاصه مالی این ماه", color = ui.text, fontWeight = FontWeight.Bold)
                            Text("گزارش جریان پول این ماه", color = ui.muted, fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MoneyCol("درآمد", tomans(income), ui.success)
                        MoneyCol("هزینه", tomans(expense), ui.danger)
                        MoneyCol("تراز", tomans(balance), ui.accent)
                    }
                    Spacer(Modifier.height(12.dp))
                    val ratio = if (dash.monthIncome <= 0) 0f else (dash.monthExpense.toFloat() / dash.monthIncome).coerceIn(0f, 1f)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(ui.line.copy(alpha = 0.5f))
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(ratio)
                                .height(6.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Brush.linearGradient(listOf(ui.accent, ui.glow)))
                        )
                    }
                }
            }

            item {
                NavaGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NavaProgressRing(progress = progress, centerText = "$progressPercent%", caption = "پیشرفت")
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text("پیشرفت کارها", color = ui.text, fontWeight = FontWeight.Bold, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Text("$doneTasksCount انجام شده از ${tasks.size} کار", color = ui.muted, fontSize = 12.sp)
                            Spacer(Modifier.height(10.dp))
                            NavaPill("هر قدم کوچک ارزشمند است", ui.accent)
                        }
                    }
                }
            }

            item { NavaSectionTitle("کارهای امروز", action = "همه کارها", onAction = { onNavigate("tasks") }) }
            if (dash.todayTasks.isEmpty()) {
                item {
                    NavaGlassCard {
                        NavaEmptyState(Icons.Filled.CheckCircle, "کاری برای امروز ثبت نشده", "یک کار جدید بساز تا یادآورش شویم")
                    }
                }
            } else {
                items(dash.todayTasks, key = { "t${it.id}" }) { task ->
                    NavaGlassCard(
                        modifier = Modifier.navaPress(onClickLabel = task.title) {
                            feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            onNavigate("tasks")
                        },
                        padding = 14.dp
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ui.accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.CheckCircle, null, tint = ui.accent, modifier = Modifier.size(19.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(task.title, color = ui.text, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                task.dueAt?.let { Text(formatDateTime(it), color = ui.muted, fontSize = 11.sp) }
                            }
                            NavaPill(task.priority, priorityColor(task.priority, ui))
                        }
                    }
                }
            }

            item { NavaSectionTitle("یادداشت‌های اخیر", action = "همه یادداشت‌ها", onAction = { onNavigate("notes") }) }
            if (dash.recentNotes.isEmpty()) {
                item {
                    NavaGlassCard {
                        NavaEmptyState(Icons.Filled.Note, "هنوز یادداشتی نداری", "اولین یادداشتت را بنویس")
                    }
                }
            } else {
                items(dash.recentNotes, key = { "n${it.id}" }) { note ->
                    NavaGlassCard(
                        modifier = Modifier.navaPress(onClickLabel = note.title) {
                            feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            onNavigate("notes")
                        },
                        padding = 14.dp
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier
                                    .size(width = 4.dp, height = 42.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Brush.linearGradient(listOf(ui.accent, ui.glow)))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(note.title.ifBlank { "بدون عنوان" }, color = ui.text, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (note.content.isNotBlank()) {
                                    Text(note.content, color = ui.muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.End
        ) {
            AnimatedVisibility(
                visible = fabExpanded,
                enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.86f, animationSpec = tween(180)),
                exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.9f, animationSpec = tween(140))
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    QuickCreateItem("یادداشت", Icons.Filled.Note) {
                        fabExpanded = false
                        feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        onNavigate("notes?add=1")
                    }
                    QuickCreateItem("کار", Icons.Filled.CheckCircle) {
                        fabExpanded = false
                        feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        onNavigate("tasks?add=1")
                    }
                    QuickCreateItem("تراکنش", Icons.Filled.AccountBalanceWallet) {
                        fabExpanded = false
                        feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        onNavigate("finance?add=1")
                    }
                }
            }

            Box(
                modifier = Modifier
                    .shadow(14.dp, CircleShape, clip = false)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(ui.accent, ui.glow)))
                    .navaPress(onClickLabel = "ساخت سریع") {
                        fabExpanded = !fabExpanded
                        feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    }
                    .size(58.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (fabExpanded) Icons.Filled.Close else Icons.Filled.Add,
                    contentDescription = null,
                    tint = ui.onAccent,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickAction(title: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val ui = navaUi()
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(ui.surface.copy(alpha = 0.85f))
            .navaPress(onClickLabel = title, onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(ui.accent.copy(alpha = 0.28f), ui.glow.copy(alpha = 0.10f)))),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = ui.accent, modifier = Modifier.size(21.dp))
        }
        Text(title, color = ui.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun QuickCreateItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    val ui = navaUi()
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(ui.surface2.copy(alpha = 0.96f))
            .border(1.dp, ui.line.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            .navaPress(onClickLabel = label, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, color = ui.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Box(
            Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ui.accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = ui.accent, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    val ui = navaUi()
    NavaGlassCard(modifier = modifier, padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ui.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = ui.accent, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(value, color = ui.text, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text(title, color = ui.muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun MoneyCol(label: String, value: String, color: Color) {
    val ui = navaUi()
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = ui.muted, fontSize = 11.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun priorityColor(priority: String, ui: com.nava.app.ui.NavaUi): Color = when (priority) {
    "زیاد" -> ui.danger
    "کم" -> ui.success
    else -> ui.warning
}

@Composable
private fun rememberToday(): String = remember {
    SimpleDateFormat("EEEE، d MMMM", Locale("fa", "IR")).format(Date())
}
