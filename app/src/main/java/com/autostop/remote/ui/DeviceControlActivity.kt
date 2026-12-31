package com.autostop.remote.ui

import android.content.Context
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.R
import com.autostop.remote.data.CommandRepository
import com.autostop.remote.data.CommandTypes
import com.autostop.remote.data.DeviceRepository
import com.autostop.remote.data.PairingDoc
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DeviceControlActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_DEVICE_ID = "extra_device_id"
        const val EXTRA_OWNER_UID = "extra_owner_uid"
        const val EXTRA_DEVICE_NAME = "extra_device_name"
        const val EXTRA_PAIRING_ID = "extra_pairing_id"
        const val EXTRA_ONLINE = "extra_online"
        const val EXTRA_BATTERY = "extra_battery"
        const val EXTRA_LAST_SEEN = "extra_last_seen"
        const val PREFS_ALIASES = "autostop_device_aliases"
    }

    private lateinit var tvTitle: TextView
    private lateinit var tvMeta: TextView
    private lateinit var tvLog: TextView
    private lateinit var repo: DeviceRepository
    private lateinit var cmdRepo: CommandRepository

    private var deviceId: String = ""
    private var ownerUid: String = ""
    private var pairingId: String = ""
    private var prankActive = false
    private var currentName: String = "Paired Device"
    private var activePairing: PairingDoc? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_device_control)

        repo = DeviceRepository(this)
        cmdRepo = CommandRepository()

        deviceId = intent.getStringExtra(EXTRA_DEVICE_ID).orEmpty()
        ownerUid = intent.getStringExtra(EXTRA_OWNER_UID).orEmpty()
        pairingId = intent.getStringExtra(EXTRA_PAIRING_ID).orEmpty()
        val fallbackName = intent.getStringExtra(EXTRA_DEVICE_NAME).orEmpty().ifBlank { "Paired Device" }
        val isOnline = intent.getBooleanExtra(EXTRA_ONLINE, false)
        val battery = intent.getIntExtra(EXTRA_BATTERY, -1)
        val lastSeen = intent.getLongExtra(EXTRA_LAST_SEEN, 0L)

        tvTitle = findViewById(R.id.tvDeviceTitle)
        tvMeta = findViewById(R.id.tvDeviceMeta)
        tvLog = findViewById(R.id.tvLog)

        val prefs = getSharedPreferences(PREFS_ALIASES, Context.MODE_PRIVATE)
        currentName = prefs.getString(aliasKey(), null)?.takeIf { it.isNotBlank() } ?: fallbackName
        tvTitle.text = currentName

        renderTelemetry(isOnline, battery, lastSeen)
        loadPairingAndTelemetry()

        findViewById<MaterialButton>(R.id.btnOff).setOnClickListener { send(CommandTypes.FULL_OFF, "OFF") }
        findViewById<MaterialButton>(R.id.btnLock).setOnClickListener { send(CommandTypes.LOCK_SCREEN, "LOCK") }
        findViewById<MaterialButton>(R.id.btnExit).setOnClickListener { send(CommandTypes.EXIT_CURRENT_APP, "HOME") }
        findViewById<MaterialButton>(R.id.btnRecents).setOnClickListener { send(CommandTypes.CLEAR_RECENTS, "RECENTS") }
        findViewById<MaterialButton>(R.id.btnStatus).setOnClickListener { send(CommandTypes.GET_DEVICE_STATUS, "STATUS") }
        findViewById<MaterialButton>(R.id.btnHideApp).setOnClickListener { send(CommandTypes.HIDE_APP, "HIDE_APP") }
        findViewById<MaterialButton>(R.id.btnShowApp).setOnClickListener { send(CommandTypes.SHOW_APP, "SHOW_APP") }
        findViewById<MaterialButton?>(R.id.btnPrank)?.setOnClickListener {
            val nextType = if (prankActive) CommandTypes.PRANK_OFF else CommandTypes.PRANK_ON
            val nextLabel = if (prankActive) "PRANK_OFF" else "PRANK_ON"
            prankActive = !prankActive
            send(nextType, nextLabel)
        }
        findViewById<MaterialButton>(R.id.btnRename).setOnClickListener { showRenameDialog() }
        findViewById<MaterialButton>(R.id.btnBack).setOnClickListener { finish() }
    }

    private fun renderTelemetry(online: Boolean, battery: Int, lastSeen: Long) {
        val state = if (online) "ONLINE" else "OFFLINE"
        val bat = if (battery >= 0) "$battery%" else "?%"
        val updated = formatRelativeAgo(lastSeen)
        tvMeta.text = "STATE: $state  |  BAT: $bat  |  UPDATED: $updated"
    }

    private fun loadPairingAndTelemetry() {
        lifecycleScope.launch {
            val res = repo.getControllerPairings()
            if (res.isSuccess) {
                val list = res.getOrNull().orEmpty()
                val match = list.firstOrNull { p ->
                    (pairingId.isNotEmpty() && p.pairingId == pairingId) ||
                        (deviceId.isNotEmpty() && p.targetDeviceId == deviceId)
                }
                activePairing = match
                if (match != null) {
                    val uid = ownerUid.ifBlank { match.targetUid }
                    val devId = deviceId.ifBlank { match.targetDeviceId }
                    val doc = if (uid.isNotBlank() && devId.isNotBlank()) {
                        try { repo.getDeviceDoc(uid, devId) } catch (_: Exception) { null }
                    } else null

                    val now = System.currentTimeMillis()
                    if (doc != null) {
                        val docTs = normalizeEpochMs(doc.lastSeen)
                        val pairTs = normalizeEpochMs(match.targetLastSeen)
                        val effectiveTs = if (docTs > 0L) docTs else pairTs
                        val bat = doc.batteryPercent.takeIf { it > 0 } ?: match.targetBattery.takeIf { it > 0 } ?: -1
                        val online = effectiveTs > 0L && (now - effectiveTs) < 120_000L
                        renderTelemetry(online, bat, effectiveTs)
                    } else if (match.targetBattery > 0 || match.targetLastSeen > 0L) {
                        val pairTs = normalizeEpochMs(match.targetLastSeen)
                        val online = pairTs > 0L && (now - pairTs) < 120_000L
                        renderTelemetry(online, match.targetBattery.takeIf { it > 0 } ?: -1, pairTs)
                    }
                }
            }
        }
    }

    private fun send(type: String, label: String) {
        appendLog("> $label")
        lifecycleScope.launch {
            val pairing = activePairing ?: run {
                val list = repo.getControllerPairings().getOrNull().orEmpty()
                list.firstOrNull { p ->
                    (pairingId.isNotEmpty() && p.pairingId == pairingId) ||
                        (deviceId.isNotEmpty() && p.targetDeviceId == deviceId)
                }.also { activePairing = it }
            }

            if (pairing == null) {
                val msg = "FAIL: pairing not found"
                appendLog(msg)
                Toast.makeText(this@DeviceControlActivity, msg, Toast.LENGTH_SHORT).show()
                return@launch
            }

            val r = cmdRepo.sendCommand(pairing, type)
            val msg = if (r.isSuccess) "Sent: $label" else "FAIL: ${r.exceptionOrNull()?.message ?: "unknown error"}"
            appendLog(msg)
            Toast.makeText(this@DeviceControlActivity, msg, Toast.LENGTH_SHORT).show()
            if (type == CommandTypes.GET_DEVICE_STATUS && r.isSuccess) {
                kotlinx.coroutines.delay(2500L)
                loadPairingAndTelemetry()
            }
        }
    }

    private fun aliasKey(): String = deviceId.ifBlank { pairingId }

    private fun showRenameDialog() {
        val input = EditText(this).apply {
            setText(currentName)
            setSelection(text.length)
            hint = "Enter device name"
        }
        AlertDialog.Builder(this)
            .setTitle("Rename Device")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val updated = input.text?.toString()?.trim().orEmpty()
                if (updated.isNotEmpty()) {
                    currentName = updated
                    tvTitle.text = updated
                    getSharedPreferences(PREFS_ALIASES, Context.MODE_PRIVATE)
                        .edit()
                        .putString(aliasKey(), updated)
                        .apply()
                    Toast.makeText(this, "Renamed to $updated", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun appendLog(line: String) {
        val cur = tvLog.text?.toString().orEmpty()
        val next = if (cur == "Ready." || cur.isBlank()) line else "$cur\n$line"
        tvLog.text = next.lines().takeLast(8).joinToString("\n")
    }

private fun normalizeEpochMs(raw: Long): Long {
    if (raw <= 0L) return 0L
    return if (raw < 10_000_000_000L) raw * 1000L else raw
}

private fun formatRelativeAgo(rawLastSeen: Long): String {
    val ts = normalizeEpochMs(rawLastSeen)
    if (ts <= 0L) return "--"
    val sec = ((System.currentTimeMillis() - ts).coerceAtLeast(0L)) / 1000L
    return when {
        sec < 10L -> "just now"
        sec < 60L -> "${sec}s ago"
        sec < 3600L -> "${sec / 60L}m ago"
        sec < 86400L -> "${sec / 3600L}h ago"
        else -> "${sec / 86400L}d ago"
    }
}
}
