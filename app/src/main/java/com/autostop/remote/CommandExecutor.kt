package com.autostop.remote

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import com.autostop.remote.admin.AdminReceiver

class CommandExecutor(private val ctx: Context) {

    fun executeOff(): String {
        val parts = mutableListOf<String>()
        val self = ctx.packageName
        val selfEscaped = self.replace(".", "\\.")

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

        // Force-stop থেকে বাদ: AutoStop + Shizuku + SystemUI + Launcher
        val excluded = listOf(
            selfEscaped,
            "moe\\.shizuku\\.privileged\\.api",
            "moe\\.shizuku\\.privileged\\.api\\.debug",
            "com\\.android\\.systemui",
            "com\\.android\\.launcher.*",
            "com\\.oppo\\.launcher.*",
            "com\\.oplus\\.launcher.*"
        ).joinToString("|")

        // সব 3rd-party app + Recents/Foreground-এ থাকা app (Gallery/Videos/Photos সহ)
        // বাদে: AutoStop, Shizuku, SystemUI, Launcher
        val cmdForceStop =
            "{" +
            " pm list packages -3 | sed 's/package://';" +
            " am stack list 2>/dev/null | grep -o 'realActivity=[^/ ]*' | sed 's/realActivity=//';" +
            " dumpsys window 2>/dev/null | grep -E 'mCurrentFocus|mFocusedApp' | sed -n 's/.* \\([a-zA-Z0-9_.]*\\)\\/.*/\\1/p';" +
            "} | sort -u | grep -vE '^($excluded)\$' | while read -r pkg; do [ -n \"\$pkg\" ] && am force-stop --user 0 \"\$pkg\"; done"

        val r1 = ShizukuHelper.runShell(cmdForceStop, 45)
        parts.add("force-stop=${if (r1.ok) "ok" else "FAIL(${r1.stderr.take(60).trim()})"}")

        // Recents/Minimize থেকে task card সরাও (AutoStop ও Shizuku বাদে)
        val cmdClearRecents =
            "am stack list 2>/dev/null | awk -v self=\"$self\" '" +
            "/taskId=/ { tid=\$0; sub(/.*taskId=/, \"\", tid); sub(/[^0-9].*/, \"\", tid); }" +
            "/realActivity=/ { p=\$0; sub(/.*realActivity=/, \"\", p); sub(/\\/.*/, \"\", p);" +
            " if (tid != \"\" && p != self && p !~ /^moe\\.shizuku\\.privileged\\.api/) { print tid; tid=\"\"; } }" +
            "' | while read -r tid; do am task remove \"\$tid\" 2>/dev/null; done"

        ShizukuHelper.runShell(cmdClearRecents, 15)
        parts.add("recents=cleared")

        // Home screen-এ যাও
        val r3 = ShizukuHelper.runShell("input keyevent 3", 5)
        parts.add("home=${if (r3.ok) "ok" else "fail"}")

        // Screen lock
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
