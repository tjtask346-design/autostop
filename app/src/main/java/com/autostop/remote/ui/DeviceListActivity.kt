package com.autostop.remote.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.data.CommandRepository
import com.autostop.remote.data.CommandTypes
import com.autostop.remote.data.DeviceRepository
import com.autostop.remote.data.PairingDoc
import com.autostop.remote.ui.components.PlushBackground
import com.autostop.remote.ui.components.PlushButton
import com.autostop.remote.ui.components.PlushCard
import com.autostop.remote.ui.theme.PlushColors
import com.autostop.remote.ui.theme.PlushShapes
import com.autostop.remote.ui.theme.PlushTheme
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch

class DeviceListActivity : AppCompatActivity() {
    private lateinit var repo: DeviceRepository
    private lateinit var cmdRepo: CommandRepository
    private var pairingsListener: ListenerRegistration? = null

    private var devices by mutableStateOf<List<PairingDoc>>(emptyList())
    private var errorText by mutableStateOf<String?>(null)
    private var showOffDialog by mutableStateOf<PairingDoc?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = DeviceRepository(this)
        cmdRepo = CommandRepository()

        setContent {
            PlushTheme {
                DeviceListScreen(
                    devices = devices,
                    errorText = errorText,
                    showOffDialog = showOffDialog,
                    onPairClick = { startActivity(Intent(this, PairingActivity::class.java)) },
                    onSendOffClick = { p -> showOffDialog = p },
                    onSendOffConfirm = { p -> showOffDialog = null; sendOff(p) },
                    onSendOffCancel = { showOffDialog = null },
                    onDoSend = { p, t -> doSend(p, t) },
                )
            }
        }
    }

    override fun onStart() { super.onStart(); startPairingsListener() }

    override fun onStop() {
        super.onStop()
        pairingsListener?.remove()
        pairingsListener = null
    }

    private fun startPairingsListener() {
        val uid = repo.uid
        if (uid.isEmpty()) return
        pairingsListener?.remove()
        pairingsListener = FirebaseFirestore.getInstance().collection("pairings")
            .whereEqualTo("controllerUid", uid)
            .addSnapshotListener { snapshot, error ->
                runOnUiThread {
                    when {
                        error != null -> { errorText = "Failed: ${error.message}"; devices = emptyList() }
                        snapshot != null -> {
                            devices = snapshot.toObjects(PairingDoc::class.java)
                                .filter { it.status == "APPROVED" || it.status == "PENDING" }
                            errorText = null
                        }
                    }
                }
            }
    }

    private fun sendOff(pairing: PairingDoc) {
        lifecycleScope.launch {
            val r = cmdRepo.sendCommand(pairing, CommandTypes.FULL_OFF)
            Toast.makeText(
                this@DeviceListActivity,
                if (r.isSuccess) "Close command sent" else "Failed: ${r.exceptionOrNull()?.message}",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    private fun doSend(pairing: PairingDoc, type: String) {
        lifecycleScope.launch {
            val r = cmdRepo.sendCommand(pairing, type)
            Toast.makeText(
                this@DeviceListActivity,
                if (r.isSuccess) "Sent: $type" else "Failed: ${r.exceptionOrNull()?.message}",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    @Composable
    private fun DeviceListScreen(
        devices: List<PairingDoc>,
        errorText: String?,
        showOffDialog: PairingDoc?,
        onPairClick: () -> Unit,
        onSendOffClick: (PairingDoc) -> Unit,
        onSendOffConfirm: (PairingDoc) -> Unit,
        onSendOffCancel: () -> Unit,
        onDoSend: (PairingDoc, String) -> Unit,
    ) {
        PlushBackground {
            Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Paired Devices",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PlushColors.DeepNavy,
                        modifier = Modifier.weight(1f),
                    )
                    PlushButton(
                        text = "Pair",
                        onClick = onPairClick,
                        modifier = Modifier.padding(start = 8.dp),
                        color = PlushColors.AccentSky,
                        contentPaddingH = 20,
                        contentPaddingV = 12,
                        textSize = 14,
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    when {
                        errorText != null -> item {
                            Text(
                                text = errorText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlushColors.SoftRed,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                        devices.isEmpty() -> item {
                            Text(
                                text = "No paired devices. Tap 'Pair' to add one.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlushColors.MutedSlate,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                        else -> items(devices, key = { it.pairingId }) { pairing ->
                            DeviceCard(
                                pairing = pairing,
                                onSendOffClick = { onSendOffClick(pairing) },
                                onDoSend = { type -> onDoSend(pairing, type) },
                            )
                        }
                    }
                }
            }
        }

        if (showOffDialog != null) {
            val p = showOffDialog
            AlertDialog(
                onDismissRequest = onSendOffCancel,
                title = { Text("Send Close?", color = PlushColors.DeepNavy) },
                text = {
                    Text(
                        text = "Victim: ${p.targetDeviceName}\n\nThis will go to home screen, clear recents, and lock the screen.",
                        color = PlushColors.MutedSlate,
                    )
                },
                confirmButton = {
                    TextButton(onClick = { onSendOffConfirm(p) }) { Text("Send") }
                },
                dismissButton = {
                    TextButton(onClick = onSendOffCancel) { Text("Cancel") }
                },
                containerColor = PlushColors.CloudWhite,
                shape = PlushShapes.Card,
            )
        }
    }

    @Composable
    private fun DeviceCard(
        pairing: PairingDoc,
        onSendOffClick: () -> Unit,
        onDoSend: (String) -> Unit,
    ) {
        PlushCard {
            Text(
                text = pairing.targetDeviceName.ifEmpty { "Unknown Device" },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PlushColors.DeepNavy,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = pairing.targetEmail.ifEmpty { pairing.targetUid.take(12) },
                style = MaterialTheme.typography.bodySmall,
                color = PlushColors.MutedSlate,
            )

            if (pairing.status != "APPROVED") {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "⏳ Waiting for target to approve...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlushColors.MutedSlate,
                )
                return@PlushCard
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = buildBatteryAgeLine(pairing),
                style = MaterialTheme.typography.bodySmall,
                color = PlushColors.MutedSlate,
            )

            Spacer(Modifier.height(12.dp))
            PlushButton(
                text = "Close",
                onClick = onSendOffClick,
                modifier = Modifier.fillMaxWidth(),
                color = PlushColors.SoftRed,
                textSize = 18,
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PlushButton(
                    text = "Lock",
                    onClick = { onDoSend(CommandTypes.LOCK_SCREEN) },
                    modifier = Modifier.weight(1f),
                    color = PlushColors.AccentSky,
                    contentPaddingH = 4,
                    contentPaddingV = 10,
                    textSize = 14,
                )
                PlushButton(
                    text = "Exit",
                    onClick = { onDoSend(CommandTypes.EXIT_CURRENT_APP) },
                    modifier = Modifier.weight(1f),
                    color = PlushColors.AccentSky,
                    contentPaddingH = 4,
                    contentPaddingV = 10,
                    textSize = 14,
                )
                PlushButton(
                    text = "Recents",
                    onClick = { onDoSend(CommandTypes.CLEAR_RECENTS) },
                    modifier = Modifier.weight(1f),
                    color = PlushColors.AccentSky,
                    contentPaddingH = 4,
                    contentPaddingV = 10,
                    textSize = 14,
                )
                PlushButton(
                    text = "Status",
                    onClick = { onDoSend(CommandTypes.GET_DEVICE_STATUS) },
                    modifier = Modifier.weight(1f),
                    color = PlushColors.AccentSky,
                    contentPaddingH = 4,
                    contentPaddingV = 10,
                    textSize = 14,
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PlushButton(
                    text = "Hide App",
                    onClick = { onDoSend(CommandTypes.HIDE_APP) },
                    modifier = Modifier.weight(1f),
                    color = PlushColors.SoftRed,
                    contentPaddingH = 8,
                    contentPaddingV = 12,
                    textSize = 14,
                )
                PlushButton(
                    text = "Show App",
                    onClick = { onDoSend(CommandTypes.SHOW_APP) },
                    modifier = Modifier.weight(1f),
                    color = PlushColors.SoftGreen,
                    contentPaddingH = 8,
                    contentPaddingV = 12,
                    textSize = 14,
                )
            }
        }
    }

    private fun buildBatteryAgeLine(pairing: PairingDoc): String {
        val bat = if (pairing.targetBattery > 0) "${pairing.targetBattery}%" else "?"
        val age = if (pairing.targetLastSeen > 0) {
            val sec = (System.currentTimeMillis() - pairing.targetLastSeen) / 1000
            when {
                sec < 60 -> "${sec}s ago"
                sec < 3600 -> "${sec / 60}m ago"
                else -> "${sec / 3600}h ago"
            }
        } else "never"
        return "Battery: $bat · Last seen: $age"
    }
}
