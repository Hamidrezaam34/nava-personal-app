package com.nava.app.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CornerRadius
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nava.app.data.AccountEntity
import com.nava.app.data.TransactionEntity
import com.nava.app.ui.NavaConfirmDialog
import com.nava.app.ui.NavaEditorDialog
import com.nava.app.ui.NavaEmptyState
import com.nava.app.ui.NavaFab
import com.nava.app.ui.NavaGlassCard
import com.nava.app.ui.NavaSectionTitle
import com.nava.app.ui.NavaViewModel
import com.nava.app.ui.animatedCount
import com.nava.app.ui.animatedCountInt
import com.nava.app.ui.navaPress
import com.nava.app.ui.navaUi
import com.nava.app.ui.rememberNavaFeedback
import com.nava.app.util.formatDate
import com.nava.app.util.tomans
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun FinanceScreen(vm: NavaViewModel, startAdd: Boolean = false) {
    val ui = navaUi()
    val feedback = rememberNavaFeedback()
    val accounts by vm.accounts.collectAsState()
    val txs by vm.transactions.collectAsState()
    var showTxEditor by remember { mutableStateOf(startAdd) }
    var showAccountEditor by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var editingAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var filterAccountId by remember { mutableStateOf<Long?>(null) }
    var pendingDeleteTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var pendingDeleteAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(startAdd) {
        if (startAdd) {
            editingTx = null
            showTxEditor = true
        }
    }

    val accountNames = remember(accounts) { accounts.associateBy({ it.id }) { it.name } }
    val accountCount = animatedCountInt(accounts.size)
    val filtered = remember(txs, filterAccountId) {
        txs.filter { filterAccountId == null || it.accountId == filterAccountId }
            .sortedByDescending { it.date }
    }
    val summary = remember(filtered) {
        val inc = filtered.filter { it.type == "درآمد" }.sumOf { it.amount }
        val exp = filtered.filter { it.type == "هزینه" }.sumOf { it.amount }
        Triple(inc, exp, inc - exp)
    }
    val weekData = remember(txs) { lastSevenDays(txs) }
    val weekMax = remember(weekData) { weekData.maxOf { it.second }.coerceAtLeast(1L) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("مالی من", color = ui.text, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("همه حساب‌ها زیر یک سقف", color = ui.muted, fontSize = 12.sp)
                    }
                    NavaSectionPill("$accountCount حساب", ui.accent)
                }
            }

            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(30.dp))
                        .background(Brush.linearGradient(listOf(ui.deep, ui.accent)))
                        .padding(22.dp)
                ) {
                    Box(
                        Modifier
                            .offset(x = 160.dp, y = (-70).dp)
                            .size(170.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                    )
                    Column {
                        Text("تراز دوره", color = ui.onAccent.copy(alpha = 0.78f), fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        AnimatedAmount(summary.third, ui.onAccent, 25.sp, FontWeight.Bold)
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Icon(Icons.Filled.TrendingUp, null, tint = ui.onAccent, modifier = Modifier.size(14.dp))
                                    Text("درآمد", color = ui.onAccent, fontSize = 10.sp)
                                    AnimatedAmount(summary.first, ui.onAccent, 10.sp, FontWeight.SemiBold)
                                }
                            }
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Icon(Icons.Filled.TrendingDown, null, tint = ui.onAccent, modifier = Modifier.size(14.dp))
                                    Text("هزینه", color = ui.onAccent, fontSize = 10.sp)
                                    AnimatedAmount(summary.second, ui.onAccent, 10.sp, FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                NavaGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ui.accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.TrendingDown, null, tint = ui.accent, modifier = Modifier.size(19.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("هزینه‌های ۷ روز اخیر", color = ui.text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("نمای کوتاه از روند خرج تو", color = ui.muted, fontSize = 10.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Canvas(Modifier.fillMaxWidth().height(88.dp)) {
                        val barWidth = 14.dp.toPx()
                        val side = 8.dp.toPx()
                        val step = ((size.width - side * 2) - barWidth * 7) / 6f
                        val baseline = size.height - 16.dp.toPx()
                        val maxBarHeight = baseline - 6.dp.toPx()
                        drawLine(
                            color = ui.line.copy(alpha = 0.55f),
                            start = Offset(0f, baseline + 1.dp.toPx()),
                            end = Offset(size.width, baseline + 1.dp.toPx()),
                            strokeWidth = 1.dp.toPx()
                        )
                        weekData.forEachIndexed { index, entry ->
                            val amount = entry.second
                            val barHeight = if (amount <= 0L) {
                                4.dp.toPx()
                            } else {
                                (amount.toFloat() / weekMax.toFloat() * maxBarHeight).coerceAtLeast(5.dp.toPx())
                            }
                            drawRoundRect(
                                brush = Brush.linearGradient(listOf(ui.accent, ui.glow)),
                                topLeft = Offset(side + index * (barWidth + step), baseline - barHeight),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(7.dp.toPx())
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        weekData.forEach { entry ->
                            Text(entry.first, color = ui.muted, fontSize = 10.sp)
                        }
                    }
                }
            }

            item { NavaSectionTitle("حساب‌ها") }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = filterAccountId == null,
                        onClick = {
                            feedback(HapticFeedbackConstants.CLOCK_TICK)
                            filterAccountId = null
                        },
                        label = { Text("همه حساب‌ها", fontSize = 12.sp) }
                    )
                    accounts.forEach { acc ->
                        FilterChip(
                            selected = filterAccountId == acc.id,
                            onClick = {
                                feedback(HapticFeedbackConstants.CLOCK_TICK)
                                filterAccountId = if (filterAccountId == acc.id) null else acc.id
                            },
                            label = { Text(acc.name, fontSize = 12.sp) }
                        )
                    }
                }
            }
            items(accounts, key = { "a${it.id}" }) { acc ->
                NavaGlassCard(
                    padding = 12.dp,
                    modifier = Modifier.navaPress(onClickLabel = acc.name) {
                        feedback(HapticFeedbackConstants.CLOCK_TICK)
                        filterAccountId = if (filterAccountId == acc.id) null else acc.id
                    }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(if (filterAccountId == acc.id) ui.accent else ui.soft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.AccountBalanceWallet,
                                null,
                                tint = if (filterAccountId == acc.id) ui.onAccent else ui.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(acc.name, color = ui.text, fontWeight = FontWeight.SemiBold)
                            Text(acc.type, color = ui.muted, fontSize = 11.sp)
                        }
                        IconButton(onClick = {
                            feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            editingAccount = acc
                            showAccountEditor = true
                        }, modifier = Modifier.size(32.dp)) {
                            Text("ویرایش", color = ui.accent, fontSize = 11.sp)
                        }
                        IconButton(onClick = {
                            feedback(HapticFeedbackConstants.LONG_PRESS)
                            pendingDeleteAccount = acc
                        }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Delete, null, tint = ui.danger, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(2.dp)) }
            item { NavaSectionTitle("تراکنش‌ها") }
            if (filtered.isEmpty()) {
                item {
                    NavaGlassCard {
                        NavaEmptyState(Icons.Filled.AccountBalanceWallet, "تراکنشی ثبت نشده", "اولین درآمد یا هزینه را وارد کن")
                    }
                }
            } else {
                items(filtered, key = { it.id }) { tx ->
                    val accName = accountNames[tx.accountId] ?: "حساب"
                    val isIncome = tx.type == "درآمد"
                    val amountColor = if (isIncome) ui.success else ui.danger
                    NavaGlassCard(
                        padding = 13.dp,
                        modifier = Modifier.navaPress(onClickLabel = tx.category) {
                            feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            editingTx = tx
                            showTxEditor = true
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(amountColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (isIncome) Icons.Filled.TrendingUp else Icons.Filled.TrendingDown,
                                    null,
                                    tint = amountColor,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(tx.category.ifBlank { "عمومی" }, color = ui.text, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("$accName • ${formatDate(tx.date)}", color = ui.muted, fontSize = 11.sp)
                                if (tx.note.isNotBlank()) {
                                    Text(tx.note, color = ui.muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(tomans(tx.amount), color = amountColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                IconButton(onClick = {
                                    feedback(HapticFeedbackConstants.LONG_PRESS)
                                    pendingDeleteTx = tx
                                }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Filled.Delete, null, tint = ui.danger, modifier = Modifier.size(15.dp))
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
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 102.dp)
        ) {
            NavaGlassCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, null, tint = ui.success, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(toast ?: "", color = ui.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(ui.surface2.copy(alpha = 0.96f))
                    .navaPress(onClickLabel = "حساب جدید") {
                        feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        editingAccount = null
                        showAccountEditor = true
                    }
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.AccountBalanceWallet, null, tint = ui.accent, modifier = Modifier.size(17.dp))
                    Text("حساب جدید", color = ui.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            NavaFab(
                text = "تراکنش",
                icon = Icons.Filled.Add,
                onClick = {
                    feedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    editingTx = null
                    showTxEditor = true
                }
            )
        }
    }

    if (showTxEditor) {
        TransactionEditorDialog(
            initial = editingTx,
            accounts = accounts,
            onDismiss = { showTxEditor = false },
            onSave = {
                feedback(HapticFeedbackConstants.CONFIRM)
                vm.saveTx(it)
                showTxEditor = false
                toast = if (editingTx == null) "تراکنش ثبت شد ✨" else "تراکنش بهروز شد ✨"
            }
        )
    }
    if (showAccountEditor) {
        AccountEditorDialog(
            initial = editingAccount,
            onDismiss = { showAccountEditor = false },
            onSave = {
                feedback(HapticFeedbackConstants.CONFIRM)
                vm.saveAccount(it)
                showAccountEditor = false
                toast = if (editingAccount == null) "حساب جدید ساخته شد ✨" else "حساب بهروز شد ✨"
            }
        )
    }
    pendingDeleteTx?.let { tx ->
        NavaConfirmDialog(
            title = "حذف تراکنش؟",
            message = "تراکنش «${tx.category.ifBlank { "عمومی" }}» پاک میشود. مطمئن هستید؟",
            onConfirm = {
                feedback(HapticFeedbackConstants.LONG_PRESS)
                vm.deleteTx(tx)
                pendingDeleteTx = null
                toast = "تراکنش حذف شد"
            },
            onDismiss = { pendingDeleteTx = null }
        )
    }
    pendingDeleteAccount?.let { acc ->
        NavaConfirmDialog(
            title = "حذف حساب؟",
            message = "حساب «${acc.name}» و تراکنشهای مرتبط پاک میشوند. مطمئن هستید؟",
            onConfirm = {
                feedback(HapticFeedbackConstants.LONG_PRESS)
                vm.deleteAccount(acc)
                pendingDeleteAccount = null
                toast = "حساب حذف شد"
            },
            onDismiss = { pendingDeleteAccount = null }
        )
    }
}

@Composable
private fun AnimatedAmount(
    value: Long,
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight? = null
) {
    val shown = animatedCount(value)
    Text(
        tomans(shown),
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun NavaSectionPill(text: String, color: Color) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun lastSevenDays(txs: List<TransactionEntity>): List<Pair<String, Long>> {
    val cal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val todayStart = cal.timeInMillis
    val dayMs = 24L * 60 * 60 * 1000
    val formatter = SimpleDateFormat("EEEEE", Locale("fa", "IR"))
    return (6 downTo 0).map { back ->
        val start = todayStart - back * dayMs
        val end = start + dayMs
        val label = formatter.format(Date(start))
        val total = txs.filter { it.type == "هزینه" && it.date in start until end }.sumOf { it.amount }
        label to total
    }
}

@Composable
private fun TransactionEditorDialog(
    initial: TransactionEntity?,
    accounts: List<AccountEntity>,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit
) {
    var type by remember { mutableStateOf(initial?.type ?: "هزینه") }
    var amountText by remember { mutableStateOf(initial?.amount?.toString() ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "عمومی") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var accountId by remember { mutableStateOf(initial?.accountId ?: accounts.firstOrNull()?.id ?: 0L) }
    val date = remember { mutableStateOf(initial?.date ?: System.currentTimeMillis()) }
    val amount = amountText.toLongOrNull() ?: 0L

    NavaEditorDialog(
        title = if (initial == null) "تراکنش جدید" else "ویرایش تراکنش",
        onDismiss = onDismiss,
        saveEnabled = amount > 0 && accountId != 0L,
        onSave = {
            val base = initial ?: TransactionEntity(accountId = accountId, type = type, amount = amount, category = category)
            onSave(
                base.copy(
                    accountId = accountId,
                    type = type,
                    amount = amount,
                    category = category.trim().ifBlank { "عمومی" },
                    note = note.trim(),
                    date = date.value
                )
            )
        }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("هزینه", "درآمد").forEach { t ->
                FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t, fontSize = 12.sp) })
            }
        }
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { c -> c.isDigit() } },
            label = { Text("مبلغ (تومان)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("دسته بندی") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("توضیح") }, modifier = Modifier.fillMaxWidth())
        if (accounts.isNotEmpty()) {
            Text("انتخاب حساب:", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                accounts.forEach { a ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = accountId == a.id, onClick = { accountId = a.id })
                        Text(a.name, fontSize = 12.sp)
                    }
                }
            }
        } else {
            Text("ابتدا یک حساب بسازید.", color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }
    }
}

@Composable
private fun AccountEditorDialog(initial: AccountEntity?, onDismiss: () -> Unit, onSave: (AccountEntity) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var type by remember { mutableStateOf(initial?.type ?: "نقد") }

    NavaEditorDialog(
        title = if (initial == null) "حساب جدید" else "ویرایش حساب",
        onDismiss = onDismiss,
        saveEnabled = name.isNotBlank(),
        onSave = {
            onSave((initial ?: AccountEntity(name = name, type = type)).copy(name = name.trim(), type = type))
        }
    ) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("نام حساب") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("نقد", "کارت", "بانک").forEach { t ->
                FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t, fontSize = 12.sp) })
            }
        }
    }
}
