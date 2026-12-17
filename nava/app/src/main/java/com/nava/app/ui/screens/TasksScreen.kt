package com.nava.app.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nava.app.data.TaskEntity
import com.nava.app.ui.NavaConfirmDialog
import com.nava.app.ui.NavaEditorDialog
import com.nava.app.ui.NavaEmptyState
import com.nava.app.ui.NavaFab
import com.nava.app.ui.NavaGlassCard
import com.nava.app.ui.NavaPill
import com.nava.app.ui.NavaProgressRing
import com.nava.app.ui.NavaSectionTitle
import com.nava.app.ui.NavaViewModel
import com.nava.app.ui.animatedCountInt
import com.nava.app.ui.navaPress
import com.nava.app.ui.navaUi
import com.nava.app.ui.rememberNavaFeedback
import com.nava.app.util.formatDateTime
import java.util.Calendar

@Composable
fun TasksScreen(vm: NavaViewModel, startAdd: Boolean = false) {
    val ui = navaUi()
    val feedback = rememberNavaFeedback()
    val tasks by vm.tasks.collectAsState()
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("همه") }
    var showEditor by remember { mutableStateOf(startAdd) }
    var editing by remember { mutableStateOf<TaskEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<TaskEntity?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(startAdd) {
        if (startAdd) {
            editing = null
            showEditor = true
        }
    }

    val done = remember(tasks) { tasks.count { it.isDone } }
    val progress = if (tasks.isEmpty()) 0f else done.toFloat() / tasks.size
    val allDone = tasks.isNotEmpty() && done == tasks.size
    val doneAnimated = animatedCountInt(done)
    val percentAnimated = animatedCountInt((progress * 100).toInt())
    val waitingAnimated = animatedCountInt(tasks.size - done)
    val todayRange = rememberTodayRange()
    val filtered = remember(tasks, query, filter, todayRange) {
        val q = query.trim()
        tasks.filter { t ->
            val match = q.isEmpty() || t.title.contains(q) || t.description.contains(q) || t.category.contains(q)
            val f = when (filter) {
                "امروز" -> t.dueAt != null && t.dueAt!! in todayRange
                "انجام‌شده" -> t.isDone
                "در انتظار" -> !t.isDone
                else -> true
            }
            match && f
        }.sortedWith(compareBy<TaskEntity> { it.isDone }.thenBy { it.dueAt ?: Long.MAX_VALUE })
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("کارها و برنامه", color = ui.text, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("قدم به قدم جلو برو", color = ui.muted, fontSize = 12.sp)
                    }
                    NavaPill("$doneAnimated/${tasks.size} انجام شده", ui.accent)
                }
            }

            item {
                NavaGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NavaProgressRing(progress = progress, centerText = "$percentAnimated%", caption = "پیشرفت")
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("امروز چقدر پیش رفتی؟", color = ui.text, fontWeight = FontWeight.Bold)
                            Text("$waitingAnimated کار در انتظار است", color = ui.muted, fontSize = 12.sp)
                            NavaPill(if (allDone) "عالی، همه کارها تمام شد" else "هر کار کوچکی حساب است", ui.accent)
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(
                    visible = allDone,
                    enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = tween(260)),
                    exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.96f, animationSpec = tween(160))
                ) {
                    NavaGlassCard(tint = ui.success.copy(alpha = 0.12f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.linearGradient(listOf(ui.success.copy(alpha = 0.35f), ui.accent.copy(alpha = 0.18f)))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.CheckCircle, null, tint = ui.success, modifier = Modifier.size(26.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("همه کارها انجام شد 🎉", color = ui.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("امروز واقعاً عالی بودی، از این انرژی لذت ببر", color = ui.muted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("جستجو در کارها...", color = ui.muted, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = ui.muted, modifier = Modifier.size(20.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("همه", "امروز", "در انتظار", "انجام‌شده").forEach { f ->
                        FilterChip(
                            selected = filter == f,
                            onClick = {
                                feedback(HapticFeedbackConstants.CLOCK_TICK)
                                filter = f
                            },
                            label = { Text(f, fontSize = 12.sp) }
                        )
                    }
                }
            }

            item { NavaSectionTitle("لیست کارها") }

            if (filtered.isEmpty()) {
                item {
                    NavaGlassCard {
                        NavaEmptyState(Icons.Filled.CheckCircle, "کاری یافت نشد", "یک کار جدید اضافه کن یا فیلتر را عوض کن")
                    }
                }
            } else {
                items(filtered, key = { it.id }) { task ->
                    SwipeTaskCard(
                        task = task,
                        ui = ui,
                        onEdit = {
                            editing = task
                            showEditor = true
                        },
                        onToggle = {
                            feedback(if (!task.isDone) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.CLOCK_TICK)
                            vm.toggleTaskDone(task)
                        },
                        onDeleteRequest = {
                            feedback(HapticFeedbackConstants.LONG_PRESS)
                            pendingDelete = task
                        }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = toast != null,
            enter = fadeIn(tween(180)) + slideInVertically(initialOffsetY = { it / 6 }, animationSpec = tween(220)),
            exit = fadeOut(tween(140)) + slideOutVertically(targetOffsetY = { it / 6 }, animationSpec = tween(160)),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 92.dp)
        ) {
            NavaGlassCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, null, tint = ui.success, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(toast ?: "", color = ui.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        NavaFab(
            text = "کار جدید",
            icon = Icons.Filled.Add,
            onClick = {
                feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                editing = null
                showEditor = true
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        )
    }

    if (showEditor) {
        TaskEditorDialog(
            initial = editing,
            onDismiss = { showEditor = false },
            onSave = {
                feedback(HapticFeedbackConstants.CONFIRM)
                vm.saveTask(it)
                showEditor = false
                toast = if (editing == null) "کار جدید اضافه شد ✨" else "کار بهروز شد ✨"
            }
        )
    }
    pendingDelete?.let { task ->
        NavaConfirmDialog(
            title = "حذف کار؟",
            message = "کار «${task.title.ifBlank { "بدون عنوان" }}» پاک میشود. مطمئن هستید؟",
            onConfirm = {
                feedback(HapticFeedbackConstants.LONG_PRESS)
                vm.deleteTask(task)
                pendingDelete = null
                toast = "کار حذف شد"
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun SwipeTaskCard(
    task: TaskEntity,
    ui: com.nava.app.ui.NavaUi,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
    onDeleteRequest: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState()
    LaunchedEffect(dismissState.settledValue) {
        if (dismissState.settledValue != SwipeToDismissBoxValue.Settled) {
            when (dismissState.dismissDirection) {
                SwipeToDismissBoxValue.EndToStart -> onToggle()
                SwipeToDismissBoxValue.StartToEnd -> onDeleteRequest()
                SwipeToDismissBoxValue.Settled -> Unit
            }
            runCatching { dismissState.reset() }
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        modifier = Modifier.fillMaxWidth(),
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val color = when (direction) {
                SwipeToDismissBoxValue.EndToStart -> ui.success.copy(alpha = 0.22f)
                SwipeToDismissBoxValue.StartToEnd -> ui.danger.copy(alpha = 0.22f)
                SwipeToDismissBoxValue.Settled -> Color.Transparent
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(color),
                contentAlignment = if (direction == SwipeToDismissBoxValue.EndToStart) Alignment.CenterEnd else Alignment.CenterStart
            ) {
                if (direction != SwipeToDismissBoxValue.Settled) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Icon(
                            if (direction == SwipeToDismissBoxValue.EndToStart) Icons.Filled.CheckCircle else Icons.Filled.Delete,
                            contentDescription = null,
                            tint = if (direction == SwipeToDismissBoxValue.EndToStart) ui.success else ui.danger,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            if (direction == SwipeToDismissBoxValue.EndToStart) "انجام" else "حذف",
                            color = if (direction == SwipeToDismissBoxValue.EndToStart) ui.success else ui.danger,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) {
        NavaGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .navaPress(onClickLabel = task.title, onClick = onEdit),
            padding = 14.dp
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Checkbox(
                    checked = task.isDone,
                    onCheckedChange = { onToggle() },
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        task.title,
                        color = if (task.isDone) ui.muted else ui.text,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (task.description.isNotBlank()) {
                        Text(task.description, color = ui.muted, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NavaPill(task.priority, priorityColor(task.priority, ui))
                        Spacer(Modifier.width(6.dp))
                        NavaPill(task.category, ui.accent)
                        if (task.dueAt != null) {
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Filled.Notifications, null, tint = ui.glow, modifier = Modifier.size(13.dp))
                            Text(formatDateTime(task.dueAt!!), color = ui.muted, fontSize = 10.sp)
                        }
                    }
                }
                IconButton(onClick = onDeleteRequest, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Delete, null, tint = ui.danger, modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

@Composable
private fun priorityColor(priority: String, ui: com.nava.app.ui.NavaUi) = when (priority) {
    "زیاد" -> ui.danger
    "کم" -> ui.success
    else -> ui.warning
}

@Composable
private fun rememberTodayRange(): LongRange = remember {
    val cal = Calendar.getInstance()
    val start = (cal.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    start until (start + 24L * 60 * 60 * 1000)
}

@Composable
private fun TaskEditorDialog(initial: TaskEntity?, onDismiss: () -> Unit, onSave: (TaskEntity) -> Unit) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var desc by remember { mutableStateOf(initial?.description ?: "") }
    var priority by remember { mutableStateOf(initial?.priority ?: "متوسط") }
    var category by remember { mutableStateOf(initial?.category ?: "شخصی") }
    var dueAt by remember { mutableStateOf<Long?>(initial?.dueAt) }

    fun pickDateTime() {
        val cal = Calendar.getInstance().apply { timeInMillis = dueAt ?: System.currentTimeMillis() }
        DatePickerDialog(context, { _, y, m, d ->
            cal.set(Calendar.YEAR, y)
            cal.set(Calendar.MONTH, m)
            cal.set(Calendar.DAY_OF_MONTH, d)
            TimePickerDialog(context, { _, h, min ->
                cal.set(Calendar.HOUR_OF_DAY, h)
                cal.set(Calendar.MINUTE, min)
                cal.set(Calendar.SECOND, 0)
                dueAt = cal.timeInMillis
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    NavaEditorDialog(
        title = if (initial == null) "کار جدید" else "ویرایش کار",
        onDismiss = onDismiss,
        saveEnabled = title.isNotBlank(),
        onSave = {
            val base = initial ?: TaskEntity(title = "")
            onSave(
                base.copy(
                    title = title.trim(),
                    description = desc.trim(),
                    priority = priority,
                    category = category.trim().ifBlank { "شخصی" },
                    dueAt = dueAt
                )
            )
        }
    ) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان کار") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("توضیح") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("کم", "متوسط", "زیاد").forEach { p ->
                FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p, fontSize = 12.sp) })
            }
        }
        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("دسته بندی") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.OutlinedButton(onClick = { pickDateTime() }) {
                Text(if (dueAt == null) "انتخاب یادآور" else "تغییر زمان")
            }
            if (dueAt != null) {
                androidx.compose.material3.TextButton(onClick = { dueAt = null }) { Text("حذف زمان") }
            }
        }
        if (dueAt != null) {
            Text("یادآور: ${formatDateTime(dueAt!!)}", color = androidx.compose.material3.MaterialTheme.colorScheme.primary, fontSize = 12.sp)
        }
    }
}
