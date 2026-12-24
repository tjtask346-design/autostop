package com.autostop.remote

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import com.autostop.remote.admin.AdminReceiver

class CommandExecutor(private val ctx: Context) {

    fun executeOff(): String {
        val parts = mutableListOf<String>()
        val self = ctx.packageName

        // ---- Step 0: Shizuku ready কিনা দেখো ----
        if (!ShizukuHelper.isReady()) {
            val reason = when {
                !ShizukuHelper.isBinderAlive() -> "Shizuku not running"
                !ShizukuHelper.isPermissionGranted() -> "Shizuku permission not granted"
                else -> "Shizuku not ready"
            }
            parts.add("force-stop: skipped($reason)")
            parts.add("home: skipped")
            val locked = lockScreen()
            parts.add("lock: ${if (locked) "ok" else "failed"}")
            return parts.joinToString("; ")
        }

        val safeSelf = self.replace(".", "\\.").replace("-", "\\-")

        // ---- Step 1: সব 3rd-party অ্যাপ force-stop ----
        // xargs -P 8 Android shell-এ কাজ করে না, তাই for-loop
        val cmdForceStop = "for pkg in \$(pm list packages -3 | sed 's/package://' | grep -v '^${safeSelf}\$'); do am force-stop --user 0 \"\$pkg\"; done"
        val r1 = ShizukuHelper.runShell(cmdForceStop, 30)
        parts.add("force-stop: ${if (r1.ok) "ok" else "fail(${r1.stderr.take(80).trim()})"}")

        // ---- Step 2: বাকি ব্যাকগ্রাউন্ড প্রসেস kill ----
        val r2 = ShizukuHelper.runShell("am kill-all", 10)
        parts.add("kill-all: ${if (r2.ok) "ok" else "fail"}")

        // ---- Step 3 (ঐচ্ছিক): যারা মরে না, তাদের freeze করো ----
        // ⚠️ সতর্কতা: pm disable-user অ্যাপ একদম নিষ্ক্রিয় করে দেয়।
        // ইউজারকে পরে নিজে থেকেই Settings → Apps থেকে আবার enable করতে হবে।
        // ঝুঁকি নিতে রাজি থাকলে নিচের ৩ লাইনের কমেন্ট সরিয়ে দাও:
        // val cmdFreeze = "for pkg in \$(pm list packages -3 | sed 's/package://' | grep -v '^${safeSelf}\$'); do pm disable-user --user 0 \"\$pkg\"; done"
        // val rFreeze = ShizukuHelper.runShell(cmdFreeze, 30)
        // parts.add("freeze: ${if (rFreeze.ok) "ok" else "fail"}")

        // ---- Step 4: হোম স্ক্রিনে যাও ----
        val r3 = ShizukuHelper.runShell("input keyevent 3", 5)
        parts.add("home: ${if (r3.ok) "ok" else "fail"}")

        // ---- Step 5: স্ক্রিন লক করো ----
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
