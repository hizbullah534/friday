package com.friday.assistant.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * BootReceiver — restarts the FRIDAY listening service after a reboot,
 * only if the user previously enabled the wake service. Does not silently
 * start heavy background work.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Intent.ACTION_BOOT_COMPLETED == intent.action) {
            // Honor the "start after boot" preference set in the app.
            val prefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(context)
            if (prefs.getBoolean("friday_boot_start", false)) {
                val i = Intent(context, WakeWordService::class.java)
                context.startService(i)
            }
        }
    }
}
