package com.cardiolock.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent

/**
 * Watches only for Instagram windows opening (see res/xml/accessibility_service_config.xml).
 * While today's cardio goal is not reached, it sends the user home and shows the lock screen.
 */
class InstagramWatcherService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastLock = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val pkg = event.packageName?.toString() ?: return
        if (pkg !in Store.BLOCKED) return
        if (Store.isUnlocked(this)) return

        val now = SystemClock.elapsedRealtime()
        if (now - lastLock < 700L) return
        lastLock = now

        // Push Instagram out of the foreground first, then show the lock screen.
        performGlobalAction(GLOBAL_ACTION_HOME)
        handler.postDelayed({
            val intent = Intent(this, LockActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
        }, 200L)
    }

    override fun onInterrupt() {}
}
