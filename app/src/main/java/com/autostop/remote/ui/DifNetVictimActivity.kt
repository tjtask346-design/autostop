package com.autostop.remote.ui
import com.autostop.remote.ui.components.DifNetVictimPlushOverlay
import com.autostop.remote.ui.components.PlushScreenConfig
import androidx.compose.foundation.layout.Box

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.QRCodeHelper
import com.autostop.remote.admin.AdminReceiver
import com.autostop.remote.data.DeviceRepository
import com.autostop.remote.data.PairingDoc
import com.autostop.remote.service.FirebaseCommandListenerService
import com.autostop.remote.ui.components.FeltBackground
import com.autostop.remote.ui.components.FeltButton
import com.autostop.remote.ui.components.FeltCard
import com.autostop.remote.ui.theme.FeltColors
import com.autostop.remote.ui.theme.FeltTheme
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch

class DifNetVictimActivity : AppCompatActivity() {
    private lateinit var repo: DeviceRepository
    private var pairingsListener: ListenerRegistration? = null

    private var email by mutableStateOf("")
    private var deviceName by mutableStateOf("")
    private var currentCode by mutableStateOf("")
    private var listenerRunning by mutableStateOf(false)
    private var pendingList by mutableStateOf<List<PairingDoc>>(emptyList())
    private var approvedList by mutableStateOf<List<PairingDoc>>(emptyList())
    private var showQRDialog by mutableStateOf(false)

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = DeviceRepository(this)

        email = repo.email
        deviceName = "${Build.MANUFACTURER} ${Build.MODEL}"
        listenerRunning = FirebaseCommandListenerService.isRunning

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        lifecycleScope.launch { try { repo.registerDevice() } catch (_: Exception) {} }
        generateCode()

