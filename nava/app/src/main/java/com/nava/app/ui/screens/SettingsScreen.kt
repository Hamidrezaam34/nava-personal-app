package com.nava.app.ui.screens

import android.net.Uri
import android.view.HapticFeedbackConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nava.app.ui.NavaConfirmDialog
import com.nava.app.ui.NavaDialogButton
import com.nava.app.ui.NavaGlassCard
import com.nava.app.ui.NavaSectionTitle
import com.nava.app.ui.NavaViewModel
import com.nava.app.ui.navaUi
import com.nava.app.ui.rememberNavaFeedback
import com.nava.app.ui.theme.AccentPalettes
import kotlinx.coroutines.launch
import androidx.compose.foundation.text.KeyboardOptions

@Composable
fun SettingsScreen(vm: NavaViewModel) {
    val ui = navaUi()
    val feedback = rememberNavaFeedback()
    val settings by vm.settings.collectAsState()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScopeCompat()
    var name by remember(settings.userName) { mutableStateOf(settings.userName) }
    var pinEnabled by remember(settings.pinEnabled) { mutableStateOf(settings.pinEnabled) }
    var pin by remember(settings.pinCode) { mutableStateOf(settings.pinCode) }
    var message by remember { mutableStateOf<String?>(null) }
    var pendingImport by remember { mutableStateOf<Uri?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val json = vm.exportBackup()
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                message = "پشتیبان گیری با موفقیت انجام شد."
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) pendingImport = uri
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("تنظیمات", color = ui.text, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("نوا را مطابق سلیقه خودت بساز", color = ui.muted, fontSize = 12.sp)
            }
        }

        item {
            NavaGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ui.accent, ui.glow))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            (name.trim().ifBlank { "ن" }).first().toString(),
                            color = ui.onAccent,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(name.ifBlank { "کاربر عزیز" }, color = ui.text, fontWeight = FontWeight.Bold)
                        Text("فضای شخصی نوا", color = ui.muted, fontSize = 11.sp)
                    }
                    Icon(Icons.Filled.Person, null, tint = ui.accent, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام شما") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                NavaDialogButton("ذخیره نام", onClick = {
                    vm.setUserName(name.trim())
                    message = "نام ذخیره شد."
                })
            }
        }

        item {
            NavaGlassCard {
                SectionIconRow("ظاهر و تم", Icons.Filled.Palette, ui.accent)
                Spacer(Modifier.height(14.dp))
                Text("حالت نمایش", color = ui.muted, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeChoice("روشن", !settings.darkMode) { vm.setDarkMode(false) }
                    ThemeChoice("تیره", settings.darkMode) { vm.setDarkMode(true) }
                }
                Spacer(Modifier.height(16.dp))
                Text("رنگ دلخواه", color = ui.muted, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AccentPalettes.forEach { p ->
                        val selected = settings.accentKey == p.key
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable(onClickLabel = p.name) { vm.setAccent(p.key) }
                        ) {
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) ui.text else androidx.compose.ui.graphics.Color.Transparent)
                                    .padding(if (selected) 3.dp else 0.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(p.accent, p.glow)))
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(p.name, color = if (selected) ui.accent else ui.muted, fontSize = 9.sp)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("صدای لمس", color = ui.muted, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("کلیک نرم", color = ui.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("صدای سبک هنگام لمس دکمهها", color = ui.muted, fontSize = 11.sp)
                    }
                    Switch(
                        checked = settings.soundEnabled,
                        onCheckedChange = {
                            vm.setSound(it)
                            feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        }
                    )
                }
            }
        }

        item {
            NavaGlassCard {
                SectionIconRow("امنیت", Icons.Filled.Lock, ui.accent)
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("قفل ورود با رمز", color = ui.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("رمز ۴ رقمی هنگام ورود", color = ui.muted, fontSize = 11.sp)
                    }
                    Switch(
                        checked = pinEnabled,
                        onCheckedChange = {
                            pinEnabled = it
                            if (!it) {
                                vm.setPin(false, "")
                                message = "قفل غیرفعال شد."
                            }
                        }
                    )
                }
                if (pinEnabled) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pin = it },
                        label = { Text("رمز ۴ رقمی") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NavaDialogButton("ذخیره رمز", onClick = {
                            if (pin.length == 4) {
                                vm.setPin(true, pin)
                                message = "رمز فعال شد."
                            } else {
                                message = "رمز باید ۴ رقم باشد."
                            }
                        })
                        NavaDialogButton("قفل برنامه", onClick = { vm.lock() }, primary = false)
                    }
                }
            }
        }

        item {
            NavaGlassCard {
                SectionIconRow("پشتیبان گیری", Icons.Filled.Backup, ui.accent)
                Spacer(Modifier.height(10.dp))
                Text(
                    "اطلاعات روی گوشی ذخیره میشود. یک پشتیبان بگیر تا خیالت راحت باشد.",
                    color = ui.muted,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NavaDialogButton("خروجی JSON", onClick = { exportLauncher.launch("nava-backup.json") })
                    NavaDialogButton("بازیابی", onClick = {
                        importLauncher.launch(arrayOf("application/json", "text/*"))
                    }, primary = false)
                }
            }
        }

        if (message != null) {
            item {
                NavaGlassCard(tint = ui.accent.copy(alpha = 0.10f), padding = 14.dp) {
                    Text(message!!, color = ui.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    pendingImport?.let { uri ->
        NavaConfirmDialog(
            title = "بازیابی اطلاعات؟",
            message = "دادههای فعلی با فایل پشتیبان جایگزین میشوند. مطمئن هستید؟",
            confirmLabel = "بازیابی",
            onConfirm = {
                feedback(HapticFeedbackConstants.LONG_PRESS)
                scope.launch {
                    val json = ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.readText() ?: ""
                    vm.importBackup(json) { ok -> message = if (ok) "اطلاعات بازیابی شد." else "فایل پشتیبان نامعتبر است." }
                }
                pendingImport = null
            },
            onDismiss = { pendingImport = null }
        )
    }
}

@Composable
private fun rememberCoroutineScopeCompat() = androidx.compose.runtime.rememberCoroutineScope()

@Composable
private fun SectionIconRow(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: androidx.compose.ui.graphics.Color) {
    val ui = navaUi()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(9.dp))
        Text(title, color = ui.text, fontWeight = FontWeight.Bold, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ThemeChoice(label: String, selected: Boolean, onClick: () -> Unit) {
    val ui = navaUi()
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .then(
                if (selected) Modifier.background(Brush.linearGradient(listOf(ui.accent, ui.glow)))
                else Modifier.background(ui.surface.copy(alpha = 0.6f)).border(1.dp, ui.line, shape)
            )
            .clickable(onClickLabel = label, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, color = if (selected) ui.onAccent else ui.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
