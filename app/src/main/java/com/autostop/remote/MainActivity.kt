package com.autostop.remote

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.autostop.remote.auth.FirebaseAuthManager
import com.autostop.remote.ui.DifNetModeActivity
import com.autostop.remote.ui.LoginActivity
import com.autostop.remote.ui.components.PlushBackground
import com.autostop.remote.ui.components.PlushCard
import com.autostop.remote.ui.theme.PlushColors
import com.autostop.remote.ui.theme.PlushTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // First-run: enable LauncherAlias so the icon appears in drawer.
        // Manifest declares LauncherAlias enabled=false (to avoid synthetic
        // App Info icon). This ensures the icon appears after first open.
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
                    onSameNetClick = {
                        startActivity(Intent(this, LocalModeActivity::class.java))
                    },
                    onDifNetClick = {
                        val auth = FirebaseAuthManager(this)
                        if (auth.isSignedIn) {
                            startActivity(Intent(this, DifNetModeActivity::class.java))
                        } else {
                            startActivity(Intent(this, LoginActivity::class.java))
                        }
                    },
                )
            }
        }
    }

    @Composable
    private fun MainScreen(
        onSameNetClick: () -> Unit,
        onDifNetClick: () -> Unit,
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
                    modifier = Modifier.size(96.dp),
                )
                Spacer(Modifier.height(16.dp))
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
                Spacer(Modifier.height(32.dp))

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
                        text = "Both phones on the SAME WiFi — no account needed",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlushColors.MutedSlate,
                    )
                }
                Spacer(Modifier.height(16.dp))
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
                        text = "Different networks — anywhere with internet",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlushColors.MutedSlate,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Requires Google Sign-In",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlushColors.MutedSlate,
                    )
                }
            }
        }
    }
}
