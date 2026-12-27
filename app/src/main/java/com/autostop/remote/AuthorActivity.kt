package com.autostop.remote
import androidx.core.view.WindowCompat
import androidx.activity.enableEdgeToEdge
import android.graphics.Color as AndroidColor
import com.autostop.remote.ui.components.AuthorPlushOverlay
import com.autostop.remote.ui.components.PlushScreenConfig
import androidx.compose.foundation.layout.Box

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.service.AuthorServerService
import com.autostop.remote.ui.components.FeltBackground
import com.autostop.remote.ui.components.FeltButton
import com.autostop.remote.ui.components.FeltCard
import com.autostop.remote.ui.theme.FeltColors
import com.autostop.remote.ui.theme.FeltShapes
import com.autostop.remote.ui.theme.FeltTheme
import kotlinx.coroutines.launch
import kotlin.random.Random

class AuthorActivity : AppCompatActivity() {
    private var statusText by mutableStateOf("Waiting for Victim...")
    private var ipText by mutableStateOf("")
    private var pin by mutableStateOf("----")
    private var showOffDialog by mutableStateOf(false)
    private var lastOffResult by mutableStateOf<String?>(null)

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = AndroidColor.TRANSPARENT
        window.navigationBarColor = AndroidColor.TRANSPARENT

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val prefs = getSharedPreferences("autostop_author", MODE_PRIVATE)
        pin = prefs.getString("pin", null) ?: Random.nextInt(1000, 10000).toString().also {
            prefs.edit().putString("pin", it).apply()
        }

        // Start service
        val intent = Intent(this, AuthorServerService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)

        setContent {
            FeltTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                BackHandler { goHome() }
                AuthorScreen(
                    status = statusText,
                    ip = ipText,
                    pin = pin,
                    showOffDialog = showOffDialog,
                    onOffClick = { requestOff() },
                    onOffConfirm = { confirmOff() },
                    onOffCancel = { showOffDialog = false },
                    onHomeClick = { goHome() },
                )
                    if (PlushScreenConfig.USE_PLUSH_OVERLAY) {
                        AuthorPlushOverlay(onOffClick = {}, onHomeClick = { finish() })
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        AuthorServerService.statusListener = { status, conn ->
            runOnUiThread {
                statusText = status
                ipText = conn
            }
        }
        AuthorServerService.offResultListener = { details ->
            runOnUiThread {
                lastOffResult = details
                Toast.makeText(this, "Client: $details", Toast.LENGTH_LONG).show()
            }
        }
        val svc = AuthorServerService.instance
        if (svc?.isConnected() == true) {
            statusText = "Connected"
        } else {
            statusText = "Waiting for Victim..."
        }
    }

    override fun onPause() {
        super.onPause()
        AuthorServerService.statusListener = null
        AuthorServerService.offResultListener = null
    }

    private fun requestOff() {
        val svc = AuthorServerService.instance
        if (svc == null || !AuthorServerService.isRunning || !svc.isConnected()) {
            Toast.makeText(this, "Client not connected", Toast.LENGTH_SHORT).show()
            return
        }
        showOffDialog = true
    }

    private fun confirmOff() {
        showOffDialog = false
        val svc = AuthorServerService.instance
        if (svc == null || !AuthorServerService.isRunning) {
            Toast.makeText(this, "Service stopped", Toast.LENGTH_SHORT).show()
            return
        }
        if (!svc.isConnected()) {
            Toast.makeText(this, "Client disconnected", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            val (ok, msg) = svc.sendOff()
            if (!ok) {
                statusText = "Connected"
                Toast.makeText(this@AuthorActivity, msg, Toast.LENGTH_LONG).show()
                return@launch
            }
            statusText = "OFF sent, waiting..."
            val result = svc.awaitOffResult(30000)
            // 🔽 status reset — আগে stuck থাকত
            statusText = "Connected"
            if (result != null) {
                Toast.makeText(this@AuthorActivity, "Client: $result", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this@AuthorActivity, "No response from client (timeout)", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun goHome() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    @Composable
    private fun AuthorScreen(
        status: String,
        ip: String,
        pin: String,
        showOffDialog: Boolean,
        onOffClick: () -> Unit,
        onOffConfirm: () -> Unit,
        onOffCancel: () -> Unit,
        onHomeClick: () -> Unit,
    ) {
        FeltBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Admin Mode",
                    style = MaterialTheme.typography.headlineMedium,
                    color = FeltColors.DeepNavy,
                )

                FeltCard {
                    Text(
                        text = status,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = FeltColors.DeepNavy,
                    )
                    if (ip.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = ip,
                            style = MaterialTheme.typography.bodySmall,
                            color = FeltColors.MutedSlate,
                        )
                    }
                }

                FeltCard(backgroundGradient = listOf(Color(0xFFD5E8F7), Color(0xFFEAF3FC))) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Enter this PIN on Victim",
                            style = MaterialTheme.typography.bodySmall,
                            color = FeltColors.MutedSlate,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = pin,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = FeltColors.DeepNavy,
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                FeltButton(
                    text = "OFF",
                    onClick = onOffClick,
                    color = FeltColors.SoftRed,
                    contentPaddingV = 22,
                    textSize = 28,
                    bold = true,
                )

                FeltButton(
                    text = "Back to Home",
                    onClick = onHomeClick,
                    color = FeltColors.AccentSky,
                    contentPaddingV = 12,
                    textSize = 14,
                )
            }
        }

        if (showOffDialog) {
            AlertDialog(
                onDismissRequest = onOffCancel,
                title = { Text("Send OFF command?", color = FeltColors.DeepNavy) },
                text = {
                    Text(
                        text = "This will force-stop all apps on the client and lock its screen.",
                        color = FeltColors.MutedSlate,
                    )
                },
                confirmButton = {
                    TextButton(onClick = onOffConfirm) { Text("Send OFF") }
                },
                dismissButton = {
                    TextButton(onClick = onOffCancel) { Text("Cancel") }
                },
                containerColor = FeltColors.CloudWhite,
                shape = FeltShapes.Card,
            )
        }
    }
}
