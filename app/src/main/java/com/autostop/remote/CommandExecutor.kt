package com.autostop.remote

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import com.autostop.remote.admin.AdminReceiver

class CommandExecutor(private val ctx: Context) {

    fun executeOff(): String {
        val parts = mutableListOf<String>()
        val self = ctx.packageName

        if (!ShizukuHelper.isReady()) {
            val reason = when {
                !ShizukuHelper.isBinderAlive() -> "Shizuku not running"
                !ShizukuHelper.isPermissionGranted() -> "Shizuku permission not granted"
                else -> "Shizuku not ready"
            }
            parts.add("FSTOP_SKIP($reason)")
            val locked = lockScreen()
            parts.add("lock=${if (locked) "ok" else "fail"}")
            return parts.joinToString(" | ")
        }

        val safeSelf = self.replace(".", "\\.").replace("-", "\\-")

        // Step 1: force-stop সব third-party অ্যাপ
        val cmdForceStop = "for pkg in \$(pm list packages -3 | sed 's/package://' | grep -v '^${safeSelf}\$'); do am force-stop --user 0 \"\$pkg\"; done"
        val r1 = ShizukuHelper.runShell(cmdForceStop, 40)
        parts.add("force-stop=${if (r1.ok) "ok" else "FAIL(${r1.stderr.take(60).trim()})"}")

        // Step 2: kill-all
        val r2 = ShizukuHelper.runShell("am kill-all", 10)
        parts.add("kill-all=${if (r2.ok) "ok" else "fail"}")

        // Step 3: DIAGNOSTIC — এখনও কতগুলো প্রসেস বেঁচে আছে দেখো
        val rDiag = ShizukuHelper.runShell(
            "dumpsys activity processes | grep -c 'ProcessRecord{'", 5
        )
        val running = rDiag.stdout.trim().ifEmpty { "?" }
        parts.add("running=$running")

        // Step 4: home
        val r3 = ShizukuHelper.runShell("input keyevent 3", 5)
        parts.add("home=${if (r3.ok) "ok" else "fail"}")

        // Step 5: lock
        val locked = lockScreen()
        parts.add("lock=${if (locked) "ok" else "fail"}")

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

        if (ShizukuHelper.isReady()) {
            return ShizukuHelper.runShell("input keyevent 223", 5).ok
        }
        return false
    }
}
