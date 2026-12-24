package com.friday.assistant.security

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * RootGuardReceiver — placeholder receiver that exists to honor the
 * manifest's receiver entry. Does NOT bypass any lock-screen auth.
 * Reserved for FRIDAY's future security-approval flows.
 */
class RootGuardReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Intentionally inert.
    }
}
