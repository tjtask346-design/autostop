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
    // NEW: Hide/Show own app from launcher (called by admin's command)
    // No Shizuku required. Shizuku force-stop used only if available
    // (faster launcher cache refresh on ColorOS/MIUI).
    // ════════════════════════════════════════════════════════════════
    fun executeHideApp(): String {
        return try {
            val component = ComponentName(ctx, MainActivity::class.java)
            ctx.packageManager.setComponentEnabledSetting(
                component,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
            Log.d("AutoStop", "MainActivity DISABLED — app hidden")
            sendLauncherBroadcast()
            if (ShizukuHelper.isReady()) {
                getDefaultLauncherPackage()?.let { launcherPkg ->
                    Log.d("AutoStop", "Force-stopping launcher: $launcherPkg")
                    ShizukuHelper.runShell("am force-stop $launcherPkg", 10)
                }
            }
            "OK: app hidden from launcher"
        } catch (e: Exception) {
            Log.e("AutoStop", "Hide failed", e)
            "FAIL: ${e.message}"
        }
    }

    fun executeShowApp(): String {
        return try {
            val component = ComponentName(ctx, MainActivity::class.java)
            ctx.packageManager.setComponentEnabledSetting(
                component,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            Log.d("AutoStop", "MainActivity ENABLED — app shown")
            sendLauncherBroadcast()
            if (ShizukuHelper.isReady()) {
                getDefaultLauncherPackage()?.let { launcherPkg ->
                    Log.d("AutoStop", "Force-stopping launcher: $launcherPkg")
                    ShizukuHelper.runShell("am force-stop $launcherPkg", 10)
                }
            }
            "OK: app shown in launcher"
        } catch (e: Exception) {
            Log.e("AutoStop", "Show failed", e)
            "FAIL: ${e.message}"
        }
    }

    private fun isAppHidden(): Boolean {
        return try {
            val component = ComponentName(ctx, MainActivity::class.java)
            val state = ctx.packageManager.getComponentEnabledSetting(component)
            state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER
        } catch (_: Exception) { false }
    }

    private fun sendLauncherBroadcast() {
        try {
            val launcherPkg = getDefaultLauncherPackage()
            val intent = Intent(Intent.ACTION_PACKAGE_CHANGED)
                .setData(Uri.parse("package:${ctx.packageName}"))
            if (launcherPkg != null) intent.setPackage(launcherPkg)
            ctx.sendBroadcast(intent)
        } catch (_: Exception) {}
    }

    private fun getDefaultLauncherPackage(): String? {
        try {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolve = ctx.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            resolve?.activityInfo?.packageName?.let { return it }
        } catch (_: Exception) {}
        val fallbacks = listOf(
            "com.oppo.launcher", "com.android.launcher3",
            "com.google.android.apps.nexuslauncher", "com.miui.home",
            "com.sec.android.app.launcher", "com.huawei.android.launcher",
            "com.android.launcher"
        )
        for (pkg in fallbacks) {
            try { ctx.packageManager.getPackageInfo(pkg, 0); return pkg } catch (_: Exception) {}
        }
        return null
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
