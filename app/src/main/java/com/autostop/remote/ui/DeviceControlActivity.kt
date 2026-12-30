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

class DeviceControlActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_DEVICE_ID = "extra_device_id"
        const val EXTRA_DEVICE_NAME = "extra_device_name"
        const val EXTRA_PAIRING_ID = "extra_pairing_id"
        const val EXTRA_ONLINE = "extra_online"
        const val EXTRA_BATTERY = "extra_battery"
        const val PREFS_ALIASES = "autostop_device_aliases"
    }

    private lateinit var tvTitle: TextView
    private lateinit var tvMeta: TextView
    private lateinit var tvLog: TextView
    private lateinit var repo: DeviceRepository
    private lateinit var cmdRepo: CommandRepository

    private var deviceId: String = ""
    private var pairingId: String = ""
    private var currentName: String = "Paired Device"
    private var activePairing: PairingDoc? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_device_control)

        repo = DeviceRepository(this)
        cmdRepo = CommandRepository()

        deviceId = intent.getStringExtra(EXTRA_DEVICE_ID).orEmpty()
        pairingId = intent.getStringExtra(EXTRA_PAIRING_ID).orEmpty()
        val fallbackName = intent.getStringExtra(EXTRA_DEVICE_NAME).orEmpty().ifBlank { "Paired Device" }
        val isOnline = intent.getBooleanExtra(EXTRA_ONLINE, false)
        val battery = intent.getIntExtra(EXTRA_BATTERY, -1)

        tvTitle = findViewById(R.id.tvDeviceTitle)
        tvMeta = findViewById(R.id.tvDeviceMeta)
        tvLog = findViewById(R.id.tvLog)

        val prefs = getSharedPreferences(PREFS_ALIASES, Context.MODE_PRIVATE)
        currentName = prefs.getString(aliasKey(), null)?.takeIf { it.isNotBlank() } ?: fallbackName
        tvTitle.text = currentName

        val batText = if (battery >= 0) "$battery%" else "?"
        val stateText = if (isOnline) "Online" else "Offline"
        tvMeta.text = "Status: $stateText   |   Battery: $batText"

        loadPairing()

        findViewById<MaterialButton>(R.id.btnOff).setOnClickListener { send(CommandTypes.FULL_OFF, "OFF") }
        findViewById<MaterialButton>(R.id.btnLock).setOnClickListener { send(CommandTypes.LOCK_SCREEN, "LOCK") }
        findViewById<MaterialButton>(R.id.btnExit).setOnClickListener { send(CommandTypes.EXIT_CURRENT_APP, "HOME") }
        findViewById<MaterialButton>(R.id.btnRecents).setOnClickListener { send(CommandTypes.CLEAR_RECENTS, "RECENTS") }
        findViewById<MaterialButton>(R.id.btnStatus).setOnClickListener { send(CommandTypes.GET_DEVICE_STATUS, "STATUS") }
        findViewById<MaterialButton>(R.id.btnHideApp).setOnClickListener { send(CommandTypes.HIDE_APP, "HIDE_APP") }
        findViewById<MaterialButton>(R.id.btnShowApp).setOnClickListener { send(CommandTypes.SHOW_APP, "SHOW_APP") }
        findViewById<MaterialButton>(R.id.btnRename).setOnClickListener { showRenameDialog() }
        findViewById<MaterialButton>(R.id.btnBack).setOnClickListener { finish() }
    }

    private fun loadPairing() {
        lifecycleScope.launch {
            val res = repo.getControllerPairings()
            if (res.isSuccess) {
                val list = res.getOrNull().orEmpty()
                activePairing = list.firstOrNull { p ->
                    (pairingId.isNotEmpty() && p.pairingId == pairingId) ||
                        (deviceId.isNotEmpty() && p.targetDeviceId == deviceId)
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
}
