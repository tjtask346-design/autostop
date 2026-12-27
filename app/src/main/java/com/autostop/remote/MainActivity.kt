package com.autostop.remote
import androidx.core.view.WindowCompat
import androidx.activity.enableEdgeToEdge
import android.graphics.Color as AndroidColor
import com.autostop.remote.ui.components.MainPlushOverlay
import com.autostop.remote.ui.components.PlushScreenConfig
import androidx.compose.foundation.layout.Box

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
import com.autostop.remote.ui.components.FeltBackground
import com.autostop.remote.ui.components.FeltCard
import com.autostop.remote.ui.theme.FeltColors
import com.autostop.remote.ui.theme.FeltTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = AndroidColor.TRANSPARENT
        window.navigationBarColor = AndroidColor.TRANSPARENT

        // LauncherAlias enabled=true in manifest — no first-run hack needed.
        setContent {
            FeltTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                MainScreen(
                    onSameNetClick = {
                        startActivity(Intent(this@MainActivity, LocalModeActivity::class.java))
                    },
                    onDifNetClick = {
                        val auth = FirebaseAuthManager(this@MainActivity)
                        if (auth.isSignedIn) {
                            startActivity(Intent(this@MainActivity, DifNetModeActivity::class.java))
                        } else {
                            startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                        }
                    },
                )
                    if (PlushScreenConfig.USE_PLUSH_OVERLAY) {
                        MainPlushOverlay(
                            onSameNetClick = {
                                startActivity(Intent(this@MainActivity, LocalModeActivity::class.java))
                            },
                            onDifNetClick = {
                                val auth = FirebaseAuthManager(this@MainActivity)
                                if (auth.isSignedIn) {
                                    startActivity(Intent(this@MainActivity, DifNetModeActivity::class.java))
                                } else {
                                    startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun MainScreen(
        onSameNetClick: () -> Unit,
        onDifNetClick: () -> Unit,
    ) {
        FeltBackground {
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
                    color = FeltColors.DeepNavy,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Choose connection mode",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FeltColors.MutedSlate,
                )
                Spacer(Modifier.height(32.dp))

                FeltCard(
                    onClick = onSameNetClick,
                    backgroundGradient = listOf(Color(0xFFD5E8F7), Color(0xFFEAF3FC)),
                ) {
                    Text(
                        text = "📶  SameNet",
                        style = MaterialTheme.typography.titleLarge,
                        color = FeltColors.DeepNavy,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Both phones on the SAME WiFi — no account needed",
                        style = MaterialTheme.typography.bodySmall,
                        color = FeltColors.MutedSlate,
                    )
                }
                Spacer(Modifier.height(16.dp))
                FeltCard(
                    onClick = onDifNetClick,
                    backgroundGradient = listOf(Color(0xFFE4D9F5), Color(0xFFF0E8FA)),
                ) {
                    Text(
                        text = "🌐  DifNet",
                        style = MaterialTheme.typography.titleLarge,
                        color = FeltColors.DeepNavy,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Different networks — anywhere with internet",
                        style = MaterialTheme.typography.bodySmall,
                        color = FeltColors.MutedSlate,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Requires Google Sign-In",
                        style = MaterialTheme.typography.bodySmall,
                        color = FeltColors.MutedSlate,
                    )
                }
            }
        }
    }
}
