package com.nava.app.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class NavaRepository(
    private val db: NavaDatabase,
    val settings: SettingsStore
) {
    val notes: Flow<List<NoteEntity>> = db.noteDao().observeAll()
    val tasks: Flow<List<TaskEntity>> = db.taskDao().observeAll()
    val accounts: Flow<List<AccountEntity>> = db.accountDao().observeAll()
    val transactions: Flow<List<TransactionEntity>> = db.transactionDao().observeAll()

    suspend fun ensureDefaults() {
        if (db.accountDao().count() == 0) {
            db.accountDao().insertAll(
                listOf(
                    AccountEntity(name = "نقدی", type = "نقد"),
                    AccountEntity(name = "کارت اصلی", type = "کارت")
                )
            )
        }
    }

    suspend fun upsertNote(n: NoteEntity) = db.noteDao().upsert(n)
    suspend fun deleteNote(n: NoteEntity) = db.noteDao().delete(n)
    suspend fun getNote(id: Long) = db.noteDao().getById(id)

    suspend fun upsertTask(t: TaskEntity) = db.taskDao().upsert(t)
    suspend fun deleteTask(t: TaskEntity) = db.taskDao().delete(t)
    suspend fun getTask(id: Long) = db.taskDao().getById(id)

    suspend fun upsertAccount(a: AccountEntity) = db.accountDao().upsert(a)
    suspend fun deleteAccount(a: AccountEntity) = db.accountDao().delete(a)

    suspend fun upsertTx(t: TransactionEntity) = db.transactionDao().upsert(t)
    suspend fun deleteTx(t: TransactionEntity) = db.transactionDao().delete(t)
    suspend fun getTx(id: Long) = db.transactionDao().getById(id)

    suspend fun exportJson(): String {
        val notes = db.noteDao().let { dao ->
            // snapshot via collect-once pattern avoided; simple query through DAO not available, so use direct DB query workaround
            // We'll export from in-memory by using a lightweight trick: read via SQL not exposed.
            // Instead, we keep export simple by calling observeAll isn't suspend; so we'll use raw JSON built from provided lists by caller.
            emptyList<NoteEntity>()
        }
        // This method is replaced by exportJsonSnapshot below.
        return "{}"
    }

    suspend fun exportSnapshot(
        notes: List<NoteEntity>,
        tasks: List<TaskEntity>,
        accounts: List<AccountEntity>,
        txs: List<TransactionEntity>
    ): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("notes", JSONArray().apply {
            notes.forEach { n ->
                put(JSONObject().apply {
                    put("id", n.id); put("title", n.title); put("content", n.content)
                    put("category", n.category); put("tags", n.tags); put("mood", n.mood)
                    put("pinned", n.pinned); put("createdAt", n.createdAt); put("updatedAt", n.updatedAt)
                })
            }
        })
        root.put("tasks", JSONArray().apply {
            tasks.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id); put("title", t.title); put("description", t.description)
                    put("dueAt", t.dueAt ?: JSONObject.NULL); put("priority", t.priority)
                    put("category", t.category); put("isDone", t.isDone); put("createdAt", t.createdAt)
                })
            }
        })
        root.put("accounts", JSONArray().apply {
            accounts.forEach { a ->
                put(JSONObject().apply { put("id", a.id); put("name", a.name); put("type", a.type) })
            }
        })
        root.put("transactions", JSONArray().apply {
            txs.forEach { x ->
                put(JSONObject().apply {
                    put("id", x.id); put("accountId", x.accountId); put("type", x.type)
                    put("amount", x.amount); put("category", x.category); put("note", x.note)
                    put("date", x.date); put("createdAt", x.createdAt)
                })
            }
        })
        return root.toString(2)
    }

    suspend fun importJson(json: String) {
        val root = JSONObject(json)
        val notesArr = root.optJSONArray("notes") ?: JSONArray()
        val tasksArr = root.optJSONArray("tasks") ?: JSONArray()
        val accArr = root.optJSONArray("accounts") ?: JSONArray()
        val txArr = root.optJSONArray("transactions") ?: JSONArray()

        val notes = mutableListOf<NoteEntity>()
        for (i in 0 until notesArr.length()) {
            val o = notesArr.getJSONObject(i)
            notes.add(
                NoteEntity(
                    id = o.optLong("id"),
                    title = o.optString("title"),
                    content = o.optString("content"),
                    category = o.optString("category", "عمومی"),
                    tags = o.optString("tags"),
                    mood = o.optString("mood"),
                    pinned = o.optBoolean("pinned"),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                )
            )
        }
        val tasks = mutableListOf<TaskEntity>()
        for (i in 0 until tasksArr.length()) {
            val o = tasksArr.getJSONObject(i)
            val due = if (o.isNull("dueAt")) null else o.optLong("dueAt")
            tasks.add(
                TaskEntity(
                    id = o.optLong("id"),
                    title = o.optString("title"),
                    description = o.optString("description"),
                    dueAt = due,
                    priority = o.optString("priority", "متوسط"),
                    category = o.optString("category", "شخصی"),
                    isDone = o.optBoolean("isDone"),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }
        val accounts = mutableListOf<AccountEntity>()
        for (i in 0 until accArr.length()) {
            val o = accArr.getJSONObject(i)
            accounts.add(AccountEntity(o.optLong("id"), o.optString("name"), o.optString("type", "نقد")))
        }
        val txs = mutableListOf<TransactionEntity>()
        for (i in 0 until txArr.length()) {
            val o = txArr.getJSONObject(i)
            txs.add(
                TransactionEntity(
                    id = o.optLong("id"),
                    accountId = o.optLong("accountId"),
                    type = o.optString("type", "هزینه"),
                    amount = o.optLong("amount"),
                    category = o.optString("category", "سایر"),
                    note = o.optString("note"),
                    date = o.optLong("date", System.currentTimeMillis()),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        db.noteDao().clear(); db.taskDao().clear(); db.transactionDao().clear(); db.accountDao().clear()
        if (accounts.isNotEmpty()) db.accountDao().insertAll(accounts) else ensureDefaults()
        if (notes.isNotEmpty()) db.noteDao().insertAll(notes)
        if (tasks.isNotEmpty()) db.taskDao().insertAll(tasks)
        if (txs.isNotEmpty()) db.transactionDao().insertAll(txs)
    }
}

class AppContainer(context: Context) {
    private val db = NavaDatabase.build(context)
    val repository = NavaRepository(db, SettingsStore(context))
    val appContext: Context = context.applicationContext
}
