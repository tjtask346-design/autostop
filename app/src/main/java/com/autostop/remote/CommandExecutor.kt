package com.autostop.remote

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import com.autostop.remote.admin.AdminReceiver

class CommandExecutor(private val ctx: Context) {

    fun executeOff(): String {
        val parts = mutableListOf<String>()
        val self = ctx.packageName

        if (ShizukuHelper.isReady()) {
            val safeSelf = self.replace(".", "\\.").replace("-", "\\-")
            val r1 = ShizukuHelper.runShell(
                "pm list packages -3 | sed 's/package://' | grep -v '^${safeSelf}$' | xargs -P 8 -r am force-stop",
                20
            )
            parts.add("force-stop: ${if (r1.ok) "ok" else "fail(${r1.stderr.take(60).trim()})"}")

            val r2 = ShizukuHelper.runShell("input keyevent 3", 5)
            parts.add("home: ${if (r2.ok) "ok" else "fail"}")
        } else {
            parts.add("force-stop: skipped(shizuku not ready)")
            parts.add("home: skipped")
        }

        val locked = lockScreen()
        parts.add("lock: ${if (locked) "ok" else "failed"}")
        return parts.joinToString("; ")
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
            val r = ShizukuHelper.runShell("input keyevent 223", 5)
            return r.ok
        }
        return false
    }
}
