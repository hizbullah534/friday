package com.friday.assistant.automation

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings

/**
 * AppAutomationEngine — opens apps and settings via PackageManager intents.
 * Uses the (user-activated) AccessibilityService for on-screen navigation.
 * Reports failures honestly instead of guessing success.
 */
class AppAutomationEngine(private val context: Context) {

    data class Result(val ok: Boolean, val detail: String)

    private fun pm(): PackageManager = context.packageManager

    private fun a11y() = com.friday.assistant.service.FridayAccessibilityService.instance

    /** Open an installed app by friendly name (case-insensitive). */
    fun openApp(name: String): Result {
        val norm = name.trim().lowercase()
        val aliasMap = mapOf(
            "youtube" to "com.google.android.youtube",
            "whatsapp" to "com.whatsapp",
            "imo" to "imo.im",
            "facebook" to "com.facebook.katana",
            "messenger" to "com.facebook.orca",
            "telegram" to "org.telegram.messenger",
            "chrome" to "com.android.chrome",
            "gemini" to "com.google.android.apps.gm",
            "chatgpt" to "com.openai.chatgpt",
            "claude" to "com.anthropic.claude",
            "camera" to "com.android.camera",
            "gallery" to "com.google.android.apps.photos",
            "files" to "com.android.documentsui",
            "phone" to "com.android.dialer"
        )
        val pkg = aliasMap[norm]
            ?: pm().queryIntentPackages(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            ).firstOrNull { it.lowercase().contains(norm) }
        if (pkg != null) {
            val i = pm().getLaunchIntentForPackage(pkg)
            if (i != null) {
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                context.startActivity(i)
                return Result(true, "খুলছি: " + name)
            }
        }
        return Result(false, "অ্যাপ পাওয়া যায়নি: " + name)
    }

    /** Open a system settings screen. */
    fun openSettings(key: String): Result {
        val intent = when (key.toLowerCase()) {
            "wifi" -> Intent(Settings.ACTION_WIFI_SETTINGS)
            "bluetooth" -> Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
            "sound", "volume" -> Intent(Settings.ACTION_SOUND_SETTINGS)
            "display", "brightness" -> Intent(Settings.ACTION_DISPLAY_SETTINGS)
            "battery" -> Intent(Settings.ACTION_BATTERY_SAVING)
            "accessibility" -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            "notifications" -> Intent(Settings.ACTION_NOTIFICATION_SETTINGS)
            "location" -> Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
            "about" -> Intent(Settings.ACTION_DEVICE_INFORMATION)
            else -> Intent(Settings.ACTION_SETTINGS)
        }
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            Result(true, "খুলছি সেটিংস: " + key)
        } catch (e: Exception) {
            Result(false, "এই সেটিংস খোলা যায়নি: " + e.message)
        }
    }

    fun pressBack(): Boolean =
        a11y()?.performBack() ?: false

    fun pressHome(): Boolean =
        a11y()?.performHome() ?: false

    fun pressRecents(): Boolean =
        a11y()?.performRecents() ?: false

    private fun normalize(s: String): String = s.trim().lowercase()
}
