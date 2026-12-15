package com.nava.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nava.app.data.AccountEntity
import com.nava.app.data.TransactionEntity
import com.nava.app.ui.NavaViewModel
import com.nava.app.util.formatDate
import com.nava.app.util.tomans

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(vm: NavaViewModel) {
    val accounts by vm.accounts.collectAsState()
    val txs by vm.transactions.collectAsState()
    var showTxEditor by remember { mutableStateOf(false) }
    var showAccountEditor by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var editingAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var filterAccountId by remember { mutableStateOf<Long?>(null) }

    val filtered = txs.filter { filterAccountId == null || it.accountId == filterAccountId }
    val income = filtered.filter { it.type == "درآمد" }.sumOf { it.amount }
    val expense = filtered.filter { it.type == "هزینه" }.sumOf { it.amount }

    Scaffold(
        floatingActionButton = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.End) {
                SmallFloatingActionButton(onClick = { editingAccount = null; showAccountEditor = true }, containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                    Text("حساب")
                }
                FloatingActionButton(onClick = { editingTx = null; showTxEditor = true }) { Icon(Icons.Default.Add, contentDescription = "افزودن تراکنش") }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("مالی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))) {
                    Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MoneyCol("درآمد", tomans(income))
                        MoneyCol("هزینه", tomans(expense))
                        MoneyCol("تراز", tomans(income - expense))
                    }
                }
            }
            item {
                Spacer(Modifier.height(4.dp))
                Text("حساب‌ها", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(selected = filterAccountId == null, onClick = { filterAccountId = null }, label = { Text("همه") })
                }
                Spacer(Modifier.height(6.dp))
                FlowRowAccounts(accounts = accounts, selected = filterAccountId, onSelect = { filterAccountId = it }, onEdit = { editingAccount = it; showAccountEditor = true }, onDelete = { vm.deleteAccount(it) })
            }
            item { Text("تراکنش‌ها", fontWeight = FontWeight.SemiBold) }
            if (filtered.isEmpty()) {
                item { Text("تراکنشی ثبت نشده است.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
                items(filtered, key = { it.id }) { tx ->
                    val accName = accounts.find { it.id == tx.accountId }?.name ?: "حساب"
                    ElevatedCard(onClick = { editingTx = tx; showTxEditor = true }, shape = RoundedCornerShape(16.dp)) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${tx.type} - ${tx.category}", fontWeight = FontWeight.Medium)
                                Text("$accName • ${formatDate(tx.date)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (tx.note.isNotBlank()) Text(tx.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(tomans(tx.amount), color = if (tx.type == "درآمد") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                                IconButton(onClick = { vm.deleteTx(tx) }) { Icon(Icons.Default.Delete, contentDescription = "حذف") }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(60.dp)) }
        }
    }

    if (showTxEditor) {
        TransactionEditorDialog(
            initial = editingTx,
            accounts = accounts,
            onDismiss = { showTxEditor = false },
            onSave = { vm.saveTx(it); showTxEditor = false }
        )
    }
    if (showAccountEditor) {
        AccountEditorDialog(
            initial = editingAccount,
            onDismiss = { showAccountEditor = false },
            onSave = { vm.saveAccount(it); showAccountEditor = false }
        )
    }
}

@Composable
private fun FlowRowAccounts(
    accounts: List<AccountEntity>,
    selected: Long?,
    onSelect: (Long?) -> Unit,
    onEdit: (AccountEntity) -> Unit,
    onDelete: (AccountEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        accounts.forEach { acc ->
            ElevatedCard(shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(selected = selected == acc.id, onClick = { onSelect(if (selected == acc.id) null else acc.id) }, label = { Text("${acc.name} (${acc.type})") })
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { onEdit(acc) }) { Text("ویرایش") }
                    IconButton(onClick = { onDelete(acc) }) { Icon(Icons.Default.Delete, contentDescription = "حذف حساب") }
                }
            }
        }
    }
}

@Composable
private fun MoneyCol(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text(value, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "تراکنش جدید" else "ویرایش تراکنش") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("هزینه", "درآمد").forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(value = amountText, onValueChange = { amountText = it.filter { c -> c.isDigit() } }, label = { Text("مبلغ (تومان)") }, singleLine = true)
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("دسته‌بندی") }, singleLine = true)
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("توضیح") })
                if (accounts.isNotEmpty()) {
                    Text("حساب:", style = MaterialTheme.typography.bodySmall)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        accounts.forEach { a ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = accountId == a.id, onClick = { accountId = a.id })
                                Text(a.name)
                            }
                        }
                    }
                } else {
                    Text("ابتدا یک حساب بسازید.", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val amount = amountText.toLongOrNull() ?: 0L
                val base = initial ?: TransactionEntity(accountId = accountId, type = type, amount = amount, category = category)
                onSave(base.copy(accountId = accountId, type = type, amount = amount, category = category.trim().ifBlank { "عمومی" }, note = note.trim(), date = date.value))
            }, enabled = (amountText.toLongOrNull() ?: 0L) > 0 && accountId != 0L) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun AccountEditorDialog(initial: AccountEntity?, onDismiss: () -> Unit, onSave: (AccountEntity) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var type by remember { mutableStateOf(initial?.type ?: "نقد") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "حساب جدید" else "ویرایش حساب") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("نام حساب (مثلاً نقد، کارت بانکی)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("نقد", "کارت", "بانک").forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onSave((initial ?: AccountEntity(name = name, type = type)).copy(name = name.trim(), type = type)) }, enabled = name.isNotBlank()) { Text("ذخیره") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
