package com.friday.assistant.core

import android.content.Context
import com.friday.assistant.automation.AppAutomationEngine
import com.friday.assistant.memory.MemoryManager
import com.friday.assistant.i18n.TranslationManager
import com.friday.assistant.messaging.MessagingManager
import com.friday.assistant.ocr.OcrManager

/**
 * ToolExecutionManager — the app-side executor for Gemini tool calls.
 * Only a fixed, validated set of tools can run. No arbitrary shell, no
 * destructive system operations. Sensitive actions require user confirmation
 * before they proceed.
 */
class ToolExecutionManager(context: Context) {

    private val appEngine = AppAutomationEngine(context)
    private val memory = MemoryManager(context)
    private val translate = TranslationManager()
    private val ocr = OcrManager(context)
    private val messaging = MessagingManager(context)

    data class Executed(val ok: Boolean, val message: String)

    fun execute(call: GeminiEngine.ToolCall, originalUtterance: String): Executed {
        val q = call.args["query"] ?: ""
        val target = call.args["target"] ?: ""
        when (call.tool) {
            "openApp" -> {
                val r = appEngine.openApp(if (q.isNotBlank()) q else target)
                return Executed(r.ok, r.detail)
            }
            "openSettings" -> {
                val r = appEngine.openSettings(if (q.isNotBlank()) q else target)
                return Executed(r.ok, r.detail)
            }
            "home" -> return Executed(appEngine.pressHome(), "হোম স্ক্রিনে গেছি।")
            "back" -> return Executed(appEngine.pressBack(), "বাক চাপ দিয়েছি।")
            "remember" -> {
                memory.save(q, target)
                return Executed(true, "মনে রাখলাম: " + q)
            }
            "recall" -> {
                val found = memory.search(q)
                return if (found.isNotEmpty())
                    Executed(true, "পেয়েছি: " + found.first().first + " — " + found.first().second)
                else Executed(false, "কিছু পাইনি।")
            }
            "translate" -> {
                val text = if (q.isNotBlank()) q else target
                return Executed(true, "অনুবাদ: " + translate.translate(context, text))
            }
            "screenshot" -> {
                // Screen capture only happens if the user consented first.
                val path = ocr.capture()
                return if (path != null) Executed(true, "স্ক্রিন পড়ে নিয়েছি: " + path)
                else Executed(false, "স্ক্রিন ক্যাপচার অনুমোদিত হয়নি। আগে allow করুন।")
            }
            "sendMessage" -> {
                // Requires a confirmed recipient. If ambiguous, ask first.
                val r = messaging.sendConfirmed(target, q, originalUtterance)
                return Executed(r.ok, r.detail)
            }
            "makeCall" -> {
                val r = messaging.prepareCall(target)
                return Executed(r.ok, r.detail)
            }
            "endCall" -> return Executed(messaging.endCall(), "কল শেষ করার চেষ্টা করেছি।")
            "askGeminiApp" -> {
                val r = appEngine.openApp("gemini")
                return Executed(r.ok, "জিজ্ঞাসাটি Gemini-এ পাঠাতে চেষ্টা করছি: " + q)
            }
            else -> return Executed(false, "এই ক্রিয়াকর্মটি FRIDAY-তে আছে না।")
        }
    }
}