        setContent {
            FeltTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                DifNetVictimScreen(
                    email = email,
                    deviceName = deviceName,
                    currentCode = currentCode,
                    listenerRunning = listenerRunning,
                    pendingList = pendingList,
                    approvedList = approvedList,
                    showQRDialog = showQRDialog,
                    onCodeClick = { copyCodeToClipboard() },
                    onRefreshCodeClick = { generateCode() },
                    onShowQRClick = { if (currentCode.isNotEmpty()) showQRDialog = true else toast("Code not ready") },
                    onQRDismiss = { showQRDialog = false },
                    onStartListenerClick = { startListener() },
                    onStopListenerClick = { stopListener() },
                    onAccessibilityClick = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                    onAdminClick = { addDeviceAdmin() },
                    onBatteryClick = { ignoreBatteryOptimization() },
                    onApproveClick = { p -> approvePairing(p) },
                    onRejectClick = { p -> revokePairing(p) },
                    onRevokeClick = { p -> revokePairing(p) },
                )
                    if (PlushScreenConfig.USE_PLUSH_OVERLAY) {
                        DifNetVictimPlushOverlay(onRefreshCodeClick = {}, onAccessibilityClick = {}, onAdminClick = {}, onBatteryClick = {})
                    }
                }
            }
        }
    }

    override fun onStart() { super.onStart(); startPairingsListener() }

    override fun onStop() {
        super.onStop()
        pairingsListener?.remove()
        pairingsListener = null
    }

    override fun onResume() {
        super.onResume()
        listenerRunning = FirebaseCommandListenerService.isRunning
    }

    private fun startPairingsListener() {
        val uid = repo.uid
        if (uid.isEmpty()) return
        pairingsListener?.remove()
        pairingsListener = FirebaseFirestore.getInstance().collection("pairings")
            .whereEqualTo("targetUid", uid)
            .addSnapshotListener { snapshot, error ->
                runOnUiThread {
                    if (error != null || snapshot == null) return@runOnUiThread
                    val list = snapshot.toObjects(PairingDoc::class.java)
                    pendingList = list.filter { it.status == "PENDING" }
                    approvedList = list.filter { it.status == "APPROVED" }
                    if (approvedList.isNotEmpty()) {
                        getSharedPreferences("autostop", Context.MODE_PRIVATE)
                            .edit().putBoolean("difnet_listener", true).apply()
                        if (!FirebaseCommandListenerService.isRunning) {
                            val i = Intent(this, FirebaseCommandListenerService::class.java)
                            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
                        }
                    }
                }
            }
    }

    private fun generateCode() {
        lifecycleScope.launch {
            currentCode = ""
            val r = repo.createPairingCode()
            if (r.isSuccess) {
                currentCode = r.getOrNull() ?: ""
            } else {
                currentCode = "ERROR"
                toast("Code failed: ${r.exceptionOrNull()?.message}")
            }
        }
    }

    private fun copyCodeToClipboard() {
        if (currentCode.isEmpty()) { toast("Code not ready"); return }
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Pairing Code", currentCode))
        toast("Copied: $currentCode")
    }

    private fun startListener() {
        getSharedPreferences("autostop", Context.MODE_PRIVATE)
            .edit().putBoolean("difnet_listener", true).apply()
        val i = Intent(this, FirebaseCommandListenerService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
        toast("Listener starting...")
        Handler(Looper.getMainLooper()).postDelayed({
            listenerRunning = FirebaseCommandListenerService.isRunning
        }, 1000)
    }

    private fun stopListener() {
        getSharedPreferences("autostop", Context.MODE_PRIVATE)
            .edit().putBoolean("difnet_listener", false).apply()
        stopService(Intent(this, FirebaseCommandListenerService::class.java))
        toast("Listener stopped")
        listenerRunning = FirebaseCommandListenerService.isRunning
    }

    private fun addDeviceAdmin() {
        val i = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                ComponentName(this@DifNetVictimActivity, AdminReceiver::class.java))
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "AutoStop needs device admin to lock screen")
        }
        startActivity(i)
    }

    private fun ignoreBatteryOptimization() {
        val i = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            .setData(Uri.parse("package:$packageName"))
        try { startActivity(i) } catch (_: Exception) {}
    }

    private fun approvePairing(pairing: PairingDoc) {
        lifecycleScope.launch { repo.approvePairing(pairing.pairingId) }
    }

    private fun revokePairing(pairing: PairingDoc) {
        lifecycleScope.launch { repo.revokePairing(pairing.pairingId) }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    // ════════════════════════════════════════════════════════════
    @Composable
    private fun DifNetVictimScreen(
        email: String,
        deviceName: String,
        currentCode: String,
        listenerRunning: Boolean,
        pendingList: List<PairingDoc>,
        approvedList: List<PairingDoc>,
        showQRDialog: Boolean,
        onCodeClick: () -> Unit,
        onRefreshCodeClick: () -> Unit,
        onShowQRClick: () -> Unit,
        onQRDismiss: () -> Unit,
        onStartListenerClick: () -> Unit,
        onStopListenerClick: () -> Unit,
        onAccessibilityClick: () -> Unit,
        onAdminClick: () -> Unit,
        onBatteryClick: () -> Unit,
        onApproveClick: (PairingDoc) -> Unit,
        onRejectClick: (PairingDoc) -> Unit,
        onRevokeClick: (PairingDoc) -> Unit,
    ) {
        FeltBackground {
            LazyColumn(
                modifier = Modifier.fillMaxSize().systemBarsPadding(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Column {
                        Text(
                            text = "Victim (Cloud)",
                            style = MaterialTheme.typography.headlineMedium,
                            color = FeltColors.DeepNavy,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall,
                            color = FeltColors.MutedSlate,
                        )
                        Text(
                            text = deviceName,
                            style = MaterialTheme.typography.bodySmall,
                            color = FeltColors.MutedSlate,
                        )
                    }
                }

                item { ListenerStatusCard(listenerRunning, onStartListenerClick, onStopListenerClick) }

                item {
                    PairingCodeCard(
                        currentCode = currentCode,
                        onCodeClick = onCodeClick,
                        onShowQRClick = onShowQRClick,
                        onRefreshClick = onRefreshCodeClick,
                    )
                }

                item { PermissionsCard(onAccessibilityClick, onAdminClick, onBatteryClick) }

                item {
                    Text(
                        text = "Pending Pairing Requests",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = FeltColors.DeepNavy,
                    )
                }
                if (pendingList.isEmpty()) {
                    item { EmptyHint("No pending requests") }
                } else {
                    items(pendingList, key = { it.pairingId }) { p ->
                        PendingCard(p, onApproveClick, onRejectClick)
                    }
                }

                item {
                    Text(
                        text = "Paired Controllers",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = FeltColors.DeepNavy,
                    )
                }
                if (approvedList.isEmpty()) {
                    item { EmptyHint("No paired controllers") }
                } else {
                    items(approvedList, key = { it.pairingId }) { p ->
                        ApprovedCard(p, onRevokeClick)
                    }
                }
            }
        }

        if (showQRDialog) {
            Dialog(onDismissRequest = onQRDismiss) {
                FeltCard {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp),
                    ) {
                        Text(
                            text = "Pairing QR — $currentCode",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = FeltColors.DeepNavy,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(12.dp))
                        val bmp = QRCodeHelper.generate(currentCode)
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Pairing QR",
                                modifier = Modifier.size(280.dp),
                            )
                        } else {
                            Text(
                                text = "QR generation failed",
                                color = FeltColors.SoftRed,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        FeltButton(
                            text = "Close",
                            onClick = onQRDismiss,
                            color = FeltColors.AccentSky,
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun ListenerStatusCard(
        running: Boolean,
        onStart: () -> Unit,
        onStop: () -> Unit,
    ) {
        FeltCard {
            Text(
                text = if (running) "🟢 Listening for commands" else "🔴 Listener not running",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = FeltColors.DeepNavy,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FeltButton(
                    text = "Start",
                    onClick = onStart,
                    modifier = Modifier.weight(1f),
                    color = FeltColors.SoftGreen,
                )
                FeltButton(
                    text = "Stop",
                    onClick = onStop,
                    modifier = Modifier.weight(1f),
                    color = FeltColors.SoftRed,
                )
            }
        }
    }

    @Composable
    private fun PairingCodeCard(
        currentCode: String,
        onCodeClick: () -> Unit,
        onShowQRClick: () -> Unit,
        onRefreshClick: () -> Unit,
    ) {
        FeltCard(
            onClick = onCodeClick,
            backgroundGradient = listOf(Color(0xFFD5E8F7), Color(0xFFEAF3FC)),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Your Pairing Code (tap to copy)",
                    style = MaterialTheme.typography.bodySmall,
                    color = FeltColors.MutedSlate,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = currentCode.ifEmpty { "------" },
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = FeltColors.DeepNavy,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Share with Admin · valid 15 min",
                    style = MaterialTheme.typography.bodySmall,
                    color = FeltColors.MutedSlate,
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FeltButton(
                        text = "QR CODE",
                        onClick = onShowQRClick,
                        color = FeltColors.AccentSky,
                        contentPaddingH = 16,
                        contentPaddingV = 10,
                        textSize = 14,
                    )
                    FeltButton(
                        text = "Refresh",
                        onClick = onRefreshClick,
                        color = FeltColors.AccentSky,
                        contentPaddingH = 16,
                        contentPaddingV = 10,
                        textSize = 14,
                    )
                }
            }
        }
    }

    @Composable
    private fun PermissionsCard(
        onAccessibility: () -> Unit,
        onAdmin: () -> Unit,
        onBattery: () -> Unit,
    ) {
        FeltCard {
            Text(
                text = "Required Permissions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = FeltColors.DeepNavy,
            )
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FeltButton(
                    text = "Accessibility Service (Home + Recents)",
                    onClick = onAccessibility,
                    color = FeltColors.AccentSky,
                    contentPaddingH = 16,
                    contentPaddingV = 12,
                    textSize = 14,
                )
                FeltButton(
                    text = "Device Admin (Screen Lock)",
                    onClick = onAdmin,
                    color = FeltColors.AccentSky,
                    contentPaddingH = 16,
                    contentPaddingV = 12,
                    textSize = 14,
                )
                FeltButton(
                    text = "Disable Battery Optimization",
                    onClick = onBattery,
                    color = FeltColors.AccentSky,
                    contentPaddingH = 16,
                    contentPaddingV = 12,
                    textSize = 14,
                )
            }
        }
    }

    @Composable
    private fun PendingCard(
        pairing: PairingDoc,
        onApprove: (PairingDoc) -> Unit,
        onReject: (PairingDoc) -> Unit,
    ) {
        FeltCard {
            Text(
                text = pairing.controllerEmail.ifEmpty { pairing.controllerUid.take(12) },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = FeltColors.DeepNavy,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Requests to control this device",
                style = MaterialTheme.typography.bodySmall,
                color = FeltColors.MutedSlate,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FeltButton(
                    text = "Approve",
                    onClick = { onApprove(pairing) },
                    modifier = Modifier.weight(1f),
                    color = FeltColors.SoftGreen,
                    contentPaddingH = 12,
                    contentPaddingV = 12,
                    textSize = 14,
                )
                FeltButton(
                    text = "Reject",
                    onClick = { onReject(pairing) },
                    modifier = Modifier.weight(1f),
                    color = FeltColors.SoftRed,
                    contentPaddingH = 12,
                    contentPaddingV = 12,
                    textSize = 14,
                )
            }
        }
    }

    @Composable
    private fun ApprovedCard(
        pairing: PairingDoc,
        onRevoke: (PairingDoc) -> Unit,
    ) {
        FeltCard {
            Text(
                text = pairing.controllerEmail.ifEmpty { pairing.controllerUid.take(12) },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = FeltColors.DeepNavy,
            )
            Spacer(Modifier.height(12.dp))
            FeltButton(
                text = "Revoke Access",
                onClick = { onRevoke(pairing) },
                color = FeltColors.SoftRed,
                contentPaddingH = 16,
                contentPaddingV = 12,
                textSize = 14,
            )
        }
    }

    @Composable
    private fun EmptyHint(text: String) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = FeltColors.MutedSlate,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
