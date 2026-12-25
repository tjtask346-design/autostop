package com.autostop.remote

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.autostop.remote.auth.FirebaseAuthManager
import com.autostop.remote.ui.DifNetModeActivity
import com.autostop.remote.ui.LoginActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    enum class UiState {
        NEED_SHIZUKU_INSTALL,
        NEED_SHIZUKU_RUN,
        NEED_SHIZUKU_PERMISSION,
        READY_HIDE,
        READY_SHOW,
        SHOW_ANYWAY
    }

    private lateinit var tvStatusIcon: TextView
    private lateinit var tvStatusTitle: TextView
    private lateinit var tvStatusDesc: TextView
    private lateinit var btnAction: MaterialButton
    private val handler = Handler(Looper.getMainLooper())

    private val aliasName: String get() = "${packageName}.LauncherAlias"

    private val shizukuPermListener = Shizuku.OnRequestPermissionResultListener { code, grantResult ->
        Log.d("AutoStop", "Shizuku callback: code=$code grantResult=$grantResult")
        if (code != ShizukuHelper.REQ_CODE) return@OnRequestPermissionResultListener

        handler.post {
            val cbGranted = grantResult == PackageManager.PERMISSION_GRANTED
            Log.d("AutoStop", "callback granted=$cbGranted checkNow=${ShizukuHelper.isPermissionGranted()}")

            // Shizuku state sync delay — check after 300ms
            handler.postDelayed({
                val grantedNow = ShizukuHelper.isPermissionGranted()
                Log.d("AutoStop", "post-300ms check=$grantedNow")

                if (grantedNow) {
                    Toast.makeText(this@MainActivity, "✓ Shizuku permission granted", Toast.LENGTH_SHORT).show()
                    refreshUi()
                } else if (cbGranted) {
                    // Callback says granted, check says no — sync delay, retry
                    Log.w("AutoStop", "Callback granted but check false — retrying")
                    retryPermissionCheck(4)
                } else {
                    Toast.makeText(this@MainActivity, "Permission denied", Toast.LENGTH_SHORT).show()
                    refreshUi()
                }
            }, 300)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<MaterialCardView>(R.id.cardSameNet).setOnClickListener {
            startActivity(Intent(this, LocalModeActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardDifNet).setOnClickListener {
            val auth = FirebaseAuthManager(this)
            if (auth.isSignedIn) startActivity(Intent(this, DifNetModeActivity::class.java))
            else startActivity(Intent(this, LoginActivity::class.java))
        }

        tvStatusIcon = findViewById(R.id.tvStatusIcon)
        tvStatusTitle = findViewById(R.id.tvStatusTitle)
        tvStatusDesc = findViewById(R.id.tvStatusDesc)
        btnAction = findViewById(R.id.btnAction)

        btnAction.setOnClickListener { handleAction() }
        refreshUi()
    }

    override fun onResume() {
        super.onResume()
        try {
            Shizuku.addRequestPermissionResultListener(shizukuPermListener)
        } catch (e: Exception) {
            Log.e("AutoStop", "addListener failed", e)
        }
        refreshUi()
    }

    override fun onPause() {
        super.onPause()
        try {
            Shizuku.removeRequestPermissionResultListener(shizukuPermListener)
        } catch (_: Exception) {}
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }

    private fun retryPermissionCheck(attemptsLeft: Int) {
        if (attemptsLeft <= 0) {
            Log.w("AutoStop", "Permission check still false after retries")
            refreshUi()
            return
        }
        handler.postDelayed({
            val granted = ShizukuHelper.isPermissionGranted()
            Log.d("AutoStop", "retry($attemptsLeft): granted=$granted")
            if (granted) {
                Toast.makeText(this, "✓ Shizuku permission granted", Toast.LENGTH_SHORT).show()
                refreshUi()
            } else {
                retryPermissionCheck(attemptsLeft - 1)
            }
        }, 500)
    }

    private fun schedulePermissionPoll(remaining: Int) {
        if (remaining <= 0) return
        handler.postDelayed({
            if (ShizukuHelper.isPermissionGranted()) {
                Log.d("AutoStop", "poll: permission granted")
                refreshUi()   // silent — callback may have already toasted
            } else {
                schedulePermissionPoll(remaining - 1)
            }
        }, 500)
    }

    private fun computeState(): UiState {
        val hidden = isLauncherHidden()
        if (hidden) {
            return if (ShizukuHelper.isReady()) UiState.READY_SHOW else UiState.SHOW_ANYWAY
        }
        if (!ShizukuHelper.isShizukuInstalled(this)) return UiState.NEED_SHIZUKU_INSTALL
        if (!ShizukuHelper.isBinderAlive()) return UiState.NEED_SHIZUKU_RUN
        if (!ShizukuHelper.isPermissionGranted()) return UiState.NEED_SHIZUKU_PERMISSION
        return UiState.READY_HIDE
    }

    private fun refreshUi() {
        val errorColor = ContextCompat.getColor(this, R.color.md_error)
        val successColor = ContextCompat.getColor(this, R.color.md_connected)
        val warningColor = ContextCompat.getColor(this, R.color.md_waiting)

        when (computeState()) {
            UiState.NEED_SHIZUKU_INSTALL -> {
                tvStatusIcon.text = "⚠️"
                tvStatusTitle.text = "Shizuku is required"
                tvStatusDesc.text = "Install Shizuku from Play Store to hide the app properly"
                btnAction.text = "Install Shizuku"
                btnAction.backgroundTintList = ColorStateList.valueOf(errorColor)
            }
            UiState.NEED_SHIZUKU_RUN -> {
                tvStatusIcon.text = "▶️"
                tvStatusTitle.text = "Start Shizuku service"
                tvStatusDesc.text = "Shizuku installed but not running. Open it and start the service."
                btnAction.text = "Open Shizuku"
                btnAction.backgroundTintList = ColorStateList.valueOf(errorColor)
            }
            UiState.NEED_SHIZUKU_PERMISSION -> {
                tvStatusIcon.text = "🔐"
                tvStatusTitle.text = "Grant Shizuku permission"
                tvStatusDesc.text = "Shizuku is running — tap to grant permission to AutoStop"
                btnAction.text = "Grant Permission"
                btnAction.backgroundTintList = ColorStateList.valueOf(errorColor)
            }
            UiState.READY_HIDE -> {
                tvStatusIcon.text = "✅"
                tvStatusTitle.text = "Ready to hide"
                tvStatusDesc.text = "App will disappear from launcher and app drawer"
                btnAction.text = "Hide from launcher"
                btnAction.backgroundTintList = ColorStateList.valueOf(errorColor)
            }
            UiState.READY_SHOW -> {
                tvStatusIcon.text = "👻"
                tvStatusTitle.text = "App is hidden"
                tvStatusDesc.text = "Tap to restore the launcher icon"
                btnAction.text = "Show in launcher"
                btnAction.backgroundTintList = ColorStateList.valueOf(successColor)
            }
            UiState.SHOW_ANYWAY -> {
                tvStatusIcon.text = "👻"
                tvStatusTitle.text = "App is hidden"
                tvStatusDesc.text = "Shizuku not ready — icon restored but launcher cache may need manual refresh"
                btnAction.text = "Show in launcher (no force-stop)"
                btnAction.backgroundTintList = ColorStateList.valueOf(warningColor)
            }
        }
    }

    private fun handleAction() {
        when (computeState()) {
            UiState.NEED_SHIZUKU_INSTALL -> ShizukuHelper.openPlayStore(this)
            UiState.NEED_SHIZUKU_RUN -> {
                if (!ShizukuHelper.openShizuku(this))
                    Toast.makeText(this, "Could not open Shizuku", Toast.LENGTH_SHORT).show()
            }
            UiState.NEED_SHIZUKU_PERMISSION -> {
                // Race check — maybe already granted
                if (ShizukuHelper.isPermissionGranted()) {
                    refreshUi()
                    return
                }
                ShizukuHelper.requestPermission()
                // NO toast here — dialog is self-explanatory.
                // Fallback: poll every 500ms for 8s if callback doesn't fire
                schedulePermissionPoll(16)
            }
            UiState.READY_HIDE -> doHide(forceStop = true)
            UiState.READY_SHOW -> doShow(forceStop = true)
            UiState.SHOW_ANYWAY -> doShow(forceStop = false)
        }
    }

    private fun doHide(forceStop: Boolean) {
        try {
            disableLauncherAlias()
            if (forceStop) forceStopLauncher()
            goHome()
            Toast.makeText(this, "App hidden", Toast.LENGTH_SHORT).show()
            refreshUi()
        } catch (e: Exception) {
            Toast.makeText(this, "Hide failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun doShow(forceStop: Boolean) {
        try {
            enableLauncherAlias()
            if (forceStop) {
                forceStopLauncher()
            } else {
                try {
                    sendBroadcast(Intent(Intent.ACTION_PACKAGE_CHANGED)
                        .setData(Uri.parse("package:$packageName")))
                } catch (_: Exception) {}
            }
            goHome()
            Toast.makeText(this, "Launcher icon restored", Toast.LENGTH_SHORT).show()
            refreshUi()
        } catch (e: Exception) {
            Toast.makeText(this, "Show failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun isLauncherHidden(): Boolean {
        return try {
            val alias = ComponentName(this, aliasName)
            val s = packageManager.getComponentEnabledSetting(alias)
            s == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                s == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER
        } catch (_: Exception) { false }
    }

    private fun disableLauncherAlias() {
        packageManager.setComponentEnabledSetting(
            ComponentName(this, aliasName),
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
    }

    private fun enableLauncherAlias() {
        packageManager.setComponentEnabledSetting(
            ComponentName(this, aliasName),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
    }

    private fun forceStopLauncher() {
        val launcherPkg = getDefaultLauncherPackage() ?: return
        Log.d("AutoStop", "Force-stopping launcher: $launcherPkg")
        val r = ShizukuHelper.runShell("am force-stop $launcherPkg", 10)
        Log.d("AutoStop", "force-stop: ok=${r.ok} err=${r.stderr}")
    }

    private fun getDefaultLauncherPackage(): String? {
        try {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolve = packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            resolve?.activityInfo?.packageName?.let { return it }
        } catch (_: Exception) {}

        val fallbacks = listOf(
            "com.oppo.launcher",
            "com.android.launcher3",
            "com.google.android.apps.nexuslauncher",
            "com.miui.home",
            "com.sec.android.app.launcher",
            "com.huawei.android.launcher",
            "com.android.launcher"
        )
        for (pkg in fallbacks) {
            try { packageManager.getPackageInfo(pkg, 0); return pkg } catch (_: Exception) {}
        }
        return null
    }

    private fun goHome() {
        try {
            startActivity(Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        } catch (_: Exception) {}
    }
}
