package com.nava.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nava.app.data.AccountEntity
import com.nava.app.data.TransactionEntity
import com.nava.app.ui.NavaConfirmDialog
import com.nava.app.ui.NavaEditorDialog
import com.nava.app.ui.NavaEmptyState
import com.nava.app.ui.NavaFab
import com.nava.app.ui.NavaGlassCard
import com.nava.app.ui.NavaPill
import com.nava.app.ui.NavaSectionTitle
import com.nava.app.ui.NavaViewModel
import com.nava.app.ui.navaUi
import com.nava.app.util.formatDate
import com.nava.app.util.tomans

@Composable
fun FinanceScreen(vm: NavaViewModel) {
    val ui = navaUi()
    val accounts by vm.accounts.collectAsState()
    val txs by vm.transactions.collectAsState()
    var showTxEditor by remember { mutableStateOf(false) }
    var showAccountEditor by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var editingAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var filterAccountId by remember { mutableStateOf<Long?>(null) }
    var pendingDeleteTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var pendingDeleteAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }

    val filtered = txs.filter { filterAccountId == null || it.accountId == filterAccountId }
        .sortedByDescending { it.date }
    val income = filtered.filter { it.type == "درآمد" }.sumOf { it.amount }
    val expense = filtered.filter { it.type == "هزینه" }.sumOf { it.amount }
    val balance = income - expense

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
                    NavaPill("${accounts.size} حساب", ui.accent)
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
                        Text(tomans(balance), color = ui.onAccent, fontSize = 25.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                    Text("درآمد ${tomans(income)}", color = ui.onAccent, fontSize = 10.sp)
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
                                    Text("هزینه ${tomans(expense)}", color = ui.onAccent, fontSize = 10.sp)
                                }
                            }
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
                        onClick = { filterAccountId = null },
                        label = { Text("همه حساب‌ها", fontSize = 12.sp) }
                    )
                    accounts.forEach { acc ->
                        FilterChip(
                            selected = filterAccountId == acc.id,
                            onClick = { filterAccountId = if (filterAccountId == acc.id) null else acc.id },
                            label = { Text(acc.name, fontSize = 12.sp) }
                        )
                    }
                }
            }
            items(accounts, key = { "a${it.id}" }) { acc ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(300)) + slideInVertically(initialOffsetY = { it / 12 }, animationSpec = tween(300))
                ) {
                NavaGlassCard(
                    padding = 12.dp,
                    modifier = Modifier.clickable(onClickLabel = acc.name) {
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
                        IconButton(onClick = { editingAccount = acc; showAccountEditor = true }, modifier = Modifier.size(32.dp)) {
                            Text("ویرایش", color = ui.accent, fontSize = 11.sp)
                        }
                        IconButton(onClick = { pendingDeleteAccount = acc }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Delete, null, tint = ui.danger, modifier = Modifier.size(17.dp))
                        }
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
                    val accName = accounts.find { it.id == tx.accountId }?.name ?: "حساب"
                    val isIncome = tx.type == "درآمد"
                    val amountColor = if (isIncome) ui.success else ui.danger
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(300)) + slideInVertically(initialOffsetY = { it / 12 }, animationSpec = tween(300))
                    ) {
                    NavaGlassCard(
                        padding = 13.dp,
                        modifier = Modifier.clickable(onClickLabel = tx.category) {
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
                                IconButton(onClick = { pendingDeleteTx = tx }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Filled.Delete, null, tint = ui.danger, modifier = Modifier.size(15.dp))
                                }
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
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ui.surface2,
                shadowElevation = 10.dp,
                modifier = Modifier.clickable(onClickLabel = "حساب جدید") {
                    editingAccount = null
                    showAccountEditor = true
                }
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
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
                onClick = { editingTx = null; showTxEditor = true }
            )
        }
    }

    if (showTxEditor) {
        TransactionEditorDialog(
            initial = editingTx,
            accounts = accounts,
            onDismiss = { showTxEditor = false },
            onSave = {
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
            onConfirm = { vm.deleteTx(tx); toast = "تراکنش حذف شد" },
            onDismiss = { pendingDeleteTx = null }
        )
    }
    pendingDeleteAccount?.let { acc ->
        NavaConfirmDialog(
            title = "حذف حساب؟",
            message = "حساب «${acc.name}» و تراکنشهای مرتبط پاک میشوند. مطمئن هستید؟",
            onConfirm = { vm.deleteAccount(acc); toast = "حساب حذف شد" },
            onDismiss = { pendingDeleteAccount = null }
        )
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
