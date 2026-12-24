package com.autostop.remote

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import com.autostop.remote.admin.AdminReceiver
import com.autostop.remote.service.AutoStopAccessibilityService
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class CommandExecutor(private val ctx: Context) {

    fun executeOff(): String {
        val parts = mutableListOf<String>()

        // ---- PRIMARY: Accessibility Service ----
        val acc = AutoStopAccessibilityService.instance
        if (acc != null && AutoStopAccessibilityService.isConnected) {
            val latch = CountDownLatch(1)
            var cleared = false
            acc.performOffSequence { success ->
                cleared = success
                latch.countDown()
            }
            val done = try { latch.await(5, TimeUnit.SECONDS) } catch (_: Exception) { false }
            if (done) {
                parts.add("home=ok")
                parts.add("recents=${if (cleared) "cleared" else "attempted"}")
            } else {
                parts.add("accessibility=timeout")
            }
        } else {
            parts.add("accessibility=not-enabled")
        }

        // ---- OPTIONAL: Shizuku (only if available, extra cleanup) ----
        if (ShizukuHelper.isReady()) {
            try {
                val rEnum = ShizukuHelper.runShell(
                    "am stack list 2>/dev/null | grep -oE 'taskId=[0-9]+' | sed 's/taskId=//' | sort -un",
                    8
                )
                val ids = rEnum.stdout.lines()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() && it.all { c -> c.isDigit() } }
                if (ids.isNotEmpty()) {
                    val cmd = ids.joinToString("; ") { "(am task remove $it || cmd activity task remove $it) 2>/dev/null" }
                    ShizukuHelper.runShell(cmd, 15)
                    parts.add("shizuku_tasks=${ids.size}")
                }
            } catch (_: Exception) {}
        }

        // ---- LOCK (Device Admin, always) ----
        parts.add("lock=${if (lockScreen()) "ok" else "fail"}")

        return parts.joinToString(" | ")
    }

    private fun lockScreen(): Boolean {
        try {
            val dpm = ctx.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val admin = ComponentName(ctx, AdminReceiver::class.java)
            if (dpm.isAdminActive(admin)) {
                dpm.lockNow()
                return true
            }
        } catch (_: Exception) {}
        return false
    }
}
