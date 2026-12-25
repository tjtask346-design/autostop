package com.autostop.remote

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.util.Log
import com.autostop.remote.admin.AdminReceiver
import com.autostop.remote.service.AutoStopAccessibilityService

class CommandExecutor(private val ctx: Context) {

    fun executeExitApp(): String {
        val acc = AutoStopAccessibilityService.instance
        if (acc != null && AutoStopAccessibilityService.isConnected) {
            val ok = acc.performGoHome()
            return if (ok) "OK: home" else "FAIL: home action rejected"
        }
        if (ShizukuHelper.isReady()) {
            val r = ShizukuHelper.runShell("input keyevent 3", 5)
            return if (r.ok) "OK: home (shizuku)" else "FAIL: ${r.stderr.take(50)}"
        }
        return "FAIL: accessibility not enabled"
    }

    fun executeLockOnly(): String {
        return if (lockScreen()) "OK: locked" else "FAIL: device admin not active"
    }

    suspend fun executeClearRecents(): String {
        val acc = AutoStopAccessibilityService.instance
        if (acc != null && AutoStopAccessibilityService.isConnected) {
            val cleared = acc.performClearRecentsAndWait()
            if (cleared) return "OK: recents cleared"
            if (ShizukuHelper.isReady()) {
                ShizukuHelper.runShell(
                    "am stack list 2>/dev/null | grep -oE 'taskId=[0-9]+' | sed 's/taskId=//' | sort -un | " +
                    "while read -r id; do am task remove \"\$id\" 2>/dev/null; done", 15
                )
                return "OK: recents cleared (shizuku)"
            }
            return "PARTIAL: click failed"
        }
        if (ShizukuHelper.isReady()) {
            ShizukuHelper.runShell(
                "am stack list 2>/dev/null | grep -oE 'taskId=[0-9]+' | sed 's/taskId=//' | sort -un | " +
                "while read -r id; do am task remove \"\$id\" 2>/dev/null; done", 15
            )
            return "OK: recents (shizuku)"
        }
        return "FAIL: accessibility not enabled"
    }

    fun executeGetStatus(): String {
        val battery = readBattery()
        val acc = AutoStopAccessibilityService.isConnected
        val admin = isAdminActive()
        val hidden = isAppHidden()
        return "OK: battery=$battery% accessibility=$acc admin=$admin hidden=$hidden android=${Build.VERSION.SDK_INT}"
    }

    suspend fun executeOff(): String {
        val home = executeExitApp()
        val recents = executeClearRecents()
        val lock = executeLockOnly()
        val allOk = home.startsWith("OK") && recents.startsWith("OK") && lock.startsWith("OK")
        return "${if (allOk) "OK" else "FAIL"}: home=$home | recents=$recents | lock=$lock"
    }

    // ════════════════════════════════════════════════════════════════
    // Hide/Show via LauncherAlias — NO synthetic App Info icon
    // (alias manifest-এ enabled=false, তাই runtime disable-এ সিস্টেম
    //  synthetic App Info আইকন inject করে না)
    // ════════════════════════════════════════════════════════════════
    fun executeHideApp(): String {
        return try {
            val alias = ComponentName(ctx, "${ctx.packageName}.LauncherAlias")
            ctx.packageManager.setComponentEnabledSetting(
                alias,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                0
            )
            Log.d("AutoStop", "LauncherAlias DISABLED")
            sendPackageChangedBroadcast()
            "OK: app hidden from launcher"
        } catch (e: Exception) {
            Log.e("AutoStop", "Hide failed", e)
            "FAIL: ${e.message}"
        }
    }

    fun executeShowApp(): String {
        return try {
            val alias = ComponentName(ctx, "${ctx.packageName}.LauncherAlias")
            ctx.packageManager.setComponentEnabledSetting(
                alias,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                0
            )
            Log.d("AutoStop", "LauncherAlias ENABLED")
            sendPackageChangedBroadcast()
            "OK: app shown in launcher"
        } catch (e: Exception) {
            Log.e("AutoStop", "Show failed", e)
            "FAIL: ${e.message}"
        }
    }

    private fun isAppHidden(): Boolean {
        return try {
            val alias = ComponentName(ctx, "${ctx.packageName}.LauncherAlias")
            val state = ctx.packageManager.getComponentEnabledSetting(alias)
            state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER
        } catch (_: Exception) { false }
    }

    private fun sendPackageChangedBroadcast() {
        try {
            val intent = Intent(Intent.ACTION_PACKAGE_CHANGED)
                .setData(Uri.parse("package:${ctx.packageName}"))
            ctx.sendBroadcast(intent)
            Log.d("AutoStop", "PACKAGE_CHANGED broadcast sent")
        } catch (e: Exception) {
            Log.e("AutoStop", "Broadcast failed", e)
        }
    }

    private fun readBattery(): Int = try {
        val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    } catch (_: Exception) { 0 }

    private fun isAdminActive(): Boolean = try {
        val dpm = ctx.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ComponentName(ctx, AdminReceiver::class.java)
        dpm.isAdminActive(admin)
    } catch (_: Exception) { false }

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
