package com.autostop.remote.ui
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.autostop.remote.ui.components.PlushScreenConfig
import com.autostop.remote.ui.components.DifNetModePlushOverlay

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.autostop.remote.MainActivity
import com.autostop.remote.auth.FirebaseAuthManager
import com.autostop.remote.ui.components.FeltBackground
import com.autostop.remote.ui.components.FeltButton
import com.autostop.remote.ui.components.FeltCard
import com.autostop.remote.ui.theme.FeltColors
import com.autostop.remote.ui.theme.FeltTheme
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope

class DifNetModeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val auth = FirebaseAuthManager(this)

        setContent {
            FeltTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                DifNetModeScreen(
                    email = auth.email.ifEmpty { "not signed in" },
                    onAdminClick = {
                        startActivity(Intent(this@DifNetModeActivity, DeviceListActivity::class.java))
                    },
                    onVictimClick = {
                        startActivity(Intent(this@DifNetModeActivity, DifNetVictimActivity::class.java))
                    },
                    onSignOutClick = { onSignOut(auth) },
                )
                    if (PlushScreenConfig.USE_PLUSH_OVERLAY) {
                        DifNetModePlushOverlay(onAdminClick = { startActivity(Intent(this@DifNetModeActivity, DeviceListActivity::class.java)) }, onVictimClick = { startActivity(Intent(this@DifNetModeActivity, DifNetVictimActivity::class.java)) }, onSignOutClick = { lifecycleScope.launch { auth.signOut(); finish() } })
                    }
                }
            }
        }
    }

    private fun onSignOut(auth: FirebaseAuthManager) {
        val activity = this
        lifecycleScope.launch {
            auth.signOut()
            startActivity(Intent(activity, MainActivity::class.java))
            activity.finish()
        }
    }

    @Composable
    private fun DifNetModeScreen(
        email: String,
        onAdminClick: () -> Unit,
        onVictimClick: () -> Unit,
        onSignOutClick: () -> Unit,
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
                Text(
                    text = "DifNet (Cloud)",
                    style = MaterialTheme.typography.headlineLarge,
                    color = FeltColors.DeepNavy,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodySmall,
                    color = FeltColors.MutedSlate,
                )
                Spacer(Modifier.height(24.dp))

                FeltCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onAdminClick,
                    backgroundGradient = listOf(Color(0xFFD5E8F7), Color(0xFFEAF3FC)),
                ) {
                    Text(
                        text = "Admin Mode",
                        style = MaterialTheme.typography.titleLarge,
                        color = FeltColors.DeepNavy,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Control paired devices over internet",
                        style = MaterialTheme.typography.bodySmall,
                        color = FeltColors.MutedSlate,
                    )
                }
                Spacer(Modifier.height(16.dp))
                FeltCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onVictimClick,
                    backgroundGradient = listOf(Color(0xFFE4D9F5), Color(0xFFF0E8FA)),
                ) {
                    Text(
                        text = "Victim Mode",
                        style = MaterialTheme.typography.titleLarge,
                        color = FeltColors.DeepNavy,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "This device can be controlled remotely",
                        style = MaterialTheme.typography.bodySmall,
                        color = FeltColors.MutedSlate,
                    )
                }
                Spacer(Modifier.height(32.dp))

                FeltButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Sign Out",
                    onClick = onSignOutClick,
                    color = FeltColors.SoftRed,
                )
            }
        }
    }
}
