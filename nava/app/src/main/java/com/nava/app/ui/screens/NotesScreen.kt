package com.nava.app.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nava.app.data.NoteEntity
import com.nava.app.ui.NavaConfirmDialog
import com.nava.app.ui.NavaEditorDialog
import com.nava.app.ui.NavaEmptyState
import com.nava.app.ui.NavaFab
import com.nava.app.ui.NavaGlassCard
import com.nava.app.ui.NavaPill
import com.nava.app.ui.NavaSectionTitle
import com.nava.app.ui.NavaViewModel
import com.nava.app.ui.animatedCountInt
import com.nava.app.ui.navaPress
import com.nava.app.ui.navaUi
import com.nava.app.ui.rememberNavaFeedback
import com.nava.app.util.formatDate

@Composable
fun NotesScreen(vm: NavaViewModel, startAdd: Boolean = false) {
    val ui = navaUi()
    val feedback = rememberNavaFeedback()
    val notes by vm.notes.collectAsState()
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("همه") }
    var showEditor by remember { mutableStateOf(startAdd) }
    var editing by remember { mutableStateOf<NoteEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<NoteEntity?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(startAdd) {
        if (startAdd) {
            editing = null
            showEditor = true
        }
    }

    val noteCount = animatedCountInt(notes.size)
    val categories = remember(notes) {
        listOf("همه") + notes.map { it.category }.filter { it.isNotBlank() }.distinct().take(6)
    }
    val filtered = remember(notes, query, category) {
        val q = query.trim()
        notes
            .filter { category == "همه" || it.category == category }
            .filter { q.isEmpty() || it.title.contains(q) || it.content.contains(q) || it.tags.contains(q) || it.category.contains(q) }
            .sortedByDescending { it.pinned }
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
                        Text("یادداشت‌ها", color = ui.text, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("افکارت را اینجا نگه دار", color = ui.muted, fontSize = 12.sp)
                    }
                    NavaPill("$noteCount یادداشت", ui.accent)
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("جستجو در یادداشت‌ها...", color = ui.muted, fontSize = 13.sp) },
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
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                feedback(HapticFeedbackConstants.CLOCK_TICK)
                                category = cat
                            },
                            label = { Text(cat, fontSize = 12.sp) }
                        )
                    }
                }
            }

            item { NavaSectionTitle("همه یادداشت‌ها") }

            if (filtered.isEmpty()) {
                item {
                    NavaGlassCard {
                        NavaEmptyState(Icons.Filled.Note, "یادداشتی پیدا نشد", "جستجو را تغییر بده یا یادداشت جدیدی بساز")
                    }
                }
            } else {
                items(filtered, key = { it.id }) { note ->
                    NavaGlassCard(
                        modifier = Modifier.navaPress(onClickLabel = note.title) {
                            feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            editing = note
                            showEditor = true
                        },
                        padding = 14.dp
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Brush.linearGradient(listOf(ui.accent.copy(alpha = 0.26f), ui.glow.copy(alpha = 0.08f)))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (note.pinned) Icons.Filled.PushPin else Icons.Filled.Note,
                                    contentDescription = null,
                                    tint = ui.accent,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        note.title.ifBlank { "بدون عنوان" },
                                        color = ui.text,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = {
                                        feedback(HapticFeedbackConstants.LONG_PRESS)
                                        pendingDelete = note
                                    }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Filled.Delete, null, tint = ui.danger, modifier = Modifier.size(17.dp))
                                    }
                                }
                                if (note.content.isNotBlank()) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(note.content, color = ui.muted, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                Spacer(Modifier.height(9.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    NavaPill(note.category.ifBlank { "عمومی" }, ui.accent)
                                    if (note.mood.isNotBlank()) {
                                        Spacer(Modifier.width(6.dp))
                                        NavaPill(note.mood, ui.glow)
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Text(formatDate(note.updatedAt), color = ui.muted, fontSize = 10.sp)
                                }
                            }
                        }
                    }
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
            text = "یادداشت جدید",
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
        NoteEditorDialog(
            initial = editing,
            onDismiss = { showEditor = false },
            onSave = {
                feedback(HapticFeedbackConstants.CONFIRM)
                vm.saveNote(it)
                showEditor = false
                toast = if (editing == null) "یادداشت جدید ثبت شد ✨" else "یادداشت بهروز شد ✨"
            }
        )
    }
    pendingDelete?.let { note ->
        NavaConfirmDialog(
            title = "حذف یادداشت؟",
            message = "یادداشت «${note.title.ifBlank { "بدون عنوان" }}» پاک میشود. مطمئن هستید؟",
            onConfirm = {
                feedback(HapticFeedbackConstants.LONG_PRESS)
                vm.deleteNote(note)
                pendingDelete = null
                toast = "یادداشت حذف شد"
            },
            onDismiss = { pendingDelete = null }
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

    NavaEditorDialog(
        title = if (initial == null) "یادداشت جدید" else "ویرایش یادداشت",
        onDismiss = onDismiss,
        onSave = {
            val base = initial ?: NoteEntity(title = "", content = "")
            onSave(
                base.copy(
                    title = title.trim(),
                    content = content.trim(),
                    category = category.trim().ifBlank { "عمومی" },
                    tags = tags.trim(),
                    mood = mood.trim(),
                    pinned = pinned
                )
            )
        }
    ) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("متن یادداشت") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("دسته بندی") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = tags, onValueChange = { tags = it }, label = { Text("برچسب‌ها (با کاما)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = mood, onValueChange = { mood = it }, label = { Text("حال و احساس (اختیاری)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = pinned, onCheckedChange = { pinned = it })
            Text("سنجاق شود", fontSize = 13.sp)
        }
    }
}
