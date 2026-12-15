package com.nava.app.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nava.app.data.TaskEntity
import com.nava.app.ui.NavaViewModel
import com.nava.app.util.formatDateTime
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(vm: NavaViewModel) {
    val tasks by vm.tasks.collectAsState()
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("همه") }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<TaskEntity?>(null) }

    val filtered = tasks.filter { t ->
        val q = query.trim()
        val match = q.isEmpty() || t.title.contains(q) || t.description.contains(q) || t.category.contains(q)
        val f = when (filter) {
            "امروز" -> {
                val cal = Calendar.getInstance()
                val start = (cal.clone() as Calendar).apply { set(Calendar.HOUR_OF_DAY,0); set(Calendar.MINUTE,0); set(Calendar.SECOND,0); set(Calendar.MILLISECOND,0) }.timeInMillis
                val end = start + 24L*60*60*1000
                t.dueAt != null && t.dueAt!! in start until end
            }
            "انجام‌شده" -> t.isDone
            "در انتظار" -> !t.isDone
            else -> true
        }
        match && f
    }

    Scaffold(
        floatingActionButton = { FloatingActionButton(onClick = { editing = null; showEditor = true }) { Icon(Icons.Default.Add, contentDescription = "افزودن") } }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("کارها و برنامه‌ریزی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("جستجو در کارها...") }, leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true, shape = RoundedCornerShape(16.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("همه", "امروز", "در انتظار", "انجام‌شده").forEach { f ->
                    FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) })
                }
            }
            Spacer(Modifier.height(10.dp))
            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("کاری یافت نشد", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered, key = { it.id }) { task ->
                        ElevatedCard(onClick = { editing = task; showEditor = true }, shape = RoundedCornerShape(18.dp)) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                                Checkbox(checked = task.isDone, onCheckedChange = { vm.toggleTaskDone(task) })
                                Column(Modifier.weight(1f)) {
                                    Text(task.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (task.description.isNotBlank()) Text(task.description, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        AssistChip(onClick = {}, label = { Text(task.priority) })
                                        AssistChip(onClick = {}, label = { Text(task.category) })
                                        if (task.dueAt != null) {
                                            Icon(Icons.Default.Notifications, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                            Text(formatDateTime(task.dueAt!!), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                                IconButton(onClick = { vm.deleteTask(task) }) { Icon(Icons.Default.Delete, contentDescription = "حذف") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        TaskEditorDialog(initial = editing, onDismiss = { showEditor = false }, onSave = { vm.saveTask(it); showEditor = false })
    }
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
            cal.set(Calendar.YEAR, y); cal.set(Calendar.MONTH, m); cal.set(Calendar.DAY_OF_MONTH, d)
            TimePickerDialog(context, { _, h, min ->
                cal.set(Calendar.HOUR_OF_DAY, h); cal.set(Calendar.MINUTE, min); cal.set(Calendar.SECOND, 0)
                dueAt = cal.timeInMillis
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "کار جدید" else "ویرایش کار") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("توضیح") }, minLines = 2)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("کم", "متوسط", "زیاد").forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
                    }
                }
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("دسته‌بندی") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { pickDateTime() }) { Text(if (dueAt == null) "انتخاب زمان یادآور" else "تغییر زمان") }
                    if (dueAt != null) TextButton(onClick = { dueAt = null }) { Text("حذف زمان") }
                }
                if (dueAt != null) Text("یادآور: ${formatDateTime(dueAt!!)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        },
        confirmButton = {
            Button(onClick = {
                val base = initial ?: TaskEntity(title = "")
                onSave(base.copy(title = title.trim(), description = desc.trim(), priority = priority, category = category.trim().ifBlank { "شخصی" }, dueAt = dueAt))
            }, enabled = title.isNotBlank()) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
