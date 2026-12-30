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
import com.autostop.remote.data.DeviceRepository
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
    private var deviceId: String = ""
    private var pairingId: String = ""
    private var currentName: String = "Paired Device"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_device_control)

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

        val repo = DeviceRepository()

        fun send(cmd: String) {
            appendLog("> $cmd")
            val targetId = deviceId.ifBlank { pairingId }
            if (targetId.isBlank()) {
                val msg = "FAIL: missing target device id"
                appendLog(msg)
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                return
            }
            lifecycleScope.launch {
                try {
                    repo.sendCommand(targetId, cmd)
                    val okMsg = "Sent: $cmd"
                    appendLog(okMsg)
                    Toast.makeText(this@DeviceControlActivity, okMsg, Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    val err = "FAIL: ${e.message ?: "could not send"}"
                    appendLog(err)
                    Toast.makeText(this@DeviceControlActivity, err, Toast.LENGTH_SHORT).show()
                }
            }
        }

        findViewById<MaterialButton>(R.id.btnOff).setOnClickListener { send("OFF") }
        findViewById<MaterialButton>(R.id.btnLock).setOnClickListener { send("LOCK") }
        findViewById<MaterialButton>(R.id.btnExit).setOnClickListener { send("EXIT") }
        findViewById<MaterialButton>(R.id.btnRecents).setOnClickListener { send("RECENTS") }
        findViewById<MaterialButton>(R.id.btnStatus).setOnClickListener { send("STATUS") }
        findViewById<MaterialButton>(R.id.btnHideApp).setOnClickListener { send("HIDE_APP") }
        findViewById<MaterialButton>(R.id.btnShowApp).setOnClickListener { send("SHOW_APP") }
        findViewById<MaterialButton>(R.id.btnRename).setOnClickListener { showRenameDialog() }
        findViewById<MaterialButton>(R.id.btnBack).setOnClickListener { finish() }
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
