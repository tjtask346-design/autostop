package com.autostop.remote.ui

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.autostop.remote.QRCodeHelper
import com.autostop.remote.R
import com.autostop.remote.admin.AdminReceiver
import com.autostop.remote.data.DeviceRepository
import com.autostop.remote.data.PairingDoc
import com.autostop.remote.service.FirebaseCommandListenerService
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch

class DifNetVictimActivity : AppCompatActivity() {
    private lateinit var repo: DeviceRepository
    private lateinit var tvEmail: TextView
    private lateinit var tvDeviceName: TextView
    private lateinit var tvListenerStatus: TextView
    private lateinit var tvPairingCode: TextView
    private lateinit var containerPending: LinearLayout
    private lateinit var containerApproved: LinearLayout
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private var currentCode = ""
    private var pairingsListener: ListenerRegistration? = null

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_difnet_victim)

        repo = DeviceRepository(this)
        tvEmail = findViewById(R.id.tvEmail)
        tvDeviceName = findViewById(R.id.tvDeviceName)
        tvListenerStatus = findViewById(R.id.tvListenerStatus)
        tvPairingCode = findViewById(R.id.tvPairingCode)
        containerPending = findViewById(R.id.containerPending)
        containerApproved = findViewById(R.id.containerApproved)
        swipeRefresh = findViewById(R.id.swipeRefresh)

        tvEmail.text = repo.email
        tvDeviceName.text = "${Build.MANUFACTURER} ${Build.MODEL}"

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        lifecycleScope.launch { try { repo.registerDevice() } catch (_: Exception) {} }

        // Copy-on-tap for pairing code
        tvPairingCode.setOnClickListener {
            if (currentCode.isNotEmpty()) {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("Pairing Code", currentCode))
                Toast.makeText(this, "Copied: $currentCode", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Code not ready yet", Toast.LENGTH_SHORT).show()
            }
        }

        // QR CODE button
        findViewById<MaterialButton>(R.id.btnShowQR).setOnClickListener {
            if (currentCode.isEmpty()) {
                Toast.makeText(this, "Generate a code first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val bmp = QRCodeHelper.generate(currentCode)
            if (bmp == null) {
                Toast.makeText(this, "QR generation failed", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val iv = ImageView(this).apply {
                setImageBitmap(bmp)
                setPadding(48, 48, 48, 48)
                adjustViewBounds = true
            }
            MaterialAlertDialogBuilder(this)
                .setTitle("Pairing QR — $currentCode")
                .setMessage("Admin can scan this QR to pair")
                .setView(iv)
                .setPositiveButton("Close", null)
                .show()
        }

        findViewById<MaterialButton>(R.id.btnStartListener).setOnClickListener {
            getSharedPreferences("autostop", Context.MODE_PRIVATE)
                .edit().putBoolean("difnet_listener", true).apply()
            val i = Intent(this, FirebaseCommandListenerService::class.java)
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
            Toast.makeText(this, "Listener starting...", Toast.LENGTH_SHORT).show()
            Handler(Looper.getMainLooper()).postDelayed({ updateListenerStatus() }, 1000)
        }
        findViewById<MaterialButton>(R.id.btnStopListener).setOnClickListener {
            getSharedPreferences("autostop", Context.MODE_PRIVATE)
                .edit().putBoolean("difnet_listener", false).apply()
            stopService(Intent(this, FirebaseCommandListenerService::class.java))
            Toast.makeText(this, "Listener stopped", Toast.LENGTH_SHORT).show()
            updateListenerStatus()
        }
        findViewById<MaterialButton>(R.id.btnRefreshCode).setOnClickListener { generateCode() }

        findViewById<MaterialButton>(R.id.btnAccessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        findViewById<MaterialButton>(R.id.btnAdmin).setOnClickListener {
            val i = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                    ComponentName(this@DifNetVictimActivity, AdminReceiver::class.java))
                putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    "AutoStop needs device admin to lock screen")
            }
            startActivity(i)
        }
        findViewById<MaterialButton>(R.id.btnBattery).setOnClickListener {
            val i = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                .setData(Uri.parse("package:$packageName"))
            try { startActivity(i) } catch (_: Exception) {}
        }

        swipeRefresh.setOnRefreshListener { loadData() }

        generateCode()
    }

    override fun onStart() {
        super.onStart()
        startPairingsListener()
    }

    override fun onStop() {
        super.onStop()
        pairingsListener?.remove()
        pairingsListener = null
    }

    override fun onResume() {
        super.onResume()
        updateListenerStatus()
    }

    private fun startPairingsListener() {
        val uid = repo.uid
        if (uid.isEmpty()) return
        pairingsListener?.remove()
        pairingsListener = FirebaseFirestore.getInstance().collection("pairings")
            .whereEqualTo("targetUid", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val list = snapshot.toObjects(PairingDoc::class.java)
                val pending = list.filter { it.status == "PENDING" }
                val approved = list.filter { it.status == "APPROVED" }
                renderPairings(pending, approved)

                if (approved.isNotEmpty()) {
                    getSharedPreferences("autostop", Context.MODE_PRIVATE)
                        .edit().putBoolean("difnet_listener", true).apply()
                    if (!FirebaseCommandListenerService.isRunning) {
                        val i = Intent(this, FirebaseCommandListenerService::class.java)
                        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
                    }
                }
            }
    }

    private fun renderPairings(pending: List<PairingDoc>, approved: List<PairingDoc>) {
        containerPending.removeAllViews()
        containerApproved.removeAllViews()
        if (pending.isEmpty()) containerPending.addView(emptyHint("No pending requests"))
        else pending.forEach { addPendingCard(it) }
        if (approved.isEmpty()) containerApproved.addView(emptyHint("No paired controllers"))
        else approved.forEach { addApprovedCard(it) }
    }

    private fun updateListenerStatus() {
        tvListenerStatus.text = if (FirebaseCommandListenerService.isRunning)
            "🟢 Listening for commands" else "🔴 Listener not running"
    }

    private fun generateCode() {
        lifecycleScope.launch {
            tvPairingCode.text = "..."
            val r = repo.createPairingCode()
            if (r.isSuccess) {
                currentCode = r.getOrNull() ?: ""
                tvPairingCode.text = currentCode
            } else {
                tvPairingCode.text = "ERROR"
                Toast.makeText(this@DifNetVictimActivity,
                    "Code failed: ${r.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun loadData() {
        swipeRefresh.isRefreshing = true
        lifecycleScope.launch {
            try {
                val rp = repo.getPendingPairings()
                val ra = repo.getTargetPairings()
                renderPairings(rp.getOrDefault(emptyList()), ra.getOrDefault(emptyList()))
            } finally {
                swipeRefresh.isRefreshing = false
            }
        }
    }

    private fun emptyHint(text: String): TextView = TextView(this).apply {
        this.text = text; alpha = 0.6f; setPadding(16, 16, 16, 16)
    }

    private fun addPendingCard(pairing: PairingDoc) {
        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 16) }
            radius = 16f
        }
        val inner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(24, 24, 24, 24)
        }
        inner.addView(TextView(this).apply {
            text = pairing.controllerEmail.ifEmpty { pairing.controllerUid.take(12) }
            textSize = 16f; setTypeface(typeface, Typeface.BOLD)
        })
        inner.addView(TextView(this).apply { text = "Requests to control this device"; alpha = 0.7f })
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; setPadding(0, 12, 0, 0)
        }
        row.addView(MaterialButton(this).apply {
            text = "Approve"
            setOnClickListener {
                lifecycleScope.launch { repo.approvePairing(pairing.pairingId) }
            }
        })
        row.addView(MaterialButton(this).apply {
            text = "Reject"
            setOnClickListener {
                lifecycleScope.launch { repo.revokePairing(pairing.pairingId) }
            }
        })
        inner.addView(row)
        card.addView(inner)
        containerPending.addView(card)
    }

    private fun addApprovedCard(pairing: PairingDoc) {
        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 16) }
            radius = 16f
        }
        val inner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(24, 24, 24, 24)
        }
        inner.addView(TextView(this).apply {
            text = pairing.controllerEmail.ifEmpty { pairing.controllerUid.take(12) }
            textSize = 16f; setTypeface(typeface, Typeface.BOLD)
        })
        inner.addView(MaterialButton(this).apply {
            text = "Revoke Access"
            setOnClickListener {
                lifecycleScope.launch { repo.revokePairing(pairing.pairingId) }
            }
        })
        card.addView(inner)
        containerApproved.addView(card)
    }
}
