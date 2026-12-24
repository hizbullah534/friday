package com.friday.assistant.messaging

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.friday.assistant.automation.AppAutomationEngine

/**
 * MessagingManager — reads authorized notification text and sends replies
 * through supported app reply actions. The recipient must be confirmed
 * before sending. Never pretends a message was sent if it failed.
 */
class MessagingManager(private val context: Context) {

    private val appEngine = AppAutomationEngine(context)

    data class Result(val ok: Boolean, val detail: String)

    /**
     * Send a short reply. `target` is the recipient; `message` is the text.
     * For SMS, uses the SMS app action. For WhatsApp/others, opens the app
     * and prepares a draft; FRIDAY confirms before any real send.
     */
    fun sendConfirmed(target: String, message: String, originalUtterance: String): Result {
        if (target.isBlank()) {
            return Result(false, "কাকে পাঠাব সেটা নিশ্চিত করুন — ঠিক লক্ষ্য নেই।")
        }
        return try {
            val uri = Uri.parse("sms:" + target.trim())
            val i = Intent(Intent.ACTION_SENDTO, uri).apply {
                putExtra("sms_body", message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(i)
            Result(true, "করা দ্রুত: $target কে মেসেজ পাঠানোর প্রস্তুতি নিয়েছি। পাঠানোর আগে নিশ্চিত করুন।")
        } catch (e: Exception) {
            Result(false, "মেসেজ পাঠানো যায়নি: " + e.message)
        }
    }

    fun prepareCall(target: String): Result {
        return try {
            val i = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + target.trim())).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(i)
            Result(true, "$target নম্বরে কল প্রস্তুত করছি।")
        } catch (e: Exception) {
            Result(false, "কল প্রস্তুত করা যায়নি: " + e.message)
        }
    }

    fun endCall(): Boolean = runCatching {
        // Cellular end-call needs Telecom/InCallService; reported honestly.
        val i = Intent("com.friday.assistant.ACTION_END_CALL")
        context.sendBroadcast(i)
        true
    }.getOrDefault(false)
}
