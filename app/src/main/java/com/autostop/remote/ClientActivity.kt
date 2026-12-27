package com.autostop.remote
import com.autostop.remote.ui.components.ClientPlushOverlay
import com.autostop.remote.ui.components.PlushScreenConfig
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.autostop.remote.admin.AdminReceiver
import com.autostop.remote.service.ClientService
import com.autostop.remote.ui.components.FeltBackground
import com.autostop.remote.ui.components.FeltButton
import com.autostop.remote.ui.components.FeltCard
import com.autostop.remote.ui.components.FeltTextField
import com.autostop.remote.ui.theme.FeltColors
import com.autostop.remote.ui.theme.FeltTheme
import rikka.shizuku.Shizuku

class ClientActivity : AppCompatActivity() {
    private var statusText by mutableStateOf("Service stopped")
    private var connectionText by mutableStateOf("")
    private var pin by mutableStateOf("")

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    private val shizukuPermListener = Shizuku.OnRequestPermissionResultListener { code, result ->
        if (code == ShizukuHelper.REQ_CODE) {
            runOnUiThread {
                Toast.makeText(
                    this,
                    if (result == PackageManager.PERMISSION_GRANTED) "Shizuku granted" else "Shizuku denied",
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("autostop", Context.MODE_PRIVATE)
        pin = prefs.getString("pin", "") ?: ""

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (ClientService.isRunning) statusText = "Service running"

        setContent {
            FeltTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                ClientScreen(
                    status = statusText,
                    connection = connectionText,
                    pin = pin,
                    onPinChange = { pin = it },
                    onStartClick = { startService() },
                    onStopClick = { stopService() },
                    onHomeClick = { finish() },
                    onAccessibilityClick = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                    onAdminClick = { addAdmin() },
                    onShizukuClick = { requestShizuku() },
                    onBatteryClick = { ignoreBatteryOptimization() },
                )
                    if (PlushScreenConfig.USE_PLUSH_OVERLAY) {
                        ClientPlushOverlay(pin = "", onPinChange = {}, onStartClick = {}, onStopClick = {}, onAccessibilityClick = {}, onAdminClick = {}, onShizukuClick = {}, onBatteryClick = {}, onHomeClick = { finish() })
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        ClientService.statusListener = { status, conn ->
            runOnUiThread {
                statusText = status
                connectionText = conn
            }
        }
        try { Shizuku.addRequestPermissionResultListener(shizukuPermListener) } catch (_: Exception) {}
        if (ClientService.isRunning) statusText = "Service running"
    }

    override fun onPause() {
        super.onPause()
        ClientService.statusListener = null
        try { Shizuku.removeRequestPermissionResultListener(shizukuPermListener) } catch (_: Exception) {}
    }

    private fun startService() {
        val p = pin.trim()
        if (p.length != 4) {
            Toast.makeText(this, "Enter 4-digit PIN", Toast.LENGTH_SHORT).show()
            return
        }
        getSharedPreferences("autostop", Context.MODE_PRIVATE)
            .edit().putString("pin", p).putBoolean("is_client", true).apply()
        val i = Intent(this, ClientService::class.java)
        try {
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
            statusText = "Starting service..."
            connectionText = "Searching for Admin on WiFi..."
        } catch (e: Exception) {
            Toast.makeText(this, "Start failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun stopService() {
        stopService(Intent(this, ClientService::class.java))
        getSharedPreferences("autostop", Context.MODE_PRIVATE)
            .edit().putBoolean("is_client", false).apply()
        statusText = "Service stopped"
        connectionText = ""
    }

    private fun addAdmin() {
        val i = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                ComponentName(this@ClientActivity, AdminReceiver::class.java))
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "AutoStop needs device admin to lock screen")
        }
        startActivity(i)
    }

    private fun requestShizuku() {
        if (!ShizukuHelper.isBinderAlive()) {
            Toast.makeText(this, "Shizuku app not running", Toast.LENGTH_LONG).show()
            return
        }
        if (ShizukuHelper.isPermissionGranted()) {
            Toast.makeText(this, "Shizuku already granted", Toast.LENGTH_SHORT).show()
            return
        }
        ShizukuHelper.requestPermission()
    }

    private fun ignoreBatteryOptimization() {
        val i = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            .setData(Uri.parse("package:$packageName"))
        try { startActivity(i) } catch (_: Exception) {}
    }

    @Composable
    private fun ClientScreen(
        status: String,
        connection: String,
        pin: String,
        onPinChange: (String) -> Unit,
        onStartClick: () -> Unit,
        onStopClick: () -> Unit,
        onHomeClick: () -> Unit,
        onAccessibilityClick: () -> Unit,
        onAdminClick: () -> Unit,
        onShizukuClick: () -> Unit,
        onBatteryClick: () -> Unit,
    ) {
        FeltBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Victim (SameNet)",
                    style = MaterialTheme.typography.headlineMedium,
                    color = FeltColors.DeepNavy,
                )
                Text(
                    text = "Both phones must be on the same WiFi",
                    style = MaterialTheme.typography.bodySmall,
                    color = FeltColors.MutedSlate,
                )

                FeltCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = status,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = FeltColors.DeepNavy,
                    )
                    if (connection.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = connection,
                            style = MaterialTheme.typography.bodySmall,
                            color = FeltColors.MutedSlate,
                        )
                    }
                }

                FeltTextField(
                    value = pin,
                    onValueChange = onPinChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Admin PIN (4 digits)",
                    keyboardType = KeyboardType.Number,
                    maxLength = 4,
                    centered = true,
                )

                FeltButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Start Service",
                    onClick = onStartClick,
                    color = FeltColors.SoftGreen,
                )
                FeltButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Stop Service",
                    onClick = onStopClick,
                    color = FeltColors.SoftRed,
                )

                Text(
                    text = "Permissions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = FeltColors.DeepNavy,
                    modifier = Modifier.padding(top = 8.dp),
                )

                FeltButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Accessibility Service",
                    onClick = onAccessibilityClick,
                    color = FeltColors.AccentSky,
                    contentPaddingV = 12,
                    textSize = 14,
                )
                FeltButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Device Admin (Screen Lock)",
                    onClick = onAdminClick,
                    color = FeltColors.AccentSky,
                    contentPaddingV = 12,
                    textSize = 14,
                )
                FeltButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Shizuku Permission (optional)",
                    onClick = onShizukuClick,
                    color = FeltColors.AccentSky,
                    contentPaddingV = 12,
                    textSize = 14,
                )
                FeltButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Disable Battery Optimization",
                    onClick = onBatteryClick,
                    color = FeltColors.AccentSky,
                    contentPaddingV = 12,
                    textSize = 14,
                )

                Spacer(Modifier.height(8.dp))
                FeltButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Back",
                    onClick = onHomeClick,
                    color = FeltColors.MutedSlate,
                    contentPaddingV = 12,
                    textSize = 14,
                )
            }
        }
    }
}
