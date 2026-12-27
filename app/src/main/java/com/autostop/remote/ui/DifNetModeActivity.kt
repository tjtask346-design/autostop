package com.autostop.remote.ui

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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.autostop.remote.MainActivity
import com.autostop.remote.auth.FirebaseAuthManager
import com.autostop.remote.ui.components.PlushBackground
import com.autostop.remote.ui.components.PlushButton
import com.autostop.remote.ui.components.PlushCard
import com.autostop.remote.ui.theme.PlushColors
import com.autostop.remote.ui.theme.PlushTheme
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope

class DifNetModeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val auth = FirebaseAuthManager(this)

        setContent {
            PlushTheme {
                DifNetModeScreen(
                    email = auth.email.ifEmpty { "not signed in" },
                    onAdminClick = {
                        startActivity(Intent(this, DeviceListActivity::class.java))
                    },
                    onVictimClick = {
                        startActivity(Intent(this, DifNetVictimActivity::class.java))
                    },
                    onSignOutClick = { onSignOut(auth) },
                )
            }
        }
    }

    private fun onSignOut(auth: FirebaseAuthManager) {
        val activity = this
        androidx.lifecycle.lifecycleScope.launch {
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
        PlushBackground {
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
                    color = PlushColors.DeepNavy,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodySmall,
                    color = PlushColors.MutedSlate,
                )
                Spacer(Modifier.height(24.dp))

                PlushCard(
                    onClick = onAdminClick,
                    backgroundGradient = listOf(Color(0xFFD5E8F7), Color(0xFFEAF3FC)),
                ) {
                    Text(
                        text = "Admin Mode",
                        style = MaterialTheme.typography.titleLarge,
                        color = PlushColors.DeepNavy,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Control paired devices over internet",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlushColors.MutedSlate,
                    )
                }
                Spacer(Modifier.height(16.dp))
                PlushCard(
                    onClick = onVictimClick,
                    backgroundGradient = listOf(Color(0xFFE4D9F5), Color(0xFFF0E8FA)),
                ) {
                    Text(
                        text = "Victim Mode",
                        style = MaterialTheme.typography.titleLarge,
                        color = PlushColors.DeepNavy,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "This device can be controlled remotely",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlushColors.MutedSlate,
                    )
                }
                Spacer(Modifier.height(32.dp))

                PlushButton(
                    text = "Sign Out",
                    onClick = onSignOutClick,
                    color = PlushColors.SoftRed,
                )
            }
        }
    }
}
