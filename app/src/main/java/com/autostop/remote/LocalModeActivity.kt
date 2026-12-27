package com.autostop.remote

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.autostop.remote.ui.components.PlushBackground
import com.autostop.remote.ui.components.PlushCard
import com.autostop.remote.ui.theme.PlushColors
import com.autostop.remote.ui.theme.PlushTheme

class LocalModeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PlushTheme {
                LocalModeScreen(
                    onAuthorClick = {
                        startActivity(Intent(this, AuthorActivity::class.java))
                    },
                    onClientClick = {
                        startActivity(Intent(this, ClientActivity::class.java))
                    },
                )
            }
        }
    }

    @Composable
    private fun LocalModeScreen(
        onAuthorClick: () -> Unit,
        onClientClick: () -> Unit,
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
                    text = "SameNet (Local WiFi)",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PlushColors.DeepNavy,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Both phones must be on the same WiFi",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlushColors.MutedSlate,
                )
                Spacer(Modifier.height(32.dp))

                PlushCard(
                    onClick = onAuthorClick,
                    backgroundGradient = listOf(Color(0xFFD5E8F7), Color(0xFFEAF3FC)),
                ) {
                    Text(
                        text = "Admin Mode",
                        style = MaterialTheme.typography.titleLarge,
                        color = PlushColors.DeepNavy,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Send commands to Victim (local WiFi)",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlushColors.MutedSlate,
                    )
                }
                Spacer(Modifier.height(16.dp))
                PlushCard(
                    onClick = onClientClick,
                    backgroundGradient = listOf(Color(0xFFE4D9F5), Color(0xFFF0E8FA)),
                ) {
                    Text(
                        text = "Victim Mode",
                        style = MaterialTheme.typography.titleLarge,
                        color = PlushColors.DeepNavy,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "This phone will receive commands (local WiFi)",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlushColors.MutedSlate,
                    )
                }
            }
        }
    }
}
