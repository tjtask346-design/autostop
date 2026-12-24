package com.autostop.remote.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

class AutoStopAccessibilityService : AccessibilityService() {

    companion object {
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
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
        if (instance === this) instance = null
        isConnected = false
    }

    fun performGoHome(): Boolean = try {
        performGlobalAction(GLOBAL_ACTION_HOME)
    } catch (_: Exception) { false }

    // Suspends until the click-all action completes (or 2s timeout).
    // Performs home action internally after the click.
    suspend fun performClearRecentsAndWait(): Boolean = withTimeoutOrNull(2000) {
        suspendCancellableCoroutine { cont ->
            try {
                performGlobalAction(GLOBAL_ACTION_RECENTS)
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(false)
                return@suspendCancellableCoroutine
            }
            handler.postDelayed({
                val ok = try { tryClickClearAll() } catch (_: Exception) { false }
                try { performGlobalAction(GLOBAL_ACTION_HOME) } catch (_: Exception) {}
                if (cont.isActive) cont.resume(ok)
            }, 700)
        }
    } ?: false

    private fun getActiveRoot(): AccessibilityNodeInfo? {
        rootInActiveWindow?.let { return it }
        return try { windows.firstOrNull()?.root } catch (_: Exception) { null }
    }

    private fun tryClickClearAll(): Boolean {
        val root = getActiveRoot() ?: return false
        val ids = listOf(
            "com.android.launcher:id/clear_all_button",
            "com.android.launcher:id/clear_all",
            "com.android.launcher:id/task_close_all",
            "com.oppo.launcher:id/clear_all_button",
            "com.oppo.launcher:id/clear_all",
            "com.coloros.launcher:id/clear_all_button",
            "com.android.systemui:id/clear_all_button",
            "com.android.systemui:id/recents_clear_all"
        )
        for (id in ids) {
            try {
                val nodes = root.findAccessibilityNodeInfosByViewId(id)
                if (!nodes.isNullOrEmpty()) {
                    val n = nodes[0]
                    if (n.isClickable) { n.performAction(AccessibilityNodeInfo.ACTION_CLICK); return true }
                    var p = n.parent
                    while (p != null) {
                        if (p.isClickable) { p.performAction(AccessibilityNodeInfo.ACTION_CLICK); return true }
                        p = p.parent
                    }
                }
            } catch (_: Exception) {}
        }
        val keywords = listOf("clear all", "close all", "remove all", "clean all")
        return findClickableByText(root, keywords)?.let {
            it.performAction(AccessibilityNodeInfo.ACTION_CLICK); true
        } ?: false
    }

    private fun findClickableByText(node: AccessibilityNodeInfo, keywords: List<String>): AccessibilityNodeInfo? {
        val combined = "${node.text ?: ""} ${node.contentDescription ?: ""}".lowercase()
        if (combined.length in 1..40 && keywords.any { combined.contains(it) }) {
            if (node.isClickable) return node
            var p = node.parent
            while (p != null) { if (p.isClickable) return p; p = p.parent }
        }
        for (i in 0 until node.childCount) {
            val c = node.getChild(i) ?: continue
            findClickableByText(c, keywords)?.let { return it }
        }
        return null
    }
}
