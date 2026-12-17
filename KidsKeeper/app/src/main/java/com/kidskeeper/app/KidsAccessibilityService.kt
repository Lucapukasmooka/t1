package com.kidskeeper.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.util.Log

/**
 * Core service.
 *
 * Only re-opens Samsung Kids when it has been fully closed
 * (normal launcher / home screen becomes active).
 * Does NOT interfere when the child opens apps that are already
 * allowed inside Samsung Kids.
 */
class KidsAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "KidsKeeperService"

        // Samsung Kids main package
        private const val SAMSUNG_KIDS_PACKAGE = "com.sec.android.app.kidshome"

        // Common Samsung launcher packages (One UI)
        private val LAUNCHER_PACKAGES = setOf(
            "com.sec.android.app.launcher",          // One UI Home
            "com.samsung.android.launcher",
            "com.android.launcher",
            "com.android.launcher3"
        )

        // Packages that clearly mean we left Kids mode
        private val EXIT_INDICATOR_PACKAGES = setOf(
            "com.sec.android.app.launcher",
            "com.android.settings",
            "com.samsung.android.settings"
        )
    }

    private val handler = Handler(Looper.getMainLooper())
    private var lastLaunchTime = 0L
    private val LAUNCH_COOLDOWN_MS = 2500L   // prevent rapid re-launches

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (!Prefs.isLockActive(this)) return

        // We only care about window state changes
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
            return
        }

        val packageName = event.packageName?.toString() ?: return

        // If Samsung Kids itself is in foreground → do nothing (child is inside Kids)
        if (packageName == SAMSUNG_KIDS_PACKAGE) {
            return
        }

        // If a known launcher or clear exit indicator appears → Kids was closed
        if (LAUNCHER_PACKAGES.contains(packageName) || EXIT_INDICATOR_PACKAGES.contains(packageName)) {
            forceOpenSamsungKids()
        }
    }

    private fun forceOpenSamsungKids() {
        val now = System.currentTimeMillis()
        if (now - lastLaunchTime < LAUNCH_COOLDOWN_MS) return
        lastLaunchTime = now

        try {
            val launchIntent = packageManager.getLaunchIntentForPackage(SAMSUNG_KIDS_PACKAGE)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                startActivity(launchIntent)
                Log.d(TAG, "Forced Samsung Kids open")
            } else {
                Log.w(TAG, "Samsung Kids package not found")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch Samsung Kids", e)
        }
    }

    override fun onInterrupt() {
        // Required override
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "Accessibility Service connected")
    }
}
