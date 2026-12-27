package com.autostop.remote

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.autostop.remote.auth.FirebaseAuthManager
import com.autostop.remote.ui.DifNetModeActivity
import com.autostop.remote.ui.LoginActivity
import com.autostop.remote.ui.components.PlushBackground
import com.autostop.remote.ui.components.PlushButton
import com.autostop.remote.ui.components.PlushCard
import com.autostop.remote.ui.theme.PlushColors
import com.autostop.remote.ui.theme.PlushTheme
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    enum class UiState {
        NEED_SHIZUKU_INSTALL,
        NEED_SHIZUKU_RUN,
        NEED_SHIZUKU_PERMISSION,
        READY_HIDE,
        READY_SHOW,
        SHOW_ANYWAY,
    }

    private var uiState by mutableStateOf(UiState.NEED_SHIZUKU_INSTALL)
    private val handler = Handler(Looper.getMainLooper())

    private val launcherAliasName: String get() = "${packageName}.LauncherAlias"

    private val shizukuPermListener = Shizuku.OnRequestPermissionResultListener { code, grantResult ->
        Log.d("AutoStop", "Shizuku callback: code=$code grantResult=$grantResult")
        if (code != ShizukuHelper.REQ_CODE) return@OnRequestPermissionResultListener

        handler.post {
            val cbGranted = grantResult == PackageManager.PERMISSION_GRANTED
            handler.postDelayed({
                val grantedNow = ShizukuHelper.isPermissionGranted()
                Log.d("AutoStop", "post-300ms check=$grantedNow")
                if (grantedNow) refreshUiState()
                else if (cbGranted) retryPermissionCheck(4)
                else refreshUiState()
            }, 300)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // First-run: enable LauncherAlias
        val prefs = getSharedPreferences("autostop", MODE_PRIVATE)
        if (!prefs.getBoolean("launcher_alias_enabled_once", false)) {
            try {
                val alias = ComponentName(this, "${packageName}.LauncherAlias")
                packageManager.setComponentEnabledSetting(
                    alias,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    0,
                )
                prefs.edit().putBoolean("launcher_alias_enabled_once", true).apply()
            } catch (_: Exception) {}
        }

        setContent {
            PlushTheme {
                MainScreen(
                    uiState = uiState,
                    onSameNetClick = { startActivity(Intent(this, LocalModeActivity::class.java)) },
                    onDifNetClick = {
                        val auth = FirebaseAuthManager(this)
                        if (auth.isSignedIn) startActivity(Intent(this, DifNetModeActivity::class.java))
                        else startActivity(Intent(this, LoginActivity::class.java))
                    },
                    onActionClick = { handleAction() },
                )
            }
        }
        refreshUiState()
    }

    override fun onResume() {
        super.onResume()
        try { Shizuku.addRequestPermissionResultListener(shizukuPermListener) } catch (_: Exception) {}
        refreshUiState()
    }

    override fun onPause() {
        super.onPause()
        try { Shizuku.removeRequestPermissionResultListener(shizukuPermListener) } catch (_: Exception) {}
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }

    private fun retryPermissionCheck(attemptsLeft: Int) {
        if (attemptsLeft <= 0) { refreshUiState(); return }
        handler.postDelayed({
            if (ShizukuHelper.isPermissionGranted()) refreshUiState()
            else retryPermissionCheck(attemptsLeft - 1)
        }, 500)
    }

    private fun schedulePermissionPoll(remaining: Int) {
        if (remaining <= 0) return
        handler.postDelayed({
            if (ShizukuHelper.isPermissionGranted()) refreshUiState()
            else schedulePermissionPoll(remaining - 1)
        }, 500)
    }

    private fun computeState(): UiState {
        if (isLauncherHidden()) {
            return if (ShizukuHelper.isReady()) UiState.READY_SHOW else UiState.SHOW_ANYWAY
        }
        if (!ShizukuHelper.isShizukuInstalled(this)) return UiState.NEED_SHIZUKU_INSTALL
        if (!ShizukuHelper.isBinderAlive()) return UiState.NEED_SHIZUKU_RUN
        if (!ShizukuHelper.isPermissionGranted()) return UiState.NEED_SHIZUKU_PERMISSION
        return UiState.READY_HIDE
    }

    private fun refreshUiState() { uiState = computeState() }

    private fun handleAction() {
        when (uiState) {
            UiState.NEED_SHIZUKU_INSTALL -> ShizukuHelper.openPlayStore(this)
            UiState.NEED_SHIZUKU_RUN -> ShizukuHelper.openShizuku(this)
            UiState.NEED_SHIZUKU_PERMISSION -> {
                if (ShizukuHelper.isPermissionGranted()) { refreshUiState(); return }
                ShizukuHelper.requestPermission()
                schedulePermissionPoll(16)
            }
            UiState.READY_HIDE -> doHide()
            UiState.READY_SHOW -> doShow()
            UiState.SHOW_ANYWAY -> doShow()
        }
    }

    private fun doHide() {
        try {
            packageManager.setComponentEnabledSetting(
                ComponentName(this, launcherAliasName),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                0,
            )
            sendPackageChangedBroadcast()
            handler.postDelayed({
                forceStopLauncherIfReady()
                handler.postDelayed({
                    goHome()
                    refreshUiState()
                }, 500)
            }, 200)
        } catch (e: Exception) { Log.e("AutoStop", "Hide failed", e) }
    }

    private fun doShow() {
        try {
            packageManager.setComponentEnabledSetting(
                ComponentName(this, launcherAliasName),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                0,
            )
            sendPackageChangedBroadcast()
            handler.postDelayed({
                forceStopLauncherIfReady()
                handler.postDelayed({
                    goHome()
                    refreshUiState()
                }, 500)
            }, 200)
        } catch (e: Exception) { Log.e("AutoStop", "Show failed", e) }
    }

    private fun isLauncherHidden(): Boolean = try {
        val s = packageManager.getComponentEnabledSetting(ComponentName(this, launcherAliasName))
        s == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
            s == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER
    } catch (_: Exception) { false }

    private fun sendPackageChangedBroadcast() {
        try {
            sendBroadcast(Intent(Intent.ACTION_PACKAGE_CHANGED)
                .setData(Uri.parse("package:$packageName")))
        } catch (_: Exception) {}
    }

    private fun forceStopLauncherIfReady() {
        if (!ShizukuHelper.isReady()) return
        try {
            val resolve = packageManager.resolveActivity(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
                PackageManager.MATCH_DEFAULT_ONLY,
            )
            val pkg = resolve?.activityInfo?.packageName ?: return
            ShizukuHelper.runShell("am force-stop $pkg", 10)
        } catch (_: Exception) {}
    }

    private fun goHome() {
        try {
            startActivity(Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        } catch (_: Exception) {}
    }

    // ════════════════════════════════════════════════════════════
    // Compose UI
    // ════════════════════════════════════════════════════════════

    @Composable
    private fun MainScreen(
        uiState: UiState,
        onSameNetClick: () -> Unit,
        onDifNetClick: () -> Unit,
        onActionClick: () -> Unit,
    ) {
        PlushBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(R.drawable.autostop_icon),
                    contentDescription = "AutoStop",
                    modifier = Modifier.size(80.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "AutoStop",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PlushColors.DeepNavy,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Choose connection mode",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlushColors.MutedSlate,
                )
                Spacer(Modifier.height(20.dp))

                PlushCard(
                    onClick = onSameNetClick,
                    backgroundGradient = listOf(Color(0xFFD5E8F7), Color(0xFFEAF3FC)),
                ) {
                    Text(
                        text = "📶  SameNet",
                        style = MaterialTheme.typography.titleLarge,
                        color = PlushColors.DeepNavy,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Same WiFi — no account needed",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlushColors.MutedSlate,
                    )
                }
                Spacer(Modifier.height(12.dp))
                PlushCard(
                    onClick = onDifNetClick,
                    backgroundGradient = listOf(Color(0xFFE4D9F5), Color(0xFFF0E8FA)),
                ) {
                    Text(
                        text = "🌐  DifNet",
                        style = MaterialTheme.typography.titleLarge,
                        color = PlushColors.DeepNavy,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Anywhere with internet — Google Sign-In",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlushColors.MutedSlate,
                    )
                }
                Spacer(Modifier.height(12.dp))
                StatusCard(state = uiState)
                Spacer(Modifier.height(12.dp))
                PlushButton(
                    text = actionButtonText(uiState),
                    onClick = onActionClick,
                    color = actionButtonColor(uiState),
                )
            }
        }
    }

    @Composable
    private fun StatusCard(state: UiState) {
        PlushCard(backgroundGradient = listOf(PlushColors.CloudWhite, PlushColors.IceWhite)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = stateEmoji(state), style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stateTitle(state),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PlushColors.DeepNavy,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stateDescription(state),
                        style = MaterialTheme.typography.bodySmall,
                        color = PlushColors.MutedSlate,
                    )
                }
            }
        }
    }

    private fun stateEmoji(state: UiState): String = when (state) {
        UiState.NEED_SHIZUKU_INSTALL -> "⚠️"
        UiState.NEED_SHIZUKU_RUN -> "▶️"
        UiState.NEED_SHIZUKU_PERMISSION -> "🔐"
        UiState.READY_HIDE -> "✅"
        UiState.READY_SHOW -> "👻"
        UiState.SHOW_ANYWAY -> "👻"
    }

    private fun stateTitle(state: UiState): String = when (state) {
        UiState.NEED_SHIZUKU_INSTALL -> "Shizuku is required"
        UiState.NEED_SHIZUKU_RUN -> "Start Shizuku service"
        UiState.NEED_SHIZUKU_PERMISSION -> "Grant Shizuku permission"
        UiState.READY_HIDE -> "Ready to hide"
        UiState.READY_SHOW -> "App is hidden"
        UiState.SHOW_ANYWAY -> "App is hidden"
    }

    private fun stateDescription(state: UiState): String = when (state) {
        UiState.NEED_SHIZUKU_INSTALL -> "Install Shizuku from Play Store to hide the app properly"
        UiState.NEED_SHIZUKU_RUN -> "Shizuku installed but not running. Open it and start the service."
        UiState.NEED_SHIZUKU_PERMISSION -> "Shizuku is running — tap to grant permission to AutoStop"
        UiState.READY_HIDE -> "App will disappear from launcher and app drawer"
        UiState.READY_SHOW -> "Tap to restore the launcher icon"
        UiState.SHOW_ANYWAY -> "Shizuku not ready — icon restored but launcher cache may need manual refresh"
    }

    private fun actionButtonText(state: UiState): String = when (state) {
        UiState.NEED_SHIZUKU_INSTALL -> "Install Shizuku"
        UiState.NEED_SHIZUKU_RUN -> "Open Shizuku"
        UiState.NEED_SHIZUKU_PERMISSION -> "Grant Permission"
        UiState.READY_HIDE -> "Hide from launcher"
        UiState.READY_SHOW -> "Show in launcher"
        UiState.SHOW_ANYWAY -> "Show in launcher (no force-stop)"
    }

    private fun actionButtonColor(state: UiState): Color = when (state) {
        UiState.NEED_SHIZUKU_INSTALL,
        UiState.NEED_SHIZUKU_RUN,
        UiState.NEED_SHIZUKU_PERMISSION,
        UiState.READY_HIDE -> PlushColors.SoftRed
        UiState.READY_SHOW -> PlushColors.SoftGreen
        UiState.SHOW_ANYWAY -> PlushColors.SoftYellow
    }
}
