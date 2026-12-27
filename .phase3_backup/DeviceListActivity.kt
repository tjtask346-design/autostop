package com.autostop.remote.ui

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.autostop.remote.R
import com.autostop.remote.data.CommandRepository
import com.autostop.remote.data.CommandTypes
import com.autostop.remote.data.DeviceRepository
import com.autostop.remote.data.PairingDoc
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch

class DeviceListActivity : AppCompatActivity() {
    private lateinit var repo: DeviceRepository
    private lateinit var cmdRepo: CommandRepository
    private lateinit var container: LinearLayout
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private var pairingsListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_device_list)

        repo = DeviceRepository(this); cmdRepo = CommandRepository()
        container = findViewById(R.id.deviceContainer)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        swipeRefresh.setOnRefreshListener { loadDevicesOnce() }
        findViewById<MaterialButton>(R.id.btnPair).setOnClickListener {
            startActivity(Intent(this, PairingActivity::class.java))
        }
    }

    override fun onStart() { super.onStart(); startPairingsListener() }
    override fun onStop() { super.onStop(); pairingsListener?.remove(); pairingsListener = null }

    private fun startPairingsListener() {
        val uid = repo.uid
        if (uid.isEmpty()) return
        pairingsListener?.remove()
        pairingsListener = FirebaseFirestore.getInstance().collection("pairings")
            .whereEqualTo("controllerUid", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val list = snapshot.toObjects(PairingDoc::class.java)
                    .filter { it.status == "APPROVED" || it.status == "PENDING" }
                renderDevices(list)
            }
    }

    private fun loadDevicesOnce() {
        swipeRefresh.isRefreshing = true
        lifecycleScope.launch {
            val r = repo.getControllerPairings()
            swipeRefresh.isRefreshing = false
            if (r.isFailure) renderDevices(emptyList(), "Failed: ${r.exceptionOrNull()?.message}")
            else renderDevices(r.getOrDefault(emptyList()))
        }
    }

    private fun renderDevices(list: List<PairingDoc>, error: String? = null) {
        container.removeAllViews()
        if (error != null) { addError(error); return }
        if (list.isEmpty()) { addError("No paired devices. Tap 'Pair' to add one."); return }
        list.forEach { addDeviceCard(it) }
    }

    private fun addError(text: String) {
        container.addView(TextView(this).apply {
            this.text = text; setPadding(32, 32, 32, 32); alpha = 0.7f
        })
    }

    private fun addDeviceCard(pairing: PairingDoc) {
        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) }
            radius = 16f; cardElevation = 4f
        }
        val inner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(28, 28, 28, 28)
        }

        inner.addView(TextView(this).apply {
            text = pairing.targetDeviceName.ifEmpty { "Unknown Device" }
            textSize = 18f; setTypeface(typeface, Typeface.BOLD)
        })
        inner.addView(TextView(this).apply {
            text = pairing.targetEmail.ifEmpty { pairing.targetUid.take(12) }
            textSize = 12f; alpha = 0.7f
        })

        if (pairing.status != "APPROVED") {
            inner.addView(TextView(this).apply {
                text = "⏳ Waiting for target to approve..."
                textSize = 13f; setPadding(0, 12, 0, 0)
            })
            card.addView(inner); container.addView(card); return
        }

        inner.addView(TextView(this).apply {
            val bat = if (pairing.targetBattery > 0) "${pairing.targetBattery}%" else "?"
            val age = if (pairing.targetLastSeen > 0) {
                val sec = (System.currentTimeMillis() - pairing.targetLastSeen) / 1000
                when {
                    sec < 60 -> "${sec}s ago"
                    sec < 3600 -> "${sec/60}m ago"
                    else -> "${sec/3600}h ago"
                }
            } else "never"
            text = "Battery: $bat · Last seen: $age"
            textSize = 12f; alpha = 0.7f; setPadding(0, 6, 0, 0)
        })

        inner.addView(MaterialButton(this).apply {
            text = "Close"; textSize = 18f
            setOnClickListener { sendOff(pairing) }
        })

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; setPadding(0, 12, 0, 0)
        }
        row.addView(MaterialButton(this).apply {
            text = "Lock"; setOnClickListener { doSend(pairing, CommandTypes.LOCK_SCREEN) }
        })
        row.addView(MaterialButton(this).apply {
            text = "Exit"; setOnClickListener { doSend(pairing, CommandTypes.EXIT_CURRENT_APP) }
        })
        row.addView(MaterialButton(this).apply {
            text = "Recents"; setOnClickListener { doSend(pairing, CommandTypes.CLEAR_RECENTS) }
        })
        row.addView(MaterialButton(this).apply {
            text = "Status"; setOnClickListener { doSend(pairing, CommandTypes.GET_DEVICE_STATUS) }
        })
        inner.addView(row)

        val row2 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; setPadding(0, 12, 0, 0)
        }
        row2.addView(MaterialButton(this).apply {
            text = "Hide App"
            setOnClickListener { doSend(pairing, CommandTypes.HIDE_APP) }
        })
        row2.addView(MaterialButton(this).apply {
            text = "Show App"
            setOnClickListener { doSend(pairing, CommandTypes.SHOW_APP) }
        })
        inner.addView(row2)

        card.addView(inner); container.addView(card)
    }

    private fun sendOff(pairing: PairingDoc) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Send Close?")
            .setMessage("Victim: ${pairing.targetDeviceName}\n\nThis will go to home screen, clear recents, and lock the screen.")
            .setPositiveButton("Send") { _, _ ->
                lifecycleScope.launch {
                    val r = cmdRepo.sendCommand(pairing, CommandTypes.FULL_OFF)
                    Toast.makeText(this@DeviceListActivity,
                        if (r.isSuccess) "Close command sent" else "Failed: ${r.exceptionOrNull()?.message}",
                        Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null).show()
    }

    private fun doSend(pairing: PairingDoc, type: String) {
        lifecycleScope.launch {
            val r = cmdRepo.sendCommand(pairing, type)
            Toast.makeText(this@DeviceListActivity,
                if (r.isSuccess) "Sent: $type" else "Failed: ${r.exceptionOrNull()?.message}",
                Toast.LENGTH_SHORT).show()
        }
    }
}
