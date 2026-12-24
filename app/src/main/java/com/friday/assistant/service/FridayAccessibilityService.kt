package com.friday.assistant.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * FridayAccessibilityService — user-activated accessibility for on-screen
 * navigation (back, home, recents, tapping labeled UI elements).
 * Enabled only after the user explicitly turns it on in Android settings.
 */
class FridayAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile var instance: FridayAccessibilityService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        // The automation engine reads `instance` directly when it needs a
        // gesture; no extra wiring is required.
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Reserved for FRIDAY's navigation logic.
    }

    override fun onInterrupt() {}

    fun performBack(): Boolean =
        performGlobalAction(GLOBAL_ACTION_BACK)

    fun performHome(): Boolean =
        performGlobalAction(GLOBAL_ACTION_HOME)

    fun performRecents(): Boolean =
        performGlobalAction(GLOBAL_ACTION_RECENTS)

    /** Tap a node by its text/label (best effort). */
    fun tapByLabel(label: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val matches = root.findAccessibilityNodeInfosByText(label)
        if (matches.isEmpty()) return false
        return matches.first().performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    override fun onUnbind(intent: Intent?): Boolean {
        if (instance === this) instance = null
        return super.onUnbind(intent)
    }
}
