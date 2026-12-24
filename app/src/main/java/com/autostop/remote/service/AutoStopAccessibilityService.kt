package com.autostop.remote.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AutoStopAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "AutoStopAccess"
        @Volatile var instance: AutoStopAccessibilityService? = null
        @Volatile var isConnected: Boolean = false
    }

    private val handler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        isConnected = true
        try {
            val info = serviceInfo
            info.flags = info.flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            serviceInfo = info
        } catch (_: Exception) {}
        Log.d(TAG, "Connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        if (instance === this) instance = null
        isConnected = false
    }

    fun performOffSequence(onComplete: (Boolean) -> Unit) {
        handler.post {
            performGlobalAction(GLOBAL_ACTION_RECENTS)

            handler.postDelayed({
                var clicked = false
                try { clicked = tryClickClearAll() } catch (_: Exception) {}

                handler.postDelayed({
                    performGlobalAction(GLOBAL_ACTION_HOME)
                    handler.postDelayed({
                        onComplete(clicked)
                    }, 300)
                }, 600)
            }, 800)
        }
    }

    private fun getActiveRoot(): AccessibilityNodeInfo? {
        rootInActiveWindow?.let { return it }
        return try {
            windows.firstOrNull()?.root
        } catch (_: Exception) { null }
    }

    private fun tryClickClearAll(): Boolean {
        val root = getActiveRoot() ?: return false

        // ---- Method 1: known view IDs ----
        // Realme UI launcher: com.android.launcher / com.oppo.launcher / com.coloros.launcher
        val ids = listOf(
            // Realme UI / ColorOS launchers
            "com.android.launcher:id/clear_all_button",
            "com.android.launcher:id/clear_all",
            "com.android.launcher:id/task_close_all",
            "com.android.launcher:id/clear_button",
            "com.oppo.launcher:id/clear_all_button",
            "com.oppo.launcher:id/clear_all",
            "com.oppo.launcher:id/clear_button",
            "com.oppo.launcher:id/task_close_all",
            "com.coloros.launcher:id/clear_all_button",
            "com.coloros.launcher:id/clear_all",
            "com.coloros.launcher:id/task_close_all",
            // SystemUI (older versions)
            "com.android.systemui:id/clear_all_button",
            "com.android.systemui:id/clear_all",
            "com.android.systemui:id/recents_clear_all",
            "com.android.systemui:id/recent_clear_all"
        )
        for (id in ids) {
            try {
                val nodes = root.findAccessibilityNodeInfosByViewId(id)
                if (!nodes.isNullOrEmpty()) {
                    val n = nodes[0]
                    if (n.isClickable) {
                        n.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        return true
                    }
                    var p = n.parent
                    while (p != null) {
                        if (p.isClickable) {
                            p.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                            return true
                        }
                        p = p.parent
                    }
                }
            } catch (_: Exception) {}
        }

        // ---- Method 2: text/description ----
        val keywords = listOf(
            "clear all", "close all", "remove all", "clear everything", "clean all",
            "全部关闭", "全部清除", "清除全部", "关闭全部", "清理全部"
        )
        val btn = findClickableByText(root, keywords)
        if (btn != null) {
            btn.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            return true
        }
        return false
    }

    private fun findClickableByText(
        node: AccessibilityNodeInfo,
        keywords: List<String>
    ): AccessibilityNodeInfo? {
        val text = node.text?.toString() ?: ""
        val desc = node.contentDescription?.toString() ?: ""
        val combined = "$text $desc".lowercase()

        if (combined.length in 1..40 && keywords.any { combined.contains(it) }) {
            if (node.isClickable) return node
            var p = node.parent
            while (p != null) {
                if (p.isClickable) return p
                p = p.parent
            }
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            findClickableByText(child, keywords)?.let { return it }
        }
        return null
    }
}
