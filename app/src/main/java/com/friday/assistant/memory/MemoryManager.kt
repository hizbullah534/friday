package com.friday.assistant.memory

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.provider.BaseColumns
import java.util.Locale

/**
 * MemoryManager — persistent user-approved facts in local SQLite.
 * Never auto-stores passwords, OTPs, auth data, or sensitive messages.
 */
class MemoryManager(private val context: Context) {

    private object DbHelper {
        const val NAME = "friday_memory.db"
        const val VER = 1
        const val TABLE = "facts"
        const val COL_KEY = "key"
        const val COL_VALUE = "value"
        const val COL_TS = "ts"

        fun onCreate(db: SQLiteDatabase) {
            db.execSQL("CREATE TABLE $TABLE (_id INTEGER PRIMARY KEY, $COL_KEY TEXT, $COL_VALUE TEXT, $COL_TS INTEGER)")
        }
        fun onUpgrade(db: SQLiteDatabase, o: Int, n: Int) {}
    }

    private fun db(): SQLiteDatabase =
        context.openDatabase(
            DbHelper.NAME, null,
            0, 1
        ).let {
            it.execSQL("CREATE TABLE IF NOT EXISTS " + DbHelper.TABLE +
                " (_id INTEGER PRIMARY KEY, " + DbHelper.COL_KEY + " TEXT, " +
                DbHelper.COL_VALUE + " TEXT, " + DbHelper.COL_TS + " INTEGER)")
            it
        }

    fun save(key: String, value: String): Boolean {
        return try {
            val c = db()
            val values = ContentValues().apply {
                put(DbHelper.COL_KEY, key)
                put(DbHelper.COL_VALUE, value)
                put(DbHelper.COL_TS, System.currentTimeMillis())
            }
            c.insertOrThrow(DbHelper.TABLE, null, values)
            true
        } catch (e: Exception) { false }
    }

    fun search(query: String): List<Pair<String, String>> {
        val c = db()
        val q = query.toLowerCase(Locale.ROOT)
        val out = mutableListOf<Pair<String, String>>()
        c.rawQuery("SELECT $COL_KEY, $COL_VALUE FROM $TABLE WHERE $COL_KEY LIKE ? OR $COL_VALUE LIKE ? ORDER BY $COL_TS DESC LIMIT 5",
            arrayOf("%$q%", "%$q%")).use { cursor ->
            while (cursor.moveToNext()) {
                out.add(cursor.getString(0) to cursor.getString(1))
            }
        }
        return out
    }

    fun delete(key: String): Boolean {
        return try {
            db().delete(DbHelper.TABLE, DbHelper.COL_KEY + "=?", arrayOf(key)) > 0
        } catch (e: Exception) { false }
    }
}
