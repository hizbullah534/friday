package com.friday.assistant.root

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * RootCommandManager — controlled, PREDEFINED root operations only.
 * Detects Magisk; never runs arbitrary AI-generated shell. Destructive or
 * privileged ops require explicit user approval.
 */
class RootCommandManager(private val context: Context) {

    sealed class Op {
        data object Info : Op()
        data class CheckRoot : Op()
    }

    data class Outcome(val ok: Boolean, val detail: String)

    private fun findMagisk(): String? {
        val candidates = listOf("/sbin/magisk", "/system/bin/su", "/sbin/su",
            "/system/xbin/su", "/vendor/bin/su")
        for (c in candidates) if (java.io.File(c).exists()) return c
        return null
    }

    suspend fun detectRoot(): Outcome = withContext(Dispatchers.IO) {
        val bin = findMagisk()
        if (bin == null) {
            return@withContext Outcome(false, "Root/magisk পাওয়া যায়নি।")
        }
        // Only run a safe, read-only check.
        try {
            val p = ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start()
            val out = p.inputStream.bufferedReader().readText().trim()
            p.waitFor()
            Outcome(true, "Root পাওয়া গেছে: " + out.lineSequence().firstOrNull())
        } catch (e: Exception) {
            Outcome(false, "Root চালানো যায়নি: " + e.message)
        }
    }

    /**
     * Run a PREDEFINED safe operation. Free-form commands are rejected —
     * this is the whole point of the controlled manager.
     */
    suspend fun run(op: Op): Outcome = withContext(Dispatchers.IO) {
        when (op) {
            is Op.CheckRoot -> detectRoot()
            is Op.Info -> Outcome(true, "Predefined root operation ready.")
        }
    }
}
