package com.autostop.remote

import android.content.pm.PackageManager

import android.content.ComponentName

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import com.autostop.remote.auth.FirebaseAuthManager
import com.autostop.remote.ui.DifNetModeActivity
import com.autostop.remote.ui.HomeScreen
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
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val auth = FirebaseAuthManager(this)

        setContent {
            AutoStopTheme {
                HomeScreen(
                    onSameNet = {
                        startActivity(Intent(this, LocalModeActivity::class.java))
                    },
                    onDifNet = {
                        if (auth.isSignedIn) {
                            startActivity(Intent(this, DifNetModeActivity::class.java))
                        } else {
                            val intent = Intent(this, LoginActivity::class.java).apply {
                                putExtra(LoginActivity.EXTRA_NEXT_MODE, true)
                            }
                            startActivity(intent)
                        }
                    }
                )
            }
        }
    }
}
