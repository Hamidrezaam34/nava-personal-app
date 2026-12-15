package com.nava.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nava.app.ui.NavaViewModel
import com.nava.app.ui.theme.AccentPalettes
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(vm: NavaViewModel) {
    val settings by vm.settings.collectAsState()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember(settings.userName) { mutableStateOf(settings.userName) }
    var pinEnabled by remember(settings.pinEnabled) { mutableStateOf(settings.pinEnabled) }
    var pin by remember(settings.pinCode) { mutableStateOf(settings.pinCode) }
    var message by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val json = vm.exportBackup()
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                message = "پشتیبان‌گیری با موفقیت انجام شد."
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val json = ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.readText() ?: ""
                vm.importBackup(json) { ok -> message = if (ok) "بازیابی اطلاعات انجام شد." else "فایل پشتیبان نامعتبر است." }
            }
        }
    }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("تنظیمات و شخصی‌سازی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("نوا را مطابق سلیقه خودت تنظیم کن", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("نمایه", fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("نام شما") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { vm.setUserName(name.trim()); message = "نام ذخیره شد." }) { Text("ذخیره نام") }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ظاهر", fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("حالت تیره", modifier = Modifier.weight(1f))
                        Switch(checked = settings.darkMode, onCheckedChange = { vm.setDarkMode(it) })
                    }
                    Text("رنگ تم", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        AccentPalettes.forEach { p ->
                            val selected = settings.accentKey == p.key
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { vm.setAccent(p.key) }) {
                                Box(
                                    Modifier.size(40.dp).clip(CircleShape).background(p.accent)
                                        .then(if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(p.name, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("امنیت", fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("قفل ورود با رمز (PIN)", modifier = Modifier.weight(1f))
                        Switch(checked = pinEnabled, onCheckedChange = { pinEnabled = it; if (!it) { vm.setPin(false, ""); message = "قفل غیرفعال شد." } })
                    }
                    if (pinEnabled) {
                        OutlinedTextField(value = pin, onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pin = it }, label = { Text("رمز ۴ رقمی") }, singleLine = true)
                        Button(onClick = {
                            if (pin.length == 4) { vm.setPin(true, pin); message = "رمز فعال شد." } else message = "رمز باید ۴ رقم باشد."
                        }) { Text("ذخیره رمز") }
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("پشتیبان‌گیری", fontWeight = FontWeight.SemiBold)
                    Text("اطلاعات شما به صورت محلی روی گوشی ذخیره می‌شود. برای امنیت بیشتر فایل پشتیبان بگیرید.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { exportLauncher.launch("nava-backup.json") }) { Text("خروجی گرفتن") }
                        OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) }) { Text("بازیابی") }
                    }
                }
            }
        }

        if (message != null) {
            item { Text(message!!, color = MaterialTheme.colorScheme.primary) }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}
