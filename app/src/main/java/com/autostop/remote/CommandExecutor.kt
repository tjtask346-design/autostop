package com.autostop.remote

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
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

        // Step 1: force-stop (দ্রুত, reversible)
        val cmdForceStop = "for pkg in \$(pm list packages -3 | sed 's/package://' | grep -v '^${safeSelf}\$'); do am force-stop --user 0 \"\$pkg\"; done"
        val r1 = ShizukuHelper.runShell(cmdForceStop, 30)
        parts.add("force-stop=${if (r1.ok) "ok" else "FAIL"}")

        // Step 2: kill-all
        ShizukuHelper.runShell("am kill-all", 10)

        // Step 3: pm disable-user — যারা মরে না তাদের disable করো
        // শুধু 3rd-party অ্যাপ, self বাদে
        val cmdDisable = "for pkg in \$(pm list packages -3 | sed 's/package://' | grep -v '^${safeSelf}\$'); do pm disable-user --user 0 \"\$pkg\" >/dev/null 2>&1; done"
        val r3 = ShizukuHelper.runShell(cmdDisable, 40)
        parts.add("disable=${if (r3.ok) "ok" else "FAIL"}")

        // Step 4: আগের list حفظ করো (restore-এর জন্য)
        val rList = ShizukuHelper.runShell(
            "pm list packages -d --user 0 | sed 's/package://'", 5
        )
        if (rList.ok) {
            val disabledList = rList.stdout.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val prefs = ctx.getSharedPreferences("autostop_disabled", Context.MODE_PRIVATE)
            prefs.edit().putStringSet("packages", disabledList.toSet()).apply()
            parts.add("disabled_count=${disabledList.size}")
        }

        // Step 5: home
        val rHome = ShizukuHelper.runShell("input keyevent 3", 5)
        parts.add("home=${if (rHome.ok) "ok" else "fail"}")

        // Step 6: lock
        val locked = lockScreen()
        parts.add("lock=${if (locked) "ok" else "fail"}")

        return parts.joinToString(" | ")
    }

    fun restoreAll(): String {
        if (!ShizukuHelper.isReady()) return "Shizuku not ready"
        val prefs = ctx.getSharedPreferences("autostop_disabled", Context.MODE_PRIVATE)
        val disabled = prefs.getStringSet("packages", emptySet()) ?: emptySet()
        if (disabled.isEmpty()) return "Nothing to restore"

        var okCount = 0
        for (pkg in disabled) {
            val r = ShizukuHelper.runShell("pm enable --user 0 \"$pkg\"", 5)
            if (r.ok) okCount++
        }
        prefs.edit().remove("packages").apply()
        return "Restored $okCount/${disabled.size}"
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
