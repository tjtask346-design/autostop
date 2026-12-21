package com.autostop.remote

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import com.autostop.remote.admin.AdminReceiver

class CommandExecutor(private val ctx: Context) {

    fun executeOff() {
        val self = ctx.packageName
        // ১) সব থার্ড-পার্টি অ্যাপ প্যারালালে force-stop
        ShizukuHelper.runShell(
            "pm list packages -3 | sed 's/package://' | grep -v '^$self\$' | " +
            "xargs -P 8 -r am force-stop"
        )
        // ২) হোম স্ক্রিনে
        ShizukuHelper.runShell("input keyevent 3")
        // ৩) স্ক্রিন অফ
        lockScreen()
    }

    private fun lockScreen() {
        try {
            val dpm = ctx.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val admin = ComponentName(ctx, AdminReceiver::class.java)
            if (dpm.isAdminActive(admin)) {
                dpm.lockNow()
                return
            }
        } catch (_: Exception) {}
        // fallback
        ShizukuHelper.runShell("input keyevent 223")
    }
}
