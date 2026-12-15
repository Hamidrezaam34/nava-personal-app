package com.nava.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [NoteEntity::class, TaskEntity::class, AccountEntity::class, TransactionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NavaDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun taskDao(): TaskDao
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        fun build(context: Context): NavaDatabase =
            Room.databaseBuilder(context, NavaDatabase::class.java, "nava.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
