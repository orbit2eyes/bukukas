package com.bukukas.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteOpenHelper
import android.database.sqlite.SQLiteDatabase

data class Transaction(
    val id: String,
    val type: String,
    val amount: Double,
    val category: String,
    val date: String,
    val description: String = "",
    val receiptUri: String? = null,
    val driveFileId: String? = null,
    val createdAt: String = "",
    val updatedAt: String = ""
)

class DbHelper(context: Context) : SQLiteOpenHelper(context, "bukukas.db", null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE transactions (
                id TEXT PRIMARY KEY,
                type TEXT NOT NULL CHECK(type IN ('income','expense')),
                amount REAL NOT NULL CHECK(amount > 0),
                category TEXT NOT NULL,
                date TEXT NOT NULL,
                description TEXT DEFAULT '',
                receipt_uri TEXT,
                drive_file_id TEXT,
                created_at TEXT NOT NULL DEFAULT (datetime('now')),
                updated_at TEXT NOT NULL DEFAULT (datetime('now'))
            )
        """)
        db.execSQL("CREATE INDEX idx_transactions_date ON transactions(date)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE transactions ADD COLUMN drive_file_id TEXT")
        }
    }

    fun getAll(): List<Transaction> {
        val list = mutableListOf<Transaction>()
        val db = readableDatabase
        val c = db.rawQuery("SELECT * FROM transactions ORDER BY date DESC, created_at DESC", null)
        while (c.moveToNext()) {
            list.add(readRow(c))
        }
        c.close()
        return list
    }

    fun getByDateRange(start: String, end: String): List<Transaction> {
        val list = mutableListOf<Transaction>()
        val db = readableDatabase
        val c = db.rawQuery("SELECT * FROM transactions WHERE date >= ? AND date <= ? ORDER BY date ASC", arrayOf(start, end))
        while (c.moveToNext()) {
            list.add(readRow(c))
        }
        c.close()
        return list
    }

    fun insert(t: Transaction) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("id", t.id)
            put("type", t.type)
            put("amount", t.amount)
            put("category", t.category)
            put("date", t.date)
            put("description", t.description)
            t.receiptUri?.let { put("receipt_uri", it) }
            t.driveFileId?.let { put("drive_file_id", it) }
        }
        db.insert("transactions", null, cv)
    }

    fun update(t: Transaction) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("type", t.type)
            put("amount", t.amount)
            put("category", t.category)
            put("date", t.date)
            put("description", t.description)
            put("updated_at", java.time.LocalDateTime.now().toString())
        }
        db.update("transactions", cv, "id = ?", arrayOf(t.id))
    }

    fun delete(id: String) {
        writableDatabase.delete("transactions", "id = ?", arrayOf(id))
    }

    private fun readRow(c: android.database.Cursor): Transaction {
        return Transaction(
            id = c.getString(0),
            type = c.getString(1),
            amount = c.getDouble(2),
            category = c.getString(3),
            date = c.getString(4),
            description = c.getString(5) ?: "",
            receiptUri = c.getString(6),
            driveFileId = c.getString(7),
            createdAt = c.getString(8) ?: "",
            updatedAt = c.getString(9) ?: ""
        )
    }
}