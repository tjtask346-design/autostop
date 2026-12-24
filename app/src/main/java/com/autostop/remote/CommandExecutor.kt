package com.autostop.remote

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import com.autostop.remote.admin.AdminReceiver

class CommandExecutor(private val ctx: Context) {

    fun executeOff(): String {
        val parts = mutableListOf<String>()

        if (!ShizukuHelper.isReady()) {
            val reason = when {
                !ShizukuHelper.isBinderAlive() -> "Shizuku not running"
                !ShizukuHelper.isPermissionGranted() -> "Shizuku permission not granted"
                else -> "Shizuku not ready"
            }
            parts.add("SKIP($reason)")
            val locked = lockScreen()
            parts.add("lock=${if (locked) "ok" else "fail"}")
            return parts.joinToString(" | ")
        }

        // 1. Non-home task IDs collect (launcher/home বাদ দিয়ে)
        val listCmd = "am stack list 2>/dev/null | awk '/^Stack #/ { isHome = (\$0 ~ /type=home/) } /taskId=[0-9]/ && !isHome { if (match(\$0, /taskId=[0-9][0-9]*/)) { print substr(\$0, RSTART+7, RLENGTH-7) } }'"
        val rList = ShizukuHelper.runShell(listCmd, 10)
        val taskIds = rList.stdout.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && it.all { c -> c.isDigit() } }
        parts.add("tasks=${taskIds.size}")

        // 2. HOME — কোনো app-এ থাকলে home screen-এ ফেরত
        val rHome = ShizukuHelper.runShell("input keyevent 3", 5)
        parts.add("home=${if (rHome.ok) "ok" else "fail"}")

        // 3. প্রতিটি task recents থেকে সরাও (force-stop নয়!)
        if (taskIds.isNotEmpty()) {
            val removeCmd = taskIds.joinToString("; ") { id ->
                "(am task remove $id || cmd activity task remove $id) >/dev/null 2>&1"
            }
            ShizukuHelper.runShell(removeCmd, 20)
            parts.add("removed=${taskIds.size}")
        } else {
            parts.add("removed=0")
        }

        // 4. Screen lock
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
