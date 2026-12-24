package com.friday.assistant.i18n

import android.content.Context
import com.friday.assistant.core.GeminiEngine
import kotlinx.coroutines.runBlocking

/**
 * TranslationManager — universal translation backed by Gemini.
 * Context-aware: asks Gemini to translate/EXPLAIN into simple Bengali
 * rather than mechanical word-by-word when useful.
 */
class TranslationManager {

    fun translate(context: Context, text: String): String {
        if (text.isBlank()) return ""
        val key = com.friday.assistant.core.PermissionManager.getApiKey(context) ?: return ""
        val prompt = (
            "Translate/এই লেখাটির অর্থ বাংলায় সহজ করে বুঝিয়ে বলো। " +
            "প্রসঙ্গ অনুযায়ী যথার্থ অর্থ বোঝাও, শুধু শব্দ-দরজা অনুবাদ নয়। " +
            "Original: \"$text\""
        )
        return try {
            runBlocking {
                val r = GeminiEngine.ask(key, listOf("user" to prompt), tools = false)
                r.text
            }
        } catch (e: Exception) {
            "(অনুবাদের সময় সমস্যা: " + e.message + ")"
        }
    }
}
