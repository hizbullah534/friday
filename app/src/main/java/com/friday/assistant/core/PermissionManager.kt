package com.friday.assistant.core

import android.content.Context
import android.content.Intent
import androidx.preference.PreferenceManager

/**
 * PermissionManager — securely stores the Gemini API key and tracks which
 * capabilities the user has granted. The key is kept only in the app's
 * private store; it is never written to logs or shown on screen in full.
 */
object PermissionManager {

    private const val KEY_API = "friday_gemini_api_key"
    private const val KEY_BN_VOICE = "friday_bengali_voice"
    private const val KEY_BOOT_START = "friday_boot_start"

    fun getApiKey(context: Context): String? =
        PreferenceManager.getDefaultSharedPreferences(context).getString(KEY_API, null)

    fun saveApiKey(context: Context, key: String) {
        PreferenceManager.getDefaultSharedPreferences(context)
            .edit().putString(KEY_API, key.trim()).apply()
    }

    fun hasApiKey(context: Context): Boolean =
        !getApiKey(context).isNullOrBlank()

    fun preferBengali(context: Context): Boolean =
        PreferenceManager.getDefaultSharedPreferences(context).getBoolean(KEY_BN_VOICE, true)

    // --- MediaProjection consent storage (kept minimal; data is transient) ---

    @Volatile private var lastProjectionData: Intent? = null

    fun saveProjectionPermission(context: Context, data: Intent?) {
        lastProjectionData = data
    }

    fun lastProjectionPermission(context: Context): Intent? = lastProjectionData

    fun setBootStart(context: Context, enabled: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(context)
            .edit().putBoolean(KEY_BOOT_START, enabled).apply()
    }

    fun bootStart(context: Context): Boolean =
        PreferenceManager.getDefaultSharedPreferences(context).getBoolean(KEY_BOOT_START, false)
}
