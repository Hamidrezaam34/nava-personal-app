package com.nava.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nava.app.data.NoteEntity
import com.nava.app.ui.NavaViewModel
import com.nava.app.util.formatDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(vm: NavaViewModel) {
    val notes by vm.notes.collectAsState()
    var query by remember { mutableStateOf("") }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<NoteEntity?>(null) }

    val filtered = notes.filter {
        val q = query.trim()
        q.isEmpty() || it.title.contains(q) || it.content.contains(q) || it.tags.contains(q) || it.category.contains(q)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showEditor = true }) {
                Icon(Icons.Default.Add, contentDescription = "افزودن")
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("یادداشت‌ها", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("جستجو در یادداشت‌ها...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(Modifier.height(12.dp))
            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("یادداشتی پیدا نشد", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered, key = { it.id }) { note ->
                        ElevatedCard(
                            onClick = { editing = note; showEditor = true },
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (note.pinned) {
                                        Icon(Icons.Default.PushPin, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Text(note.title.ifBlank { "بدون عنوان" }, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    IconButton(onClick = { vm.deleteNote(note) }) { Icon(Icons.Default.Delete, contentDescription = "حذف") }
                                }
                                if (note.content.isNotBlank()) {
                                    Text(note.content, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AssistChip(onClick = {}, label = { Text(note.category) })
                                    if (note.mood.isNotBlank()) AssistChip(onClick = {}, label = { Text(note.mood) })
                                    Spacer(Modifier.weight(1f))
                                    Text(formatDate(note.updatedAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        NoteEditorDialog(
            initial = editing,
            onDismiss = { showEditor = false },
            onSave = { vm.saveNote(it); showEditor = false }
        )
    }
}

@Composable
private fun NoteEditorDialog(initial: NoteEntity?, onDismiss: () -> Unit, onSave: (NoteEntity) -> Unit) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var content by remember { mutableStateOf(initial?.content ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "عمومی") }
    var tags by remember { mutableStateOf(initial?.tags ?: "") }
    var mood by remember { mutableStateOf(initial?.mood ?: "") }
    var pinned by remember { mutableStateOf(initial?.pinned ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "یادداشت جدید" else "ویرایش یادداشت") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان") }, singleLine = true)
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("متن") }, minLines = 3)
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("دسته‌بندی") }, singleLine = true)
                OutlinedTextField(value = tags, onValueChange = { tags = it }, label = { Text("برچسب‌ها (با کاما)") }, singleLine = true)
                OutlinedTextField(value = mood, onValueChange = { mood = it }, label = { Text("حال/حس (اختیاری)") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = pinned, onCheckedChange = { pinned = it })
                    Text("سنجاق شود")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val base = initial ?: NoteEntity(title = "", content = "")
                onSave(base.copy(title = title.trim(), content = content.trim(), category = category.trim().ifBlank { "عمومی" }, tags = tags.trim(), mood = mood.trim(), pinned = pinned))
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
