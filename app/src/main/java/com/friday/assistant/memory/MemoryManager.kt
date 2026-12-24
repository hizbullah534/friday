package com.friday.assistant.memory

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.util.Locale

class MemoryManager(private val context: Context) {

    private val dbName = "friday_memory.db"
    private val table = "facts"
    private val colKey = "key_name"
    private val colVal = "key_val"
    private val colTs = "ts"

    private fun db(): SQLiteDatabase {
        val db = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)
        db.execSQL("CREATE TABLE IF NOT EXISTS $table (_id INTEGER PRIMARY KEY, $colKey TEXT, $colVal TEXT, $colTs INTEGER)")
        return db
    }

    fun save(key: String, value: String): Boolean {
        return try {
            val v = ContentValues().apply {
                put(colKey, key)
                put(colVal, value)
                put(colTs, System.currentTimeMillis())
            }
            db().insert(table, null, v)
            true
        } catch (e: Exception) { false }
    }

    fun search(q: String): List<Pair<String, String>> {
        val out = mutableListOf<Pair<String, String>>()
        try {
            val cursor = db().rawQuery("SELECT $colKey, $colVal FROM $table WHERE $colKey LIKE ? OR $colVal LIKE ? ORDER BY $colTs DESC LIMIT 5",
                arrayOf("%$q%", "%$q%"))
            while (cursor.moveToNext()) {
                out.add(cursor.getString(0) to cursor.getString(1))
            }
            cursor.close()
        } catch (e: Exception) {}
        return out
    }
}
