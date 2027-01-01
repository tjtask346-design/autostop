package com.autostop.remote

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.autostop.remote.auth.FirebaseAuthManager
import com.autostop.remote.ui.DifNetModeActivity
import com.autostop.remote.ui.LoginActivity
import com.autostop.remote.ui.theme.AutoStopTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // First-run: enable LauncherAlias so icon appears in drawer.
        // Manifest declares LauncherAlias enabled=false to prevent the
        // synthetic App Info icon from being injected when hidden.
        val prefs = getSharedPreferences("autostop", MODE_PRIVATE)
        if (!prefs.getBoolean("launcher_alias_enabled_once", false)) {
            try {
                val alias = ComponentName(this, "${packageName}.LauncherAlias")
                packageManager.setComponentEnabledSetting(
                    alias,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    0
                )
                prefs.edit().putBoolean("launcher_alias_enabled_once", true).apply()
            } catch (_: Exception) {}
        }

        enableEdgeToEdge()
        applyImmersiveBars()

        val auth = FirebaseAuthManager(this)

        setContent {
            AutoStopTheme {
                AutoStopHomeScreen(
                    onSameNetClick = {
                        startActivity(Intent(this@MainActivity, LocalModeActivity::class.java))
                    },
                    onDifNetClick = {
                        if (auth.isSignedIn) {
                            startActivity(Intent(this@MainActivity, DifNetModeActivity::class.java))
                        } else {
                            val intent = Intent(this@MainActivity, LoginActivity::class.java).apply {
                                putExtra(LoginActivity.EXTRA_NEXT_MODE, true)
                            }
                            startActivity(intent)
                        }
                    }
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyImmersiveBars()
        }
    }

    private fun applyImmersiveBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}
