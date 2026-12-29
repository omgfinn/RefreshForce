package com.toker.refreshforce

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class RefreshRateAccessibilityService : AccessibilityService() {

    private lateinit var prefs: AppPrefs
    private var lastAppliedPackage: String? = null

    override fun onServiceConnected() {
        prefs = AppPrefs(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (pkg == lastAppliedPackage) return
        lastAppliedPackage = pkg

        val targetHz = prefs.getTargetHz(pkg)

        if (targetHz != null) {
            prefs.captureDefaultIfAbsent(
                RefreshRateController.currentPeak(this),
                RefreshRateController.currentMin(this)
            )
            RefreshRateController.apply(this, targetHz)
        } else {
            val defaultPeak = prefs.defaultPeak()
            val defaultMin = prefs.defaultMin()
            if (defaultPeak > 0f || defaultMin > 0f) {
                RefreshRateController.restoreDefault(this, defaultPeak, defaultMin)
            }
        }
    }

    override fun onInterrupt() {}
}
