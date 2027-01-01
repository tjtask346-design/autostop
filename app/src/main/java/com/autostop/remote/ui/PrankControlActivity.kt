package com.autostop.remote.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.data.CommandRepository
import com.autostop.remote.data.CommandTypes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedWriter
import java.io.OutputStreamWriter
import java.net.Socket

class PrankControlActivity : AppCompatActivity() {

    private lateinit var tvTarget: TextView
    private lateinit var tvStatus: TextView
    private lateinit var etMessage: EditText
    private lateinit var btnOn: Button
    private lateinit var btnOff: Button
    private lateinit var btnSend: Button

    private val cmdRepo by lazy { CommandRepository() }

    private var mode: String = MODE_DIFNET
    private var pairingId: String = ""
    private var host: String = ""
    private var port: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_DIFNET
        pairingId = intent.getStringExtra(EXTRA_PAIRING_ID).orEmpty()
        host = intent.getStringExtra(EXTRA_HOST).orEmpty()
        port = intent.getIntExtra(EXTRA_PORT, 0)

        val root = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            setBackgroundColor(android.graphics.Color.parseColor("#050D07"))
        }

        val tvTitle = TextView(this).apply {
            text = "PRANK CONSOLE ($mode)"
            textSize = 22f
            setTextColor(android.graphics.Color.parseColor("#64FF69"))
        }
        root.addView(tvTitle)

        tvTarget = TextView(this).apply {
            text = if (mode == MODE_SAMENET) "Target: $host:$port" else "Pairing: $pairingId"
            textSize = 14f
            setTextColor(android.graphics.Color.parseColor("#A0FFAA"))
            setPadding(0, 12, 0, 24)
        }
        root.addView(tvTarget)

        val btnRow = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
        }

        btnOn = Button(this).apply {
            text = "PRANK ON"
            layoutParams = android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = 16
            }
            setOnClickListener { sendCommand(CommandTypes.PRANK_ON, "") }
        }

        btnOff = Button(this).apply {
            text = "PRANK OFF"
            layoutParams = android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = 16
            }
            setOnClickListener { sendCommand(CommandTypes.PRANK_OFF, "") }
        }

        btnRow.addView(btnOn)
        btnRow.addView(btnOff)
        root.addView(btnRow)

        etMessage = EditText(this).apply {
            hint = "কিরে? বা যেকোনো মেসেজ লিখুন..."
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.parseColor("#6E9E74"))
            setPadding(24, 24, 24, 24)
            val lp = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 32 }
            layoutParams = lp
        }
        root.addView(etMessage)

        btnSend = Button(this).apply {
            text = "SEND TO VICTIM"
            val lp = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 20 }
            layoutParams = lp
            setOnClickListener {
                val msg = etMessage.text?.toString()?.trim().orEmpty()
                if (msg.isEmpty()) {
                    Toast.makeText(this@PrankControlActivity, "আগে কিছু লিখুন", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                sendCommand(CommandTypes.PRANK_MSG, msg)
            }
        }
        root.addView(btnSend)

        tvStatus = TextView(this).apply {
            text = "Status: Ready"
            textSize = 14f
            setTextColor(android.graphics.Color.parseColor("#A0FFAA"))
            setPadding(0, 28, 0, 0)
        }
        root.addView(tvStatus)

        setContentView(root)
    }

    private fun sendCommand(type: String, payload: String) {
        setControlsEnabled(false)
        tvStatus.text = "Status: Sending $type..."

        lifecycleScope.launch {
            val resultText = if (mode == MODE_SAMENET) {
                sendSameNet(type, payload)
            } else {
                sendDifNet(type, payload)
            }
            tvStatus.text = "Status: $resultText"
            setControlsEnabled(true)
        }
    }

    private suspend fun sendSameNet(type: String, payload: String): String = withContext(Dispatchers.IO) {
        if (host.isBlank() || port <= 0) return@withContext "FAIL: missing host/port"
        return@withContext try {
            Socket(host, port).use { sock ->
                sock.soTimeout = 4000
                val writer = BufferedWriter(OutputStreamWriter(sock.getOutputStream()))
                val wire = if (type == CommandTypes.PRANK_MSG) "PRANK_MSG|$payload" else type
                writer.write("$wire\n")
                writer.flush()
                "OK: sent $type"
            }
        } catch (e: Exception) {
            "FAIL: ${e.message}"
        }
    }

    private suspend fun sendDifNet(type: String, payload: String): String {
        if (pairingId.isBlank()) return "FAIL: missing pairingId"
        return try {
            val sendFn = cmdRepo.javaClass.methods.firstOrNull { m ->
                m.name == "sendCommand" && m.parameterCount >= 2
            }
            if (sendFn != null) {
                val res = when (sendFn.parameterCount) {
                    3 -> sendFn.invoke(cmdRepo, pairingId, type, payload)
                    else -> sendFn.invoke(cmdRepo, pairingId, type)
                }
                // Handle suspend function if needed via reflection fallback
                if (res != null && res.javaClass.name.contains("Continuation")) {
                    "SENT: $type (check Firestore)"
                } else {
                    "SENT: $type"
                }
            } else {
                "FAIL: sendCommand not found"
            }
        } catch (e: Exception) {
            "FAIL: ${e.message}"
        }
    }

    private fun setControlsEnabled(enabled: Boolean) {
        btnOn.isEnabled = enabled
        btnOff.isEnabled = enabled
        btnSend.isEnabled = enabled
    }

    companion object {
        const val MODE_DIFNET = "DIFNET"
        const val MODE_SAMENET = "SAMENET"

        const val EXTRA_MODE = "mode"
        const val EXTRA_PAIRING_ID = "pairing_id"
        const val EXTRA_HOST = "host"
        const val EXTRA_PORT = "port"

        fun launchDifNet(ctx: Context, pairingId: String) {
            ctx.startActivity(
                Intent(ctx, PrankControlActivity::class.java).apply {
                    putExtra(EXTRA_MODE, MODE_DIFNET)
                    putExtra(EXTRA_PAIRING_ID, pairingId)
                }
            )
        }

        fun launchSameNet(ctx: Context, host: String, port: Int) {
            ctx.startActivity(
                Intent(ctx, PrankControlActivity::class.java).apply {
                    putExtra(EXTRA_MODE, MODE_SAMENET)
                    putExtra(EXTRA_HOST, host)
                    putExtra(EXTRA_PORT, port)
                }
            )
        }
    }
}
