package com.autostop.remote.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.data.DeviceRepository
import com.autostop.remote.ui.components.PlushBackground
import com.autostop.remote.ui.components.PlushButton
import com.autostop.remote.ui.components.PlushTextField
import com.autostop.remote.ui.theme.PlushColors
import com.autostop.remote.ui.theme.PlushTheme
import kotlinx.coroutines.launch

class PairingActivity : AppCompatActivity() {
    private var code by mutableStateOf("")
    private lateinit var repo: DeviceRepository

    private val scanLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val text = result.data?.getStringExtra(QRScannerActivity.EXTRA_SCAN_RESULT)
            if (!text.isNullOrEmpty()) {
                code = text.uppercase()
                Toast.makeText(this, "QR scanned", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = DeviceRepository(this)

        setContent {
            PlushTheme {
                PairingScreen(
                    code = code,
                    onCodeChange = { code = it },
                    onScanClick = {
                        scanLauncher.launch(Intent(this, QRScannerActivity::class.java))
                    },
                    onRedeemClick = { redeem() },
                    onBackClick = { finish() },
                )
            }
        }
    }

    private fun redeem() {
        val c = code.trim().uppercase()
        if (c.length != 6) {
            Toast.makeText(this, "Enter 6-character code", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            val r = repo.redeemPairingCode(c)
            if (r.isSuccess) {
                Toast.makeText(
                    this@PairingActivity,
                    "Pairing request sent. Wait for target to approve.",
                    Toast.LENGTH_LONG,
                ).show()
                code = ""
                finish()
            } else {
                Toast.makeText(
                    this@PairingActivity,
                    "Failed: ${r.exceptionOrNull()?.message}",
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }

    @Composable
    private fun PairingScreen(
        code: String,
        onCodeChange: (String) -> Unit,
        onScanClick: () -> Unit,
        onRedeemClick: () -> Unit,
        onBackClick: () -> Unit,
    ) {
        PlushBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Pair a Device",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PlushColors.DeepNavy,
                )
                Text(
                    text = "Enter or scan the 6-character code shown on the Target device",
                    style = MaterialTheme.typography.bodySmall,
                    color = PlushColors.MutedSlate,
                )

                Spacer(Modifier.height(12.dp))
                PlushTextField(
                    value = code,
                    onValueChange = { onCodeChange(it.uppercase()) },
                    placeholder = "Pairing Code",
                    keyboardType = KeyboardType.Text,
                    maxLength = 6,
                    monospace = true,
                    centered = true,
                )

                PlushButton(
                    text = "📷  Scan QR Code",
                    onClick = onScanClick,
                    color = PlushColors.AccentSky,
                )

                PlushButton(
                    text = "Pair",
                    onClick = onRedeemClick,
                    color = PlushColors.SoftGreen,
                )

                PlushButton(
                    text = "Back",
                    onClick = onBackClick,
                    color = PlushColors.MutedSlate,
                    contentPaddingV = 12,
                    textSize = 14,
                )
            }
        }
    }
}
