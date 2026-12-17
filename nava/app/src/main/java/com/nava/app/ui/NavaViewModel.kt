package com.nava.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nava.app.data.*
import com.nava.app.util.ReminderScheduler
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

data class DashboardState(
    val todayTasks: List<TaskEntity> = emptyList(),
    val recentNotes: List<NoteEntity> = emptyList(),
    val monthIncome: Long = 0,
    val monthExpense: Long = 0,
    val monthBalance: Long = 0
)

class NavaViewModel(private val container: AppContainer) : ViewModel() {
    private val repo = container.repository
    private val appContext = container.appContext

    val settings: StateFlow<NavaSettings> = repo.settings.settings.stateIn(
        viewModelScope, SharingStarted.Eagerly, NavaSettings()
    )
    val notes: StateFlow<List<NoteEntity>> = repo.notes.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val tasks: StateFlow<List<TaskEntity>> = repo.tasks.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val accounts: StateFlow<List<AccountEntity>> = repo.accounts.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val transactions: StateFlow<List<TransactionEntity>> = repo.transactions.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _unlocked = MutableStateFlow(false)
    val unlocked: StateFlow<Boolean> = _unlocked.asStateFlow()

    val dashboard: StateFlow<DashboardState> = combine(tasks, notes, transactions) { t, n, tx ->
        val now = Calendar.getInstance()
        val start = (now.clone() as Calendar).apply { set(Calendar.HOUR_OF_DAY,0); set(Calendar.MINUTE,0); set(Calendar.SECOND,0); set(Calendar.MILLISECOND,0) }.timeInMillis
        val end = start + 24L*60*60*1000L
        val monthStart = (now.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH,1); set(Calendar.HOUR_OF_DAY,0); set(Calendar.MINUTE,0); set(Calendar.SECOND,0); set(Calendar.MILLISECOND,0) }.timeInMillis
        val monthTx = tx.filter { it.date >= monthStart }
        val income = monthTx.filter { it.type == "درآمد" }.sumOf { it.amount }
        val expense = monthTx.filter { it.type == "هزینه" }.sumOf { it.amount }
        DashboardState(
            todayTasks = t.filter { !it.isDone && it.dueAt != null && it.dueAt!! in start until end }.take(5),
            recentNotes = n.take(5),
            monthIncome = income,
            monthExpense = expense,
            monthBalance = income - expense
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DashboardState())

    init {
        viewModelScope.launch {
            repo.ensureDefaults()
            // if no pin, unlock
            settings.collect { s ->
                if (!s.pinEnabled) _unlocked.value = true
            }
        }
    }

    fun tryUnlock(pin: String): Boolean {
        val ok = pin == settings.value.pinCode && settings.value.pinEnabled
        if (ok) _unlocked.value = true
        return ok
    }
    fun lock() { if (settings.value.pinEnabled) _unlocked.value = false }

    fun setDarkMode(v: Boolean) = viewModelScope.launch { repo.settings.setDarkMode(v) }
    fun setAccent(key: String) = viewModelScope.launch { repo.settings.setAccent(key) }
    fun setUserName(name: String) = viewModelScope.launch { repo.settings.setUserName(name) }
    fun setSound(enabled: Boolean) = viewModelScope.launch { repo.settings.setSound(enabled) }
    fun setPin(enabled: Boolean, pin: String) = viewModelScope.launch {
        repo.settings.setPin(enabled, pin)
        if (!enabled) _unlocked.value = true
    }

    fun saveNote(note: NoteEntity) = viewModelScope.launch { repo.upsertNote(note.copy(updatedAt = System.currentTimeMillis())) }
    fun deleteNote(note: NoteEntity) = viewModelScope.launch { repo.deleteNote(note) }

    fun saveTask(task: TaskEntity) = viewModelScope.launch {
        val id = repo.upsertTask(task)
        val finalId = if (task.id == 0L) id else task.id
        val due = task.dueAt
        if (due != null && !task.isDone) {
            ReminderScheduler.schedule(appContext, finalId, task.title, due)
        } else {
            ReminderScheduler.cancel(appContext, finalId)
        }
    }
    fun toggleTaskDone(task: TaskEntity) = viewModelScope.launch {
        val updated = task.copy(isDone = !task.isDone)
        repo.upsertTask(updated)
        if (updated.isDone) ReminderScheduler.cancel(appContext, updated.id)
        else updated.dueAt?.let { ReminderScheduler.schedule(appContext, updated.id, updated.title, it) }
    }
    fun deleteTask(task: TaskEntity) = viewModelScope.launch {
        ReminderScheduler.cancel(appContext, task.id)
        repo.deleteTask(task)
    }

    fun saveAccount(a: AccountEntity) = viewModelScope.launch { repo.upsertAccount(a) }
    fun deleteAccount(a: AccountEntity) = viewModelScope.launch { repo.deleteAccount(a) }

    fun saveTx(tx: TransactionEntity) = viewModelScope.launch { repo.upsertTx(tx) }
    fun deleteTx(tx: TransactionEntity) = viewModelScope.launch { repo.deleteTx(tx) }

    suspend fun exportBackup(): String {
        return repo.exportSnapshot(notes.value, tasks.value, accounts.value, transactions.value)
    }
    fun importBackup(json: String, onResult: (Boolean) -> Unit) = viewModelScope.launch {
        try { repo.importJson(json); onResult(true) } catch (e: Exception) { onResult(false) }
    }
}

class NavaViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NavaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NavaViewModel(container) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
