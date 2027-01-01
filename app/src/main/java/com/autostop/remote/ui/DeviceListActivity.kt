package com.autostop.remote.ui

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.autostop.remote.R
import com.autostop.remote.data.DeviceRepository
import com.autostop.remote.data.PairingDoc
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DeviceListActivity : AppCompatActivity() {
    private var loadJob: Job? = null

    private lateinit var repo: DeviceRepository
    private lateinit var container: LinearLayout
    private lateinit var swipeRefresh: SwipeRefreshLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_device_list)

        repo = DeviceRepository(this)
        container = findViewById(R.id.deviceContainer)
        swipeRefresh = findViewById(R.id.swipeRefresh)

        findViewById<MaterialButton>(R.id.btnPair).setOnClickListener {
            startActivity(Intent(this, PairingActivity::class.java))
        }

        swipeRefresh.setOnRefreshListener { loadDevices() }
    }

    override fun onResume() {
        super.onResume()
        loadDevices()
    }

    private fun loadDevices() {
        loadJob?.cancel()
        swipeRefresh.isRefreshing = true
        loadJob = lifecycleScope.launch {
            val res = repo.getControllerPairings()
            val pairings = res.getOrNull().orEmpty().distinctBy { it.pairingId.ifBlank { "${it.controllerUid}_${it.targetDeviceId}" } }

            container.removeAllViews()
            if (pairings.isEmpty()) {
                val empty = TextView(this@DeviceListActivity).apply {
                    text = "No paired devices yet.\nTap Pair to connect a device."
                    setTextColor(Color.parseColor("#8CB39C"))
                    textSize = 15f
                    gravity = Gravity.CENTER
                    setPadding(24, 64, 24, 24)
                }
                container.addView(empty)
                swipeRefresh.isRefreshing = false
                return@launch
            }

            val prefs = getSharedPreferences(DeviceControlActivity.PREFS_ALIASES, Context.MODE_PRIVATE)
            val now = System.currentTimeMillis()

            for (pairing in pairings) {
                val doc = try {
                    repo.getDeviceDoc(pairing.targetUid, pairing.targetDeviceId)
                } catch (_: Exception) {
                    null
                }
                val baseName = doc?.deviceName?.takeIf { it.isNotBlank() }
                    ?: pairing.targetDeviceId.ifBlank { "Paired Device" }
                val aliasKey = pairing.targetDeviceId.ifBlank { pairing.pairingId }
                val displayName = prefs.getString(aliasKey, null)?.takeIf { it.isNotBlank() } ?: baseName
                val docTs = (doc?.lastSeen ?: 0L).let { if (it in 1L..9_999_999_999L) it * 1000L else it }
                val pairTs = pairing.targetLastSeen.let { if (it in 1L..9_999_999_999L) it * 1000L else it }
                val lastSeen = if (docTs > 0L) docTs else pairTs
                val battery = doc?.batteryPercent?.takeIf { it > 0 } ?: pairing.targetBattery.takeIf { it > 0 } ?: -1
                val online = lastSeen > 0L && (now - lastSeen) < 120_000L

                addCompactDeviceCard(
                    pairing = pairing,
                    displayName = displayName,
                    aliasKey = aliasKey,
                    online = online,
                    battery = battery,
                    lastSeen = lastSeen
                )
            }
            swipeRefresh.isRefreshing = false
        }
    }

    private fun addCompactDeviceCard(
        pairing: PairingDoc,
        displayName: String,
        aliasKey: String,
        online: Boolean,
        battery: Int,
        lastSeen: Long
    ) {
        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 14 }
            radius = 36f
            strokeWidth = 3
            strokeColor = if (online) Color.parseColor("#2E8B57") else Color.parseColor("#1D3829")
            setCardBackgroundColor(Color.parseColor("#07110B"))
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val intent = Intent(this@DeviceListActivity, DeviceControlActivity::class.java).apply {
                    putExtra(DeviceControlActivity.EXTRA_DEVICE_ID, pairing.targetDeviceId)
                    putExtra(DeviceControlActivity.EXTRA_OWNER_UID, pairing.targetUid)
                    putExtra(DeviceControlActivity.EXTRA_PAIRING_ID, pairing.pairingId)
                    putExtra(DeviceControlActivity.EXTRA_DEVICE_NAME, displayName)
                    putExtra(DeviceControlActivity.EXTRA_ONLINE, online)
                    putExtra(DeviceControlActivity.EXTRA_BATTERY, battery)
                    putExtra(DeviceControlActivity.EXTRA_LAST_SEEN, lastSeen)
                }
                startActivity(intent)
            }
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 30, 36, 30)
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val tvName = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            text = displayName
            textSize = 18f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(Color.parseColor("#CBEFD9"))
        }

        val btnRename = MaterialButton(this).apply {
            text = "Rename"
            textSize = 11f
            setBackgroundResource(R.drawable.bg_neon_button)
            backgroundTintList = null
            setTextColor(Color.parseColor("#8FD4AD"))
            setPadding(24, 0, 24, 0)
            minimumHeight = 0
            minHeight = 0
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                76
            )
            setOnClickListener { showRenameDialog(aliasKey, displayName) }
        }

        topRow.addView(tvName)
        topRow.addView(btnRename)

        val statusLabel = if (online) "ONLINE" else "OFFLINE"
        val batLabel = if (battery >= 0) "$battery%" else "?%"
        val timeLabel = formatRelativeAgo(lastSeen)

        val tvMeta = TextView(this).apply {
            text = "$statusLabel  ·  Battery: $batLabel  ·  Updated: $timeLabel"
            textSize = 12f
            typeface = android.graphics.Typeface.MONOSPACE
            setTextColor(if (online) Color.parseColor("#67C98F") else Color.parseColor("#7D9C89"))
            setPadding(0, 12, 0, 0)
        }

        root.addView(topRow)
        root.addView(tvMeta)
        card.addView(root)
        container.addView(card)
    }

    private fun showRenameDialog(aliasKey: String, currentName: String) {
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
                    getSharedPreferences(DeviceControlActivity.PREFS_ALIASES, Context.MODE_PRIVATE)
                        .edit()
                        .putString(aliasKey, updated)
                        .apply()
                    Toast.makeText(this, "Renamed to $updated", Toast.LENGTH_SHORT).show()
                    loadDevices()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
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
